package com.masaff.app.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import com.masaff.app.R;
import com.masaff.app.data.IncidentReport;
import com.masaff.app.data.MasaffRepository;
import com.masaff.app.data.ParkingArea;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReportIncidentActivity extends BaseActivity {
    private MasaffRepository repository;
    private final List<ParkingArea> areas = new ArrayList<>();
    private Spinner areaSpinner, typeSpinner;
    private EditText locationEdit, descriptionEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_incident);
        setTitle("Report Incident");
        repository = MasaffRepository.getInstance(this);
        areas.addAll(repository.getParkingAreas());
        areaSpinner = findViewById(R.id.spinner_report_area);
        typeSpinner = findViewById(R.id.spinner_report_type);
        locationEdit = findViewById(R.id.edit_report_location);
        descriptionEdit = findViewById(R.id.edit_report_description);

        List<String> names = new ArrayList<>();
        for (ParkingArea area : areas) names.add(area.name);
        areaSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        typeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                Arrays.asList("Full parking", "Blocked access", "Accident", "Disabled parking misuse")));
        findViewById(R.id.button_submit_report).setOnClickListener(v -> validateAndConfirm());
    }

    private void validateAndConfirm() {
        String location = locationEdit.getText().toString().trim();
        String description = descriptionEdit.getText().toString().trim();
        if (location.isEmpty()) { locationEdit.setError("Enter a specific location"); return; }
        if (description.isEmpty()) { descriptionEdit.setError("Enter a description"); return; }
        new AlertDialog.Builder(this)
                .setTitle("Save incident report?")
                .setMessage("The report will be saved and can be reviewed later.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> saveReport(location, description))
                .show();
    }

    private void saveReport(String location, String description) {
        ParkingArea area = areas.get(areaSpinner.getSelectedItemPosition());
        repository.saveIncident(new IncidentReport(area.id, area.name,
                typeSpinner.getSelectedItem().toString(), description, location, System.currentTimeMillis()));
        Toast.makeText(this, "Report saved. Total reports: " + repository.incidentCount(), Toast.LENGTH_LONG).show();
        locationEdit.setText("");
        descriptionEdit.setText("");
    }
}
