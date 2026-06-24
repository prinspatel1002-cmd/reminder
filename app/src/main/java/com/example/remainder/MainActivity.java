package com.example.remainder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;
    Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        bottomNav = findViewById(R.id.bottomNav);

        // ✅ Default Screen (Home Fragment)
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // ✅ Bottom Navigation Click Listener
        bottomNav.setOnItemSelectedListener(item -> {

            if (item.getItemId() == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            }

            else if (item.getItemId() == R.id.nav_add) {
                // 👉 Open Add Reminder Activity
                Intent intent = new Intent(MainActivity.this, AddReminderActivity.class);
                startActivity(intent);
                return true;
            }

            else if (item.getItemId() == R.id.nav_profile) {
                // 👉 FIXED: correct context
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }

            return false;
        });

        // 🔔 Notification Setup
        createNotificationChannel();
        requestNotificationPermission();
    }

    // ✅ Fragment Loader (Prevents Reloading Same Fragment)
    private void loadFragment(Fragment fragment) {

        if (activeFragment != null &&
                activeFragment.getClass().equals(fragment.getClass())) {
            return;
        }

        activeFragment = fragment;

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

    // 🔔 Create Notification Channel
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            NotificationChannel channel = new NotificationChannel(
                    "reminder_channel",
                    "Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Reminder Notifications");

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    // 🔐 Request Notification Permission (Android 13+)
    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{"android.permission.POST_NOTIFICATIONS"},
                    101
            );
        }
    }
}