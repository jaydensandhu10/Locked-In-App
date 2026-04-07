package cosc.brocku.ca.lockedin.ui.calories;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import cosc.brocku.ca.lockedin.data.model.CalorieEntry;
import cosc.brocku.ca.lockedin.databinding.ItemCalorieBinding;

public class CalorieAdapter extends ListAdapter<CalorieEntry, CalorieAdapter.ViewHolder> {

    public interface CalorieClickListener {
        void onDelete(CalorieEntry entry);
        void onEdit(CalorieEntry entry);
    }

    private final CalorieClickListener listener;

    public CalorieAdapter(CalorieClickListener listener) {
        super(new DiffUtil.ItemCallback<CalorieEntry>() {
            @Override
            public boolean areItemsTheSame(@NonNull CalorieEntry oldItem, @NonNull CalorieEntry newItem) {
                return oldItem.getId().equals(newItem.getId());
            }

            @Override
            public boolean areContentsTheSame(@NonNull CalorieEntry oldItem, @NonNull CalorieEntry newItem) {
                return oldItem.getFoodName().equals(newItem.getFoodName()) &&
                        oldItem.getCalories() == newItem.getCalories();
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCalorieBinding binding = ItemCalorieBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CalorieEntry entry = getItem(position);
        holder.binding.txtFoodName.setText(entry.getFoodName());
        holder.binding.txtCalories.setText(entry.getCalories() + " kcal");
        
        holder.binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(entry);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(entry);
        });
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemCalorieBinding binding;
        ViewHolder(ItemCalorieBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
