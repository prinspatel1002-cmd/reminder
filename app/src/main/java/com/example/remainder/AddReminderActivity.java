package com.example.remainder;

import android.app.*;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class AddReminderActivity extends AppCompatActivity {

    EditText etTitle, etDescription;
    Spinner spinnerRepeat, spinnerPriority;
    Button btnDate, btnTime, btnSave;
    LinearLayout layoutDays;

    String selectedDate = "";
    String selectedTime = "";
    int reminderId = -1;

    DBHelper dbHelper;

    String[] repeatOptions = {"None", "Daily", "Weekly", "Custom"};
    String[] priorities = {"High", "Medium", "Low"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnSave = findViewById(R.id.btnSave);

        spinnerPriority = findViewById(R.id.spinnerPriority);
        spinnerRepeat = findViewById(R.id.spinnerRepeat);
        layoutDays = findViewById(R.id.layoutDays);


        dbHelper = new DBHelper(this);

        // Spinner
        spinnerRepeat.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, repeatOptions));

        spinnerPriority.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, priorities));


        spinnerRepeat.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                String type = spinnerRepeat.getSelectedItem().toString();

                if (type.equals("None")) {
                    btnDate.setVisibility(View.VISIBLE);
                    layoutDays.setVisibility(View.GONE);

                } else if (type.equals("Custom")) {
                    btnDate.setVisibility(View.GONE);
                    layoutDays.setVisibility(View.VISIBLE);

                } else {
                    btnDate.setVisibility(View.GONE);
                    layoutDays.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 🔥 EDIT MODE FIX
        if (getIntent() != null && getIntent().hasExtra("id")) {

            reminderId = getIntent().getIntExtra("id", -1);

            etTitle.setText(getIntent().getStringExtra("title"));
            etDescription.setText(getIntent().getStringExtra("description"));

            String datetime = getIntent().getStringExtra("datetime");
            String priority = getIntent().getStringExtra("priority");

            // Priority set
            for (int i = 0; i < priorities.length; i++) {
                if (priorities[i].equalsIgnoreCase(priority)) {
                    spinnerPriority.setSelection(i);
                    break;
                }
            }

            // DateTime set
            if (datetime != null && datetime.contains(" ")) {
                String[] parts = datetime.split(" ");
                selectedDate = parts[0];
                selectedTime = parts[1];

                btnDate.setText(selectedDate);
                btnTime.setText(selectedTime);
            }

            btnSave.setText("Update Reminder");
        }

        // Date Picker
        btnDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = day + "/" + (month + 1) + "/" + year;
                btnDate.setText(selectedDate);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Time Picker
        btnTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime = String.format("%02d:%02d", hour, minute);
                btnTime.setText(selectedTime);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), false).show();
        });

        // 🔥 SAVE / UPDATE FIX
        btnSave.setOnClickListener(v -> {

            String title = etTitle.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();

            if (title.isEmpty() || selectedDate.isEmpty() || selectedTime.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String datetime = selectedDate + " " + selectedTime;

            // ✅ DAY / MONTH FIX
            String dayStr = selectedDate.split("/")[0];

            String[] months = {"Jan","Feb","Mar","Apr","May","Jun","Jul","Aug","Sep","Oct","Nov","Dec"};
            int monthIndex = Integer.parseInt(selectedDate.split("/")[1]) - 1;
            String monthStr = months[monthIndex];

            // ✅ INSERT / UPDATE FIX
            if (reminderId == -1) {
                dbHelper.insertReminder(title, datetime, dayStr, monthStr, priority, description, "");
            } else {
                dbHelper.updateReminder(reminderId, title, datetime, dayStr, monthStr, priority, description, "",0);
            }

            // 🔔 Notification (unchanged)
            scheduleNotification(title, description);

            Toast.makeText(this, "Saved!", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    // 🔔 Notification (same as your working code)
    private void scheduleNotification(String title, String message) {

        try {
            String[] dateParts = selectedDate.split("/");
            String[] timeParts = selectedTime.split(":");

            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.DAY_OF_MONTH, Integer.parseInt(dateParts[0]));
            calendar.set(Calendar.MONTH, Integer.parseInt(dateParts[1]) - 1);
            calendar.set(Calendar.YEAR, Integer.parseInt(dateParts[2]));
            calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            calendar.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            calendar.set(Calendar.SECOND, 0);

            if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
                Toast.makeText(this, "Select future time", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ReminderReceiver.class);
            intent.putExtra("title", title);
            intent.putExtra("message", message);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this,
                    (int) System.currentTimeMillis(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null) {

                long triggerTime = calendar.getTimeInMillis();

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                                AlarmManager.RTC_WAKEUP,
                                triggerTime,
                                pendingIntent
                        );
                    } else {
                        startActivity(new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM));
                    }

                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                    alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                    );

                } else {

                    alarmManager.setExact(
                            AlarmManager.RTC_WAKEUP,
                            triggerTime,
                            pendingIntent
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}