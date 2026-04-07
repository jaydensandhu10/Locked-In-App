package cosc.brocku.ca.lockedin.ui.charts;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import cosc.brocku.ca.lockedin.data.model.StudySession;
import cosc.brocku.ca.lockedin.data.model.Task;
import cosc.brocku.ca.lockedin.repository.SessionRepository;
import cosc.brocku.ca.lockedin.repository.TaskRepository;
import cosc.brocku.ca.lockedin.databinding.FragmentChartsBinding;

public class ChartsFragment extends Fragment {

    private FragmentChartsBinding binding;
    private SessionRepository sessionRepository;
    private TaskRepository taskRepository;
    private ListenerRegistration taskRegistration;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentChartsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionRepository = new SessionRepository();
        taskRepository = new TaskRepository();
        
        // Make "No chart data available" text white
        binding.barChart.setNoDataTextColor(Color.WHITE);

        loadChart();
    }

    private void loadChart() {
        sessionRepository.getSessions(new SessionRepository.SessionListCallback() {
            @Override
            public void onResult(List<StudySession> sessions) {
                if (taskRegistration != null) taskRegistration.remove();
                
                taskRegistration = taskRepository.listenToTasks(new TaskRepository.TaskListCallback() {
                    @Override
                    public void onTasksChanged(List<Task> tasks) {
                        if (binding != null) {
                            processDataAndShowChart(sessions, tasks);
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
        }, new SessionRepository.ErrorCallback() {
            @Override
            public void onError(String message) {
                if (getContext() != null) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void processDataAndShowChart(List<StudySession> sessions, List<Task> tasks) {
        if (binding == null) return;

        SimpleDateFormat format = new SimpleDateFormat("MMM d", Locale.getDefault());
        Map<String, Integer> minutesMap = new LinkedHashMap<>();
        Map<String, Integer> tasksMap = new LinkedHashMap<>();

        for (StudySession session : sessions) {
            String date = format.format(new Date(session.getCompletedAt()));
            Integer current = minutesMap.get(date);
            minutesMap.put(date, (current == null ? 0 : current) + session.getDurationMinutes());
        }

        for (Task task : tasks) {
            if (task.isCompleted()) {
                String date = format.format(new Date(task.getCreatedAt()));
                Integer current = tasksMap.get(date);
                tasksMap.put(date, (current == null ? 0 : current) + 1);
            }
        }

        List<String> labels = new ArrayList<>();
        for (String date : minutesMap.keySet()) {
            if (!labels.contains(date)) labels.add(date);
        }
        for (String date : tasksMap.keySet()) {
            if (!labels.contains(date)) labels.add(date);
        }
        Collections.sort(labels);

        List<BarEntry> minuteEntries = new ArrayList<>();
        List<BarEntry> taskEntries = new ArrayList<>();

        for (int i = 0; i < labels.size(); i++) {
            String date = labels.get(i);
            
            Integer mVal = minutesMap.get(date);
            minuteEntries.add(new BarEntry(i, mVal == null ? 0 : mVal));
            
            Integer tVal = tasksMap.get(date);
            taskEntries.add(new BarEntry(i, tVal == null ? 0 : tVal));
        }

        // Baby Blue: #89CFF0, Baby Pink: #F4C2C2
        BarDataSet minutesDataSet = new BarDataSet(minuteEntries, "Study Minutes");
        minutesDataSet.setColor(Color.parseColor("#89CFF0"));
        minutesDataSet.setValueTextColor(Color.WHITE);
        
        BarDataSet tasksDataSet = new BarDataSet(taskEntries, "Tasks Completed");
        tasksDataSet.setColor(Color.parseColor("#F4C2C2"));
        tasksDataSet.setValueTextColor(Color.WHITE);

        BarData barData = new BarData(minutesDataSet, tasksDataSet);
        
        float groupSpace = 0.06f;
        float barSpace = 0.02f;
        float barWidth = 0.45f;

        barData.setBarWidth(barWidth);
        binding.barChart.setData(barData);
        binding.barChart.groupBars(0, groupSpace, barSpace);

        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setCenterAxisLabels(true);
        xAxis.setGranularity(1f);
        xAxis.setAxisMinimum(0);
        xAxis.setAxisMaximum(labels.size());
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setTextColor(Color.WHITE);
        xAxis.setGridColor(Color.DKGRAY);

        YAxis leftAxis = binding.barChart.getAxisLeft();
        leftAxis.setTextColor(Color.WHITE);
        leftAxis.setGridColor(Color.DKGRAY);
        
        binding.barChart.getAxisRight().setEnabled(false);

        Legend legend = binding.barChart.getLegend();
        legend.setTextColor(Color.WHITE);

        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.invalidate();

        int totalMins = 0;
        for (int m : minutesMap.values()) totalMins += m;
        int totalTasks = 0;
        for (int t : tasksMap.values()) totalTasks += t;
        
        binding.txtSummary.setText("TOTAL: " + totalMins + " MINS FOCUSING, " + totalTasks + " TASK(S) DONE");
        binding.txtSummary.setTextColor(Color.WHITE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (taskRegistration != null) taskRegistration.remove();
        binding = null;
    }
}
