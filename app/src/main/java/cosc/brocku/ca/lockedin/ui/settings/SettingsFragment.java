package cosc.brocku.ca.lockedin.ui.settings;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException;
import androidx.credentials.exceptions.NoCredentialException;
import androidx.fragment.app.Fragment;

import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;

import cosc.brocku.ca.lockedin.R;
import cosc.brocku.ca.lockedin.repository.AuthRepository;
import cosc.brocku.ca.lockedin.databinding.FragmentSettingsBinding;
import cosc.brocku.ca.lockedin.ui.auth.LoginActivity;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        authRepository = new AuthRepository();
        refreshAccountText();

        if (authRepository.currentUser() != null) {
            String currentName = authRepository.currentUser().getDisplayName();
            if (currentName != null) {
                binding.editDisplayName.setText(currentName);
            }
        }

        binding.btnSaveName.setOnClickListener(v -> {
            String newName = binding.editDisplayName.getText().toString().trim();
            if (newName.isEmpty()) {
                Toast.makeText(requireContext(), "Name Cannot Be Empty", Toast.LENGTH_SHORT).show();
                return;
            }

            authRepository.updateDisplayName(newName, (success, errorMessage) -> {
                if (success) {
                    Toast.makeText(requireContext(), "Name Updated Successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Update Failed: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.btnLinkGoogle.setOnClickListener(v -> {
            if (!authRepository.isAnonymousUser()) {
                Toast.makeText(requireActivity(), "Account is Already Linked", Toast.LENGTH_SHORT).show();
                return;
            }
            startGoogleLinkFlow();
        });

        binding.btnLogout.setOnClickListener(v -> {
            authRepository.signOut();
            Intent intent = new Intent(requireActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    private void refreshAccountText() {
        if (authRepository.currentUser() == null) {
            binding.txtAccount.setText("Account ID: Not Signed In");
            binding.btnLinkGoogle.setEnabled(false);
            return;
        }

        String uid = authRepository.currentUser().getUid();

        if (authRepository.isAnonymousUser()) {
            binding.txtAccount.setText("Account ID: " + uid + "\nStatus: Guest Account");
            binding.btnLinkGoogle.setVisibility(View.VISIBLE);
            binding.btnLinkGoogle.setEnabled(true);
        } else {
            binding.txtAccount.setText("Account ID: " + uid + "\nStatus: Linked to Google Account");
            binding.btnLinkGoogle.setVisibility(View.GONE);
        }
    }

    private void startGoogleLinkFlow() {
        String webClientId = getString(R.string.default_web_client_id);
        Log.d("SettingsFragment", "default_web_client_id = " + webClientId);

        GetGoogleIdOption googleIdOption = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build();

        GetCredentialRequest request = new GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build();

        CredentialManager credentialManager = CredentialManager.create(requireActivity());

        credentialManager.getCredentialAsync(
                requireActivity(),
                request,
                null,
                ContextCompat.getMainExecutor(requireActivity()),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse result) {
                        handleCredential(result.getCredential());
                    }

                    @Override
                    public void onError(GetCredentialException e) {
                        Log.e("SettingsFragment", "Google Link Error", e);

                        String errorMsg;
                        if (e instanceof GetCredentialCancellationException) {
                            errorMsg = "Sign-in Cancelled";
                        } else if (e instanceof NoCredentialException) {
                            errorMsg = "No Google Accounts Found on Device";
                        } else if (e instanceof GetCredentialProviderConfigurationException) {
                            errorMsg = "Configuration Error (Check Google Play Services)";
                        } else {
                            errorMsg = "Error: " + e.getMessage();
                        }

                        Toast.makeText(requireActivity(), errorMsg, Toast.LENGTH_LONG).show();
                    }
                }
        );
    }

    private void handleCredential(Credential credential) {
        if (!(credential instanceof CustomCredential)) {
            Toast.makeText(requireActivity(), "Unexpected Credential Type", Toast.LENGTH_SHORT).show();
            return;
        }

        CustomCredential customCredential = (CustomCredential) credential;

        if (!GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(customCredential.getType())) {
            Toast.makeText(requireActivity(), "Google ID Token Not Returned", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            GoogleIdTokenCredential googleIdTokenCredential =
                    GoogleIdTokenCredential.createFrom(customCredential.getData());

            String idToken = googleIdTokenCredential.getIdToken();
            AuthCredential firebaseCredential = GoogleAuthProvider.getCredential(idToken, null);

            authRepository.linkGoogleCredential(firebaseCredential, (success, errorMessage, isCollision) -> {
                if (!isAdded()) return;

                if (success) {
                    Toast.makeText(requireActivity(), "Account Linked Successfully", Toast.LENGTH_SHORT).show();
                    refreshAccountText();
                } else if (isCollision) {
                    showSwitchAccountDialog(firebaseCredential);
                } else {
                    Toast.makeText(
                            requireActivity(),
                            errorMessage != null ? errorMessage : "Link Failed",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

        } catch (Exception e) {
            Log.e("SettingsFragment", "Credential Parsing Error", e);
            Toast.makeText(requireActivity(), "Failed to Parse Google Token", Toast.LENGTH_SHORT).show();
        }
    }

    private void showSwitchAccountDialog(AuthCredential credential) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Account Already Linked")
                .setMessage("This Google account is already linked to another user. Would you like to sign in to that account instead? (Your current guest progress will be lost)")
                .setPositiveButton("Sign In", (dialog, which) -> {
                    authRepository.signInWithCredential(credential, (success, errorMessage) -> {
                        if (success) {
                            Toast.makeText(requireContext(), "Signed in successfully", Toast.LENGTH_SHORT).show();
                            refreshAccountText();
                        } else {
                            Toast.makeText(requireContext(), "Sign in failed: " + errorMessage, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}