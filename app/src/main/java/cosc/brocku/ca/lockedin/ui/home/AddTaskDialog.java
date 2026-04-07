package cosc.brocku.ca.lockedin.ui.home;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import cosc.brocku.ca.lockedin.R;

public class AddTaskDialog extends DialogFragment {

    public interface AddTaskListener {
        void onAdd(String title);
    }

    private final AddTaskListener listener;

    public AddTaskDialog(AddTaskListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setBackgroundColor(getResources().getColor(R.color.dark_surface));
        
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        // Minimal top padding to remove extra white space
        container.setPadding(padding, padding, padding, padding);

        // Title inside the dialog
        TextView titleLabel = new TextView(requireContext());
        titleLabel.setText("TASK TITLE");
        titleLabel.setTextColor(getResources().getColor(R.color.baby_blue));
        titleLabel.setTextSize(18);
        titleLabel.setTypeface(null, Typeface.BOLD);
        titleLabel.setLetterSpacing(0.05f);
        container.addView(titleLabel);

        // Short description
        TextView description = new TextView(requireContext());
        description.setText("Add your task here");
        description.setTextColor(getResources().getColor(R.color.text_secondary));
        description.setTextSize(14);
        description.setPadding(0, 4, 0, (int) (16 * getResources().getDisplayMetrics().density));
        container.addView(description);

        // Input Layout
        TextInputLayout textInputLayout = new TextInputLayout(requireContext(), null, com.google.android.material.R.style.Widget_MaterialComponents_TextInputLayout_OutlinedBox);
        textInputLayout.setHint("ENTER TASK NAME");
        textInputLayout.setBoxStrokeColor(getResources().getColor(R.color.baby_blue));
        textInputLayout.setHintTextColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.baby_blue)));
        textInputLayout.setDefaultHintTextColor(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.text_secondary)));

        TextInputEditText input = new TextInputEditText(textInputLayout.getContext());
        input.setTextColor(Color.WHITE);
        textInputLayout.addView(input);
        
        container.addView(textInputLayout);

        AlertDialog dialog = new AlertDialog.Builder(requireContext(), com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog_Alert)
                .setView(container)
                .setPositiveButton("ADD", (d, which) -> {
                    String title = input.getText() != null ? input.getText().toString().trim() : "";
                    if (!title.isEmpty()) listener.onAdd(title);
                })
                .setNegativeButton("CANCEL", null)
                .create();

        // Ensure the background of the dialog itself is dark
        if (dialog.getWindow() != null) {
            dialog.getWindow().getDecorView().setBackgroundColor(Color.TRANSPARENT);
        }

        return dialog;
    }
}
