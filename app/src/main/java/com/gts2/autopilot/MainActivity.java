package com.gts2.autopilot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private TextView status;
    private EditText xPercent;
    private EditText yPercent;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(28, 24, 28, 24);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("GTS2 AutoPilot");
        title.setTextSize(28);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("\nİlk sürüm: servis kontrolü, tek dokunuş ve kısa gaz basılı tutma testi. Bu henüz kendi kendine yol takibi veya direksiyon kontrolü değildir.\n");
        info.setTextSize(16);
        layout.addView(info);

        status = new TextView(this);
        status.setTextSize(16);
        layout.addView(status);
        updateStatus();

        Button settings = new Button(this);
        settings.setText("Erişilebilirlik ayarlarını aç");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(settings);

        TextView calibration = new TextView(this);
        calibration.setText("\nDokunma testi koordinatları (ekran yüzdesi)");
        calibration.setTextSize(16);
        layout.addView(calibration);

        xPercent = new EditText(this);
        xPercent.setSingleLine(true);
        xPercent.setInputType(2);
        xPercent.setHint("X yüzdesi (0-100), ör. 50");
        xPercent.setText(getPreferences(MODE_PRIVATE).getString("x_percent", "50"));
        layout.addView(xPercent);

        yPercent = new EditText(this);
        yPercent.setSingleLine(true);
        yPercent.setInputType(2);
        yPercent.setHint("Y yüzdesi (0-100), ör. 50");
        yPercent.setText(getPreferences(MODE_PRIVATE).getString("y_percent", "50"));
        layout.addView(yPercent);

        Button testTap = new Button(this);
        testTap.setText("Seçilen noktaya tek dokunuş gönder");
        testTap.setOnClickListener(v -> sendTestTap());
        layout.addView(testTap);

        Button driveTest = new Button(this);
        driveTest.setText("OYUNA GEÇ — 5 SN SONRA GAZ TESTİ");
        driveTest.setOnClickListener(v -> {
            try {
                int x = Integer.parseInt(xPercent.getText().toString().trim());
                int y = Integer.parseInt(yPercent.getText().toString().trim());
                if (x < 0 || x > 100 || y < 0 || y > 100) throw new NumberFormatException();
                boolean started = AutoPilotAccessibilityService.startStraightTest(x, y);
                Toast.makeText(this, started
                        ? "5 saniye içinde oyuna geç. Gaz testi başlayacak; durdurmak için ACİL DURDUR'a bas."
                        : "Önce erişilebilirlik servisini etkinleştir.", Toast.LENGTH_LONG).show();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "X ve Y değerleri 0 ile 100 arasında olmalı", Toast.LENGTH_LONG).show();
            }
        });
        layout.addView(driveTest);

        Button check = new Button(this);
        check.setText("Servis durumunu yenile");
        check.setOnClickListener(v -> updateStatus());
        layout.addView(check);

        Button stop = new Button(this);
        stop.setText("ACİL DURDUR");
        stop.setOnClickListener(v -> {
            AutoPilotAccessibilityService.stopAutomation();
            Toast.makeText(this, "Otomasyon durduruldu", Toast.LENGTH_SHORT).show();
            updateStatus();
        });
        layout.addView(stop);

        setContentView(layout);
    }

    @Override protected void onPause() {
        saveCoordinates();
        super.onPause();
    }

    private void saveCoordinates() {
        if (xPercent == null || yPercent == null) return;
        getPreferences(MODE_PRIVATE).edit()
                .putString("x_percent", xPercent.getText().toString().trim())
                .putString("y_percent", yPercent.getText().toString().trim())
                .apply();
    }

    @Override protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {
        status.setText(AutoPilotAccessibilityService.isRunning()
                ? "Servis: BAĞLI" : "Servis: KAPALI — Ayarlardan etkinleştir");
    }

    private void sendTestTap() {
        if (!AutoPilotAccessibilityService.isRunning()) {
            Toast.makeText(this, "Önce erişilebilirlik servisini etkinleştir", Toast.LENGTH_LONG).show();
            return;
        }
        try {
            int x = Integer.parseInt(xPercent.getText().toString().trim());
            int y = Integer.parseInt(yPercent.getText().toString().trim());
            if (x < 0 || x > 100 || y < 0 || y > 100) throw new NumberFormatException();
            boolean sent = AutoPilotAccessibilityService.tapAtPercent(x, y);
            Toast.makeText(this, sent ? "Tek dokunuş gönderildi" : "Dokunuş gönderilemedi", Toast.LENGTH_SHORT).show();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "X ve Y değerleri 0 ile 100 arasında olmalı", Toast.LENGTH_LONG).show();
        }
    }
}
