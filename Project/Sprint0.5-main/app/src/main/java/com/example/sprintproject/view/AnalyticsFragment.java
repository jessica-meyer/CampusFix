package com.example.sprintproject.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.sprintproject.viewmodel.AnalyticsViewModel;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;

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
    private String mParam1;
    private String mParam2;
    private PieChart pieChart;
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
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_analytics, container, false);
        pieChart = view.findViewById(R.id.pieChart);
        viewModel = new ViewModelProvider(this).get(AnalyticsViewModel.class);
        observeViewModel();
        viewModel.loadIssues();
        return view;
    }
    private void observeViewModel() {
        viewModel.getCategoryData().observe(getViewLifecycleOwner(), entries -> {
            if (entries == null || entries.isEmpty()) {
                pieChart.clear();
                pieChart.setNoDataText("No Issues Available");
                return;
            }
            PieDataSet dataSet = new PieDataSet(entries, "Issue Categories");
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
            pieChart.invalidate();
        });
    }
}