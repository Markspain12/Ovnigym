package com.ovnigym.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.WindowManager;
import androidx.appcompat.app.AppCompatActivity;
import com.ovnigym.app.R;

public class EnlistmentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Pantalla completa inmersiva
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_enlistment);

        new Handler().postDelayed(() -> {
            // Tras la simulación, vamos a la pantalla principal
            startActivity(new Intent(EnlistmentActivity.this, MainActivity.class));
            finish();
        }, 3000); // 3 segundos de espera
    }
}