package cosc.brocku.ca.lockedin.ui.calories;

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

import java.util.List;

import cosc.brocku.ca.lockedin.data.model.CalorieEntry;
import cosc.brocku.ca.lockedin.databinding.FragmentCaloriesBinding;
import cosc.brocku.ca.lockedin.repository.CalorieRepository;

public class CalorieFragment extends Fragment {

    private FragmentCaloriesBinding binding;
    private CalorieRepository repository;
    private CalorieAdapter adapter;
    private ListenerRegistration registration;
    private CalorieEntry editingEntry = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCaloriesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        repository = new CalorieRepository();
        
        adapter = new CalorieAdapter(new CalorieAdapter.CalorieClickListener() {
            @Override
            public void onDelete(CalorieEntry entry) {
                repository.deleteEntry(entry.getId(), new CalorieRepository.SimpleCallback() {
                    @Override
                    public void onResult(boolean success) {
                        if (editingEntry != null && editingEntry.getId().equals(entry.getId())) {
                            cancelEdit();
                        }
                    }
                });
            }

            @Override
            public void onEdit(CalorieEntry entry) {
                startEdit(entry);
            }
        });

        binding.recyclerCalories.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerCalories.setAdapter(adapter);

        binding.btnAddCalorie.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = binding.editFoodName.getText().toString().trim();
                String calStr = binding.editCalories.getText().toString().trim();

                if (name.isEmpty() || calStr.isEmpty()) {
                    Toast.makeText(requireContext(), "please fill both fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    int calories = Integer.parseInt(calStr);
                    if (editingEntry == null) {
                        repository.addEntry(name, calories, new CalorieRepository.SimpleCallback() {
                            @Override
                            public void onResult(boolean success) {
                                if (success) {
                                    binding.editFoodName.setText("");
                                    binding.editCalories.setText("");
                                } else {
                                    Toast.makeText(requireContext(), "failed to add", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    } else {
                        editingEntry.setFoodName(name);
                        editingEntry.setCalories(calories);
                        repository.updateEntry(editingEntry, new CalorieRepository.SimpleCallback() {
                            @Override
                            public void onResult(boolean success) {
                                if (success) {
                                    cancelEdit();
                                } else {
                                    Toast.makeText(requireContext(), "failed to update", Toast.LENGTH_SHORT).show();
                                }
                            }
                        });
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(requireContext(), "invalid calorie number", Toast.LENGTH_SHORT).show();
                }
            }
        });

        setupListener();
    }

    private void setupListener() {
        if (registration != null) registration.remove();
        registration = repository.listenToTodayEntries(new CalorieRepository.CalorieListCallback() {
            @Override
            public void onCallback(List<CalorieEntry> entries) {
                if (binding != null) {
                    adapter.submitList(entries);
                    int total = 0;
                    for (CalorieEntry entry : entries) {
                        total += entry.getCalories();
                    }
                    binding.txtTotalCalories.setText("TODAY: " + total);
                }
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh listener on resume to ensure "today" is actually today
        setupListener();
    }

    private void startEdit(CalorieEntry entry) {
        editingEntry = entry;
        binding.editFoodName.setText(entry.getFoodName());
        binding.editCalories.setText(String.valueOf(entry.getCalories()));
        binding.btnAddCalorie.setText("UPDATE FOOD");
        binding.editFoodName.requestFocus();
    }

    private void cancelEdit() {
        editingEntry = null;
        binding.editFoodName.setText("");
        binding.editCalories.setText("");
        binding.btnAddCalorie.setText("ADD FOOD");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (registration != null) registration.remove();
        binding = null;
    }
}
