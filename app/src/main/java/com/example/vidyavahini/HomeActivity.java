package com.example.vidyavahini;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        CardView trackBusCard = findViewById(R.id.trackBusCard);
        CardView routeInfoCard = findViewById(R.id.routeInfoCard);
        CardView profileCard = findViewById(R.id.profileCard);
        Button sosBtn = findViewById(R.id.sosBtn);

        trackBusCard.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, RouteSelectionActivity.class));
        });

        routeInfoCard.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ScheduleActivity.class));
        });

        profileCard.setOnClickListener(v -> {
            startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
        });

        sosBtn.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Emergency SOS")
                    .setMessage("Send alert to College and Emergency Contacts?")
                    .setPositiveButton("SEND", (dialog, which) -> {
                        android.widget.Toast.makeText(this, "SOS Sent!", android.widget.Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("CANCEL", null)
                    .show();
        });
    }
}
