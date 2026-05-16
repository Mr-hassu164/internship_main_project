package com.example.vidyavahini;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

public class RouteSelectionActivity extends AppCompatActivity {

    String[] routes = {
            "Route 12A: TN-33-N-2456 (Rural-College)",
            "Route 07: TN-33-N-8890 (Green-Valley)",
            "Route 22: TN-33-N-4412 (Main Road Shuttle)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_selection);

        ListView listView = findViewById(R.id.routeListView);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, routes);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            // Pass the selected route to MainActivity (The tracking page)
            Intent intent = new Intent(RouteSelectionActivity.this, MainActivity.class);
            intent.putExtra("ROUTE_NAME", routes[position]);
            startActivity(intent);
        });
    }
}
