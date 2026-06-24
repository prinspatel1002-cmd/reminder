package com.example.remainder;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import android.net.Uri;
import android.provider.MediaStore;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgProfile;
    private static final int PICK_IMAGE = 1;
    private TextView txtTotal, txtCompleted, txtPending;
    private TextView txtName;
    private SwitchCompat switchNotification, switchDarkMode;

    private DBHelper dbHelper;
    private SharedPreferences prefs;

    @SuppressLint("WrongViewCast")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 🔥 Init Views
        txtTotal = findViewById(R.id.txtTotal);
        txtCompleted = findViewById(R.id.txtCompleted);
        txtPending = findViewById(R.id.txtPending);
        txtName = findViewById(R.id.txtName);

        switchNotification = findViewById(R.id.switchNotification);
        switchDarkMode = findViewById(R.id.switchDarkMode);

        imgProfile = findViewById(R.id.profileImage);

        dbHelper = new DBHelper(this);

        // ✅ IMPORTANT: prefs FIRST INIT
        prefs = getSharedPreferences("settings", MODE_PRIVATE);

        // ✅ SAFE IMAGE LOAD (CRASH FIX)
        String imgUri = prefs.getString("profile_img", null);

        if (imgUri != null && !imgUri.isEmpty()) {
            try {
                Uri uri = Uri.parse(imgUri);
                imgProfile.setImageURI(uri);
            } catch (Exception e) {
                e.printStackTrace();
                imgProfile.setImageResource(R.drawable.circle_bg);
            }
        } else {
            imgProfile.setImageResource(R.drawable.circle_gradient_bg);
        }

        // 📸 Change Photo
        findViewById(R.id.btnChangePhoto).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.setType("image/*");
            intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivityForResult(intent, PICK_IMAGE);
        });

        // 🔥 Restore Settings
        switchNotification.setChecked(prefs.getBoolean("notification", true));
        switchDarkMode.setChecked(prefs.getBoolean("darkmode", false));

        // 🔥 Load Username
        String name = prefs.getString("username", "Your Name");
        txtName.setText(name);

        // 🔥 Load Stats
        loadStats();

        // 🔔 Notification Toggle
        switchNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("notification", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Notifications ON" : "Notifications OFF",
                    Toast.LENGTH_SHORT).show();
        });

        // 🌙 Dark Mode Toggle
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            prefs.edit().putBoolean("darkmode", isChecked).apply();
            Toast.makeText(this,
                    isChecked ? "Dark Mode ON" : "Dark Mode OFF",
                    Toast.LENGTH_SHORT).show();
        });

        // 🔥 Bottom Navigation
        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        if (bottomNav != null) {

            bottomNav.setSelectedItemId(R.id.nav_profile);

            bottomNav.setOnItemSelectedListener(item -> {

                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                    return true;
                }

                if (id == R.id.nav_add) {
                    startActivity(new Intent(this, AddReminderActivity.class));
                    return true;
                }

                return id == R.id.nav_profile;
            });
        }

        // ✏ Edit Profile
        findViewById(R.id.btnEditProfile).setOnClickListener(v -> {

            EditText input = new EditText(this);
            input.setHint("Enter your name");

            new AlertDialog.Builder(this)
                    .setTitle("Edit Name")
                    .setView(input)
                    .setPositiveButton("Save", (dialog, which) -> {

                        String newName = input.getText().toString().trim();

                        if (!newName.isEmpty()) {
                            prefs.edit().putString("username", newName).apply();
                            txtName.setText(newName);
                            Toast.makeText(this, "Name Updated!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                        }

                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // ℹ About
        findViewById(R.id.txtAbout).setOnClickListener(v -> {
            Toast.makeText(this,
                    "Reminder App v1.0\nMade by You 😎",
                    Toast.LENGTH_LONG).show();
        });
    }

    // ✅ RESULT FIX (CRASH SAFE)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {

            Uri uri = data.getData();

            try {
                // 🔥 IMPORTANT LINE (PERMISSION SAVE)
                getContentResolver().takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );

                imgProfile.setImageURI(uri);

                // 🔥 SAVE URI
                prefs.edit().putString("profile_img", uri.toString()).apply();

            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Image failed!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 🔥 Stats
    private void loadStats() {

        ArrayList<ReminderModel> list = dbHelper.getAllReminders();

        int total = list.size();
        int completed = 0;
        int pending = total - completed;

        txtTotal.setText("" + total);
        txtCompleted.setText("" + completed);
        txtPending.setText("" + pending);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }
}