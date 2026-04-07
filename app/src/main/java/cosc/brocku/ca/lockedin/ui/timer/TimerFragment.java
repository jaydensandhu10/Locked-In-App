package cosc.brocku.ca.lockedin.ui.timer;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import cosc.brocku.ca.lockedin.repository.SessionRepository;
import cosc.brocku.ca.lockedin.databinding.FragmentTimerBinding;
import cosc.brocku.ca.lockedin.notifications.NotificationHelper;

public class TimerFragment extends Fragment {

    private FragmentTimerBinding binding;
    private CountDownTimer countDownTimer;
    private int totalMinutes = 25;
    private long remainingMillis = totalMinutes * 60L * 1000L;
    private boolean running = false;
    private SessionRepository sessionRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTimerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionRepository = new SessionRepository();
        binding.numberPicker.setMinValue(1);
        binding.numberPicker.setMaxValue(120);
        binding.numberPicker.setValue(totalMinutes);
        updateTimerText();
        requestNotificationPermissionIfNeeded();

        binding.btnStart.setOnClickListener(v -> {
            if (!running) {
                totalMinutes = binding.numberPicker.getValue();
                remainingMillis = totalMinutes * 60L * 1000L;
                startTimer();
            }
        });

        binding.btnReset.setOnClickListener(v -> resetTimer());
    }

    private void startTimer() {
        running = true;
        binding.btnStart.setEnabled(false);
        binding.numberPicker.setEnabled(false);

        countDownTimer = new CountDownTimer(remainingMillis, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                running = false;
                binding.btnStart.setEnabled(true);
                binding.numberPicker.setEnabled(true);
                remainingMillis = 0L;
                updateTimerText();

                sessionRepository.addSession(totalMinutes, success -> {});
                NotificationHelper.showInstantNotification(requireContext(), "Locked In", "Your Focus Session is Complete");
                Toast.makeText(requireContext(), "Session Complete", Toast.LENGTH_SHORT).show();
            }
        }.start();
    }

    private void resetTimer() {
        if (countDownTimer != null) countDownTimer.cancel();
        running = false;
        binding.btnStart.setEnabled(true);
        binding.numberPicker.setEnabled(true);
        totalMinutes = binding.numberPicker.getValue();
        remainingMillis = totalMinutes * 60L * 1000L;
        updateTimerText();
    }

    private void updateTimerText() {
        long totalSeconds = remainingMillis / 1000L;
        long minutes = totalSeconds / 60L;
        long seconds = totalSeconds % 60L;
        binding.txtTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean granted = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
            if (!granted) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) countDownTimer.cancel();
        binding = null;
    }
}
