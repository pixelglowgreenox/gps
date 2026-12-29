package com.example.sensorlogger;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_LOCATION = 101;
    private static final String PREFS = "logger_prefs";

    private EditText inputDeviceId;
    private EditText inputEndpoint;
    private EditText inputInterval;
    private TextView txtStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputDeviceId = (EditText) findViewById(R.id.inputDeviceId);
        inputEndpoint = (EditText) findViewById(R.id.inputEndpoint);
        inputInterval = (EditText) findViewById(R.id.inputInterval);
        txtStatus = (TextView) findViewById(R.id.txtStatus);

        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        inputDeviceId.setText(prefs.getString("device_id", "oldie-1"));
        inputEndpoint.setText(prefs.getString("endpoint", "http://192.168.1.50:8080/ingest"));
        inputInterval.setText(String.valueOf(prefs.getInt("interval_sec", 5)));

        Button btnStart = (Button) findViewById(R.id.btnStart);
        Button btnStop = (Button) findViewById(R.id.btnStop);

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ensureLocationPermission()) {
                    startLoggingService();
                }
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopService(new Intent(MainActivity.this, TrackerService.class));
                txtStatus.setText("Status: Gestoppt");
            }
        });
    }

    private boolean ensureLocationPermission() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == REQ_LOCATION && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startLoggingService();
        } else {
            txtStatus.setText("Status: Standort-Berechtigung fehlt");
        }
    }

    private void startLoggingService() {
        String deviceId = inputDeviceId.getText().toString().trim();
        String endpoint = inputEndpoint.getText().toString().trim();
        int intervalSec = 5;
        try {
            intervalSec = Math.max(1, Integer.parseInt(inputInterval.getText().toString().trim()));
        } catch (NumberFormatException ignored) {
        }

        SharedPreferences.Editor editor = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        editor.putString("device_id", deviceId);
        editor.putString("endpoint", endpoint);
        editor.putInt("interval_sec", intervalSec);
        editor.apply();

        Intent intent = new Intent(this, TrackerService.class);
        intent.putExtra("device_id", deviceId);
        intent.putExtra("endpoint", endpoint);
        intent.putExtra("interval_sec", intervalSec);
        startService(intent);

        txtStatus.setText("Status: Aktiv (" + intervalSec + "s Intervall)");
    }
}
