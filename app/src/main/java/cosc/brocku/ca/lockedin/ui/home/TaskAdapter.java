package cosc.brocku.ca.lockedin.ui.home;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cosc.brocku.ca.lockedin.data.model.Task;
import cosc.brocku.ca.lockedin.databinding.ItemTaskBinding;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    public interface TaskClickListener {
        void onTaskClicked(Task task);
    }

    private final List<Task> items = new ArrayList<>();
    private final TaskClickListener onChecked;
    private final TaskClickListener onDelete;

    public TaskAdapter(TaskClickListener onChecked, TaskClickListener onDelete) {
        this.onChecked = onChecked;
        this.onDelete = onDelete;
    }

    public void submitList(List<Task> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTaskBinding binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new TaskViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class TaskViewHolder extends RecyclerView.ViewHolder {
        private final ItemTaskBinding binding;

        TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Task task) {
            binding.checkTask.setText(task.getTitle());
            binding.checkTask.setChecked(task.isCompleted());
            binding.checkTask.setOnClickListener(v -> onChecked.onTaskClicked(task));
            binding.btnDelete.setOnClickListener(v -> onDelete.onTaskClicked(task));
        }
    }
}
