package com.gts2.autopilot;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 40, 32, 32);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("GTS2 AutoPilot");
        title.setTextSize(28);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("\nLenovo TB321FU için ilk uygulama iskeleti.\n\nBu sürüm otomatik sürüş yapmaz. Önce erişilebilirlik servisini kurup bağlantıyı doğrular. Oyun kontrolü ve yol algılama sonraki aşamada eklenecek.\n");
        info.setTextSize(16);
        layout.addView(info);

        status = new TextView(this);
        status.setText("Durum: Servis kontrol edilmedi");
        status.setTextSize(16);
        layout.addView(status);

        Button settings = new Button(this);
        settings.setText("Erişilebilirlik ayarlarını aç");
        settings.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(settings);

        Button check = new Button(this);
        check.setText("Servis durumunu kontrol et");
        check.setOnClickListener(v -> {
            boolean enabled = AutoPilotAccessibilityService.isRunning();
            status.setText(enabled ? "Durum: Servis bağlı" : "Durum: Servis kapalı");
        });
        layout.addView(check);

        Button stop = new Button(this);
        stop.setText("Acil durdurma");
        stop.setOnClickListener(v -> {
            AutoPilotAccessibilityService.stopAutomation();
            status.setText("Durum: Durduruldu");
        });
        layout.addView(stop);

        setContentView(layout);
    }
}
