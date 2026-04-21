package com.example.rubberinspection.ui;

import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Environment;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.DatePicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rubberinspection.R;
import com.example.rubberinspection.adapter.ReportsAdapter;
import com.example.rubberinspection.model.ReportModel;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReportsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private List<ReportModel> allReportsList;
    private ReportsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Inspection Reports");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        recyclerView = findViewById(R.id.recyclerReports);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        allReportsList = loadReports();
        adapter = new ReportsAdapter(this, new ArrayList<>(allReportsList));
        recyclerView.setAdapter(adapter);
    }

    private List<ReportModel> loadReports() {
        List<ReportModel> list = new ArrayList<>();
        File downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File[] files = downloads.listFiles((dir, name) ->
                name.endsWith(".pdf") && name.startsWith("RubberReport_"));

        if (files != null) {
            for (File f : files) {
                Date dateObj = new Date(f.lastModified());
                String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(dateObj);
                String time = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(dateObj);

                list.add(new ReportModel(
                        f.getName(),
                        f.getAbsolutePath(),
                        date,
                        time,
                        "Generated",
                        f.lastModified()
                ));
            }
        }
        list.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        return list;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.reports_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (item.getItemId() == R.id.action_filter_date) {
            pickFromDate();
            return true;
        } else if (item.getItemId() == R.id.action_filter_month) {
            showMonthPicker();
            return true;
        } else if (item.getItemId() == R.id.action_clear_filter) {
            updateList(allReportsList);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ---------- FROM TO DATE FILTER ----------

    private void pickFromDate() {
        Calendar fromCal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            fromCal.set(year, month, day, 0, 0, 0);
            pickToDate(fromCal.getTimeInMillis());
        }, fromCal.get(Calendar.YEAR), fromCal.get(Calendar.MONTH), fromCal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void pickToDate(long fromTime) {
        Calendar toCal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, day) -> {
            toCal.set(year, month, day, 23, 59, 59);
            filterByRange(fromTime, toCal.getTimeInMillis());
        }, toCal.get(Calendar.YEAR), toCal.get(Calendar.MONTH), toCal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void filterByRange(long from, long to) {
        List<ReportModel> filtered = new ArrayList<>();
        for (ReportModel r : allReportsList) {
            if (r.getTimestamp() >= from && r.getTimestamp() <= to) {
                filtered.add(r);
            }
        }
        updateList(filtered);
    }

    // ---------- MONTH PICKER ----------

    private void showMonthPicker() {
        Calendar cal = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    Calendar start = Calendar.getInstance();
                    start.set(year, month, 1, 0, 0, 0);

                    Calendar end = Calendar.getInstance();
                    end.set(year, month, start.getActualMaximum(Calendar.DAY_OF_MONTH), 23, 59, 59);

                    filterByRange(start.getTimeInMillis(), end.getTimeInMillis());
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));

        // Hide day spinner -> Month/Year only
        try {
            DatePicker dp = dialog.getDatePicker();
            dp.findViewById(getResources().getIdentifier("day", "id", "android")).setVisibility(android.view.View.GONE);
        } catch (Exception ignored) {}

        dialog.show();
    }

    private void updateList(List<ReportModel> newList) {
        adapter = new ReportsAdapter(this, newList);
        recyclerView.setAdapter(adapter);

        if (newList.isEmpty()) {
            Toast.makeText(this, "No reports found", Toast.LENGTH_SHORT).show();
        }
    }
}
