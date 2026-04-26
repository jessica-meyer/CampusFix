package com.example.sprintproject.view;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sprintproject.util.LanguageHelper;
import com.example.sprintproject.viewmodel.AnalyticsViewModel;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.components.XAxis;

import com.example.sprintproject.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link AnalyticsFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class AnalyticsFragment extends Fragment {

    // Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // Rename and change types of parameters
    private PieChart pieChart;
    private BarChart barChart;
    private LineChart lineChart;
    private AnalyticsViewModel viewModel;

    public AnalyticsFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment analyticsFragment.
     */
    // Rename and change types and number of parameters
    public static AnalyticsFragment newInstance(String param1, String param2) {
        AnalyticsFragment fragment = new AnalyticsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);
        pieChart = view.findViewById(R.id.pieChart);
        barChart = view.findViewById(R.id.barChart);
        lineChart = view.findViewById(R.id.lineChart);
        viewModel = new ViewModelProvider(this).get(AnalyticsViewModel.class);
        observeViewModel();
        viewModel.loadIssues(requireContext());
        return view;
    }
    private void observeViewModel() {
        viewModel.getCategoryData().observe(getViewLifecycleOwner(), entries -> {
            if (entries == null || entries.isEmpty()) {
                pieChart.clear();
                pieChart.setNoDataText(getString(R.string.analytics_text_no_issues));
                return;
            }
            PieDataSet dataSet = new PieDataSet(entries,
                    getString(R.string.analytics_text_issue_cat));
            dataSet.setColors(
                    new int[]{
                        android.R.color.holo_blue_bright,
                        android.R.color.holo_red_dark,
                        android.R.color.holo_green_dark,
                        android.R.color.holo_purple
                    }, requireContext()
            );
            PieData chart = new PieData(dataSet);
            pieChart.setData(chart);
            pieChart.getDescription().setEnabled(false);
            pieChart.invalidate();
        });
        viewModel.getStatusData().observe(getViewLifecycleOwner(), entries -> {
            if (entries == null || entries.isEmpty()) {
                barChart.clear();
                return;
            }
            BarDataSet dataSet =
                    new BarDataSet(entries, getString(R.string.analytics_text_issue_priority));
            BarData chart = new BarData(dataSet);
            barChart.setData(chart);
            barChart.getAxisLeft().setGranularity(1f);
            barChart.getAxisLeft().setAxisMinimum(0f);
            barChart.getAxisRight().setEnabled(false);
            barChart.getDescription().setEnabled(false);
            barChart.getXAxis().setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    Context ctx = requireContext();
                    if (value == 0f) {
                        return LanguageHelper.getTranslatedPriority(ctx, "Low");
                    } else if (value == 1f) {
                        return LanguageHelper.getTranslatedPriority(ctx, "Medium");
                    } else if (value == 2f) {
                        return LanguageHelper.getTranslatedPriority(ctx, "High");
                    } else {
                        return "";
                    }
                }
            });
            barChart.setFitBars(true);
            barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
            barChart.getXAxis().setGranularity(1f);
            barChart.invalidate();
        });
        viewModel.getTimeData().observe(getViewLifecycleOwner(), entries -> {
            if (entries == null || entries.isEmpty()) {
                lineChart.clear();
                return;
            }
            LineDataSet dataSet =
                    new LineDataSet(entries, getString(R.string.analytics_text_issue_over_time));
            LineData chart = new LineData(dataSet);
            lineChart.setData(chart);
            lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) {
                    long date = (long) value * 86400000;
                    java.text.SimpleDateFormat dateFormat =
                            new java.text.SimpleDateFormat("MM/dd");
                    return dateFormat.format(new java.util.Date(date));
                }
            });
            lineChart.getAxisLeft().setGranularity(1f);
            lineChart.getAxisLeft().setAxisMinimum(0f);
            lineChart.getAxisRight().setEnabled(false);
            lineChart.getDescription().setEnabled(false);
            lineChart.getXAxis().setDrawGridLines(false);
            lineChart.getAxisLeft().setDrawGridLines(false);
            lineChart.getAxisRight().setDrawGridLines(false);
            lineChart.invalidate();
        });
    }
}