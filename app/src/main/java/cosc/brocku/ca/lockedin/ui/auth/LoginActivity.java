package cosc.brocku.ca.lockedin.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import cosc.brocku.ca.lockedin.repository.AuthRepository;
import cosc.brocku.ca.lockedin.databinding.ActivityLoginBinding;
import cosc.brocku.ca.lockedin.ui.MainActivity;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authRepository = new AuthRepository();

        if (authRepository.currentUser() != null) {
            openMain();
            return;
        }

        binding.btnContinue.setOnClickListener(v -> {
            authRepository.signInAnonymously((success, errorMessage) -> {
                if (success) {
                    openMain();
                } else {
                    Toast.makeText(this, errorMessage != null ? errorMessage : "login failed", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
