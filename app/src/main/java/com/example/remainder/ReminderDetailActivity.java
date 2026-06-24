package com.example.remainder;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ReminderDetailActivity extends AppCompatActivity {

    TextView txtTitle, txtDateTime, txtDescription;
    Button btnEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_detail);

        txtTitle = findViewById(R.id.txtTitle);
        txtDateTime = findViewById(R.id.txtDateTime);
        txtDescription = findViewById(R.id.txtDescription);
        btnEdit = findViewById(R.id.btnEdit);

        // 📥 Data receive
        String title = getIntent().getStringExtra("title");
        String datetime = getIntent().getStringExtra("datetime");

        txtTitle.setText(title);
        txtDateTime.setText(datetime);

        // 🔥 Edit button
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ReminderDetailActivity.this, AddReminderActivity.class);

            intent.putExtra("title", title);
            intent.putExtra("datetime", datetime);

            startActivity(intent);
        });
    }
}