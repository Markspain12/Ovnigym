package com.ovnigym.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.ovnigym.app.R;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Pantalla completa para inmersión total
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_splash);

        // MEJORA: Animación de entrada para el logo
        TextView logo = findViewById(R.id.logo_text);
        logo.setAlpha(0f); // Invisible al inicio
        logo.animate().alpha(1f).setDuration(2000); // Aparece suavemente en 2 segundos

        new Handler().postDelayed(() -> {
            // Tras 3 segundos de carga, saltamos al Login
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        }, 3000);
    }
}