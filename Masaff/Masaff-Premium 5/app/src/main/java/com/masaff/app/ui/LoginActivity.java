package com.masaff.app.ui;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.masaff.app.R;

public class LoginActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), true);
        SharedPreferences preferences = getSharedPreferences("student", MODE_PRIVATE);
        if (preferences.getBoolean("signed_in", false)) {
            openDashboard();
            return;
        }
        setContentView(R.layout.activity_login);
        if (getSupportActionBar() != null) getSupportActionBar().hide();
        EditText name = findViewById(R.id.student_name);
        EditText id = findViewById(R.id.student_id);
        name.setText(preferences.getString("name", ""));
        findViewById(R.id.button_login).setOnClickListener(v -> {
            String studentName = name.getText().toString().trim();
            String studentId = id.getText().toString().trim();
            if (studentName.isEmpty()) { name.setError("Enter your name"); return; }
            if (!studentId.matches("[0-9]{10}")) { id.setError("Enter a 10-digit student ID"); return; }
            preferences.edit().putString("name", studentName).putBoolean("signed_in", true).apply();
            Toast.makeText(this, "Welcome to Masaff", Toast.LENGTH_SHORT).show();
            openDashboard();
        });
    }
    private void openDashboard() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
