package cosc.brocku.ca.lockedin.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import cosc.brocku.ca.lockedin.R;
import cosc.brocku.ca.lockedin.databinding.ActivityMainBinding;
import cosc.brocku.ca.lockedin.ui.charts.ChartsFragment;
import cosc.brocku.ca.lockedin.ui.home.HomeFragment;
import cosc.brocku.ca.lockedin.ui.settings.SettingsFragment;
import cosc.brocku.ca.lockedin.ui.timer.TimerFragment;
import cosc.brocku.ca.lockedin.ui.tasks.TasksFragment;
import cosc.brocku.ca.lockedin.ui.calories.CalorieFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private static final int NOTIFICATION_PERMISSION_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setVisibility(View.GONE);

        requestNotificationPermission();

        if (savedInstanceState == null) {
            replaceFragment(new HomeFragment());
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_home) replaceFragment(new HomeFragment());
            else if (id == R.id.menu_tasks) replaceFragment(new TasksFragment());
            else if (id == R.id.menu_calories) replaceFragment(new CalorieFragment());
            else if (id == R.id.menu_timer) replaceFragment(new TimerFragment());
            else if (id == R.id.menu_charts) replaceFragment(new ChartsFragment());
            return true;
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_CODE
                );
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Notifications Enabled", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Notifications Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}