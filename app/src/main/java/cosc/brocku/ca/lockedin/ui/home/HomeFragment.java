package cosc.brocku.ca.lockedin.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.List;

import cosc.brocku.ca.lockedin.R;
import cosc.brocku.ca.lockedin.data.model.CalorieEntry;
import cosc.brocku.ca.lockedin.data.model.Task;
import cosc.brocku.ca.lockedin.repository.AuthRepository;
import cosc.brocku.ca.lockedin.repository.CalorieRepository;
import cosc.brocku.ca.lockedin.repository.TaskRepository;
import cosc.brocku.ca.lockedin.databinding.FragmentHomeBinding;
import cosc.brocku.ca.lockedin.ui.settings.SettingsFragment;
import cosc.brocku.ca.lockedin.ui.tasks.TasksFragment;
import cosc.brocku.ca.lockedin.ui.calories.CalorieFragment;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private TaskRepository taskRepository;
    private CalorieRepository calorieRepository;
    private AuthRepository authRepository;
    private ListenerRegistration taskRegistration;
    private ListenerRegistration calorieRegistration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        taskRepository = new TaskRepository();
        calorieRepository = new CalorieRepository();
        authRepository = new AuthRepository();

        refreshGreeting();

        binding.layoutHello.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new SettingsFragment(), -1);
            }
        });

        binding.cardTasksPreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new TasksFragment(), R.id.menu_tasks);
            }
        });

        binding.cardCaloriePreview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToFragment(new CalorieFragment(), R.id.menu_calories);
            }
        });

        taskRegistration = taskRepository.listenToTasks(new TaskRepository.TaskListCallback() {
            @Override
            public void onTasksChanged(List<Task> tasks) {
                if (binding != null) updateTaskPreview(tasks);
            }
        }, message -> {});

        calorieRegistration = calorieRepository.listenToTodayEntries(new CalorieRepository.CalorieListCallback() {
            @Override
            public void onCallback(List<CalorieEntry> entries) {
                if (binding != null) updateCaloriePreview(entries);
            }
        });
    }

    private void refreshGreeting() {
        if (binding == null) return;
        
        String name = "USER";
        if (authRepository.currentUser() != null) {
            String displayName = authRepository.currentUser().getDisplayName();
            String email = authRepository.currentUser().getEmail();
            
            if (displayName != null && !displayName.isEmpty()) {
                name = displayName.toUpperCase();
            } else if (email != null && !email.isEmpty()) {
                name = email.split("@")[0].toUpperCase();
            } else if (authRepository.isAnonymousUser()) {
                name = "GUEST";
            }
        }
        binding.txtHello.setText("HELLO, " + name + "!");
    }

    private void navigateToFragment(Fragment fragment, int menuId) {
        if (getActivity() == null) return;
        
        getActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .addToBackStack(null)
                .commit();

        if (menuId != -1) {
            BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNav);
            if (bottomNav != null) {
                bottomNav.setSelectedItemId(menuId);
            }
        }
    }

    private void updateTaskPreview(List<Task> tasks) {
        if (tasks.isEmpty()) {
            binding.txtTasksPreview.setText("NO TASKS FOR TODAY!");
            return;
        }

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (Task task : tasks) {
            if (count >= 3) break;
            sb.append(task.isCompleted() ? "✓ " : "○ ").append(task.getTitle().toUpperCase()).append("\n");
            count++;
        }
        if (tasks.size() > 3) {
            sb.append("...");
        }
        binding.txtTasksPreview.setText(sb.toString().trim());
    }

    private void updateCaloriePreview(List<CalorieEntry> entries) {
        int total = 0;
        for (CalorieEntry entry : entries) {
            total += entry.getCalories();
        }
        binding.txtCaloriePreview.setText("TODAY: " + total);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshGreeting();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (taskRegistration != null) taskRegistration.remove();
        if (calorieRegistration != null) calorieRegistration.remove();
        binding = null;
    }
}
