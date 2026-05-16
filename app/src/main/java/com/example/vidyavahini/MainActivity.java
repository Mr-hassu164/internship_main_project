package com.example.vidyavahini;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView statusText, timeAgo, etaText;
    private Button pingBtn, breakdownBtn, safeReachBtn;
    private android.widget.ProgressBar routeProgressBar;
    private TextToSpeech tts;

    private DatabaseReference mDatabase;
    private String routeId;

    // Simulated landmarks for rural route
    private final String[] landmarks = {"Old Bridge", "Mango Grove Stop", "Village Square", "Railway Crossing", "College Gate"};
    private int currentLandmarkIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get Route from Intent
        String routeName = getIntent().getStringExtra("ROUTE_NAME");
        if (routeName == null) routeName = "Route 12A: TN-33-N-2456";

        // Create a unique Firebase key from the route name (removing spaces and special chars)
        routeId = routeName.replaceAll("[^a-zA-Z0-9]", "_");

        // Initialize Firebase
        mDatabase = FirebaseDatabase.getInstance().getReference("routes").child(routeId);

        // Link UI
        statusText = findViewById(R.id.statusText);
        timeAgo = findViewById(R.id.timeAgo);
        etaText = findViewById(R.id.etaText);
        routeProgressBar = findViewById(R.id.routeProgressBar);
        pingBtn = findViewById(R.id.pingBtn);
        breakdownBtn = findViewById(R.id.breakdownBtn);
        safeReachBtn = findViewById(R.id.safeReachBtn);
        
        TextView routeHeader = findViewById(R.id.routeHeader);
        routeHeader.setText("Route: " + routeName);

        // Initialize Text-to-Speech
        tts = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                tts.setLanguage(Locale.getDefault());
            }
        });

        // Listen for Real-time Updates
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String lastLocation = snapshot.child("lastLocation").getValue(String.class);
                    Long timestamp = snapshot.child("timestamp").getValue(Long.class);
                    String status = snapshot.child("status").getValue(String.class);

                    updateUI(lastLocation, timestamp, status);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });

        // Action: Ping
        pingBtn.setOnClickListener(v -> sendPing());

        // Action: Breakdown
        breakdownBtn.setOnClickListener(v -> reportBreakdown());

        // Action: Safe Reach
        safeReachBtn.setOnClickListener(v -> {
            String msg = "Arrived Safely! Notification sent to parents.";
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            speak(msg);
            // Launch the Safe Reach Notification Screen (Figure 6.4.5)
            startActivity(new Intent(MainActivity.this, SafeReachActivity.class));
        });
    }

    private void speak(String text) {
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void sendPing() {
        // Cycle through simulated landmarks for the demo
        String landmark = landmarks[currentLandmarkIndex];
        currentLandmarkIndex = (currentLandmarkIndex + 1) % landmarks.length;

        mDatabase.child("lastLocation").setValue(landmark);
        mDatabase.child("timestamp").setValue(System.currentTimeMillis());
        mDatabase.child("status").setValue("ON_TRACK");

        Toast.makeText(this, "Pinged: Bus at " + landmark, Toast.LENGTH_SHORT).show();
    }

    private void reportBreakdown() {
        mDatabase.child("status").setValue("BREAKDOWN");
        Toast.makeText(this, "Alert: Breakdown Reported!", Toast.LENGTH_LONG).show();
    }

    private void updateUI(String location, Long timestamp, String status) {
        if ("BREAKDOWN".equals(status)) {
            String msg = "Warning: Bus breakdown reported. Please find alternative transport.";
            statusText.setText("⚠️ BUS BREAKDOWN REPORTED");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            etaText.setText("Status: Find alternative transport");
            speak(msg);
        } else {
            statusText.setText("Bus just crossed: " + location);
            statusText.setTextColor(getResources().getColor(android.R.color.black));

            int currentIndex = getIndex(location);
            // Calculate progress (0 to 100)
            int progress = (int) (((float) (currentIndex + 1) / landmarks.length) * 100);
            routeProgressBar.setProgress(progress);

            // Simple simulated ETA logic (10 mins per stop)
            int remainingStops = (landmarks.length - 1) - currentIndex;
            int eta = remainingStops * 10;
            String etaMsg = (eta > 0 ? eta + " minutes" : "Arrived");
            etaText.setText("ETA at college: " + etaMsg);

            speak("Bus just crossed " + location + ". Estimated arrival in " + etaMsg);
        }

        if (timestamp != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            timeAgo.setText("Last updated at: " + sdf.format(new Date(timestamp)));
        }
    }

    private int getIndex(String location) {
        for (int i = 0; i < landmarks.length; i++) {
            if (landmarks[i].equals(location)) return i;
        }
        return 0;
    }
}
