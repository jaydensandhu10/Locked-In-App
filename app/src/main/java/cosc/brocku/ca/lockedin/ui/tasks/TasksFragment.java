package cosc.brocku.ca.lockedin.ui.tasks;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import cosc.brocku.ca.lockedin.data.model.Task;
import cosc.brocku.ca.lockedin.repository.TaskRepository;
import cosc.brocku.ca.lockedin.databinding.FragmentTasksBinding;
import cosc.brocku.ca.lockedin.ui.home.TaskAdapter;
import cosc.brocku.ca.lockedin.ui.home.AddTaskDialog;

public class TasksFragment extends Fragment {

    private FragmentTasksBinding binding;
    private TaskRepository repository;
    private TaskAdapter adapter;
    private ListenerRegistration registration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentTasksBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new TaskRepository();
        
        adapter = new TaskAdapter(new TaskAdapter.TaskClickListener() {
            @Override
            public void onTaskClicked(Task task) {
                toggleTask(task);
            }
        }, new TaskAdapter.TaskClickListener() {
            @Override
            public void onTaskClicked(Task task) {
                deleteTask(task);
            }
        });

        binding.recyclerTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerTasks.setAdapter(adapter);

        binding.fabAddTask.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AddTaskDialog dialog = new AddTaskDialog(new AddTaskDialog.AddTaskListener() {
                    @Override
                    public void onAdd(String title) {
                        repository.addTask(title, new TaskRepository.SimpleCallback() {
                            @Override
                            public void onComplete(boolean success) {
                                if (!success && getContext() != null) {
                                    Toast.makeText(requireContext(), "failed to add task", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                });
                dialog.show(getChildFragmentManager(), "AddTaskDialog");
            }
        });

        binding.btnDeleteCompleted.setOnClickListener(v -> {
            repository.deleteCompletedTasks(success -> {
                if (success) {
                    Toast.makeText(requireContext(), "Completed tasks deleted", Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.btnDeleteAll.setOnClickListener(v -> {
            repository.deleteAllTasks(success -> {
                if (success) {
                    Toast.makeText(requireContext(), "All tasks deleted", Toast.LENGTH_SHORT).show();
                }
            });
        });

        registration = repository.listenToTasks(new TaskRepository.TaskListCallback() {
            @Override
            public void onTasksChanged(List<Task> tasks) {
                if (binding != null) {
                    List<Task> sortedTasks = new ArrayList<>(tasks);
                    Collections.sort(sortedTasks, new Comparator<Task>() {
                        @Override
                        public int compare(Task t1, Task t2) {
                            return Boolean.compare(t1.isCompleted(), t2.isCompleted());
                        }
                    });
                    adapter.submitList(sortedTasks);
                    updateStats(tasks);
                    updateButtonsVisibility(tasks);
                }
            }
        }, new TaskRepository.ErrorCallback() {
            @Override
            public void onError(String message) {
                if (getContext() != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void updateButtonsVisibility(List<Task> tasks) {
        boolean hasTasks = !tasks.isEmpty();
        boolean hasCompleted = false;
        for (Task t : tasks) {
            if (t.isCompleted()) {
                hasCompleted = true;
                break;
            }
        }
        binding.btnDeleteAll.setVisibility(hasTasks ? View.VISIBLE : View.GONE);
        binding.btnDeleteCompleted.setVisibility(hasCompleted ? View.VISIBLE : View.GONE);
    }

    private void toggleTask(Task task) {
        task.setCompleted(!task.isCompleted());
        repository.updateTask(task, new TaskRepository.SimpleCallback() {
            @Override
            public void onComplete(boolean success) {}
        });
    }

    private void deleteTask(Task task) {
        repository.deleteTask(task.getId(), new TaskRepository.SimpleCallback() {
            @Override
            public void onComplete(boolean success) {}
        });
    }

    private void updateStats(List<Task> tasks) {
        if (binding == null) return;
        int completed = 0;
        for (Task task : tasks) {
            if (task.isCompleted()) completed++;
        }
        String stats = "COMPLETED " + completed + " OF " + tasks.size() + " TASKS";
        binding.txtStats.setText(stats);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (registration != null) registration.remove();
        binding = null;
    }
}
