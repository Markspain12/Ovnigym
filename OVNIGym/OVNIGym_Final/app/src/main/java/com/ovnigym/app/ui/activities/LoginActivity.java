package com.ovnigym.app.ui.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ovnigym.app.R;
import com.ovnigym.app.utils.NotificationHelper;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // COMPROBAR AUTO-LOGIN
        SharedPreferences prefs = getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        if (prefs.getBoolean("sesion_activa", false)) {
            irAHome();
            return;
        }

        setContentView(R.layout.activity_login);

        EditText etUsuario = findViewById(R.id.et_usuario);
        EditText etPassword = findViewById(R.id.et_password);
        CheckBox cbRecordar = findViewById(R.id.cb_recordar);
        Button btnEntrar = findViewById(R.id.btn_entrar);
        TextView tvRegistro = findViewById(R.id.tv_ir_a_registro); // NUEVO

        // Acción para ir al Registro
        tvRegistro.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        btnEntrar.setOnClickListener(v -> {
            String user = etUsuario.getText().toString().trim();
            String passInput = etPassword.getText().toString().trim();
            String passGuardada = prefs.getString(user, null);

            if (passGuardada != null && passGuardada.equals(passInput)) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("nick_actual", user);
                // Si marca recordar, la sesión queda activa para el próximo inicio
                editor.putBoolean("sesion_activa", cbRecordar.isChecked());
                editor.apply();

                NotificationHelper.sendMotiveNotification(this, "SISTEMAS CONECTADOS");
                irAHome();
            } else {
                Toast.makeText(this, "CREDENCIALES INVÁLIDAS", Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void irAHome() {
        startActivity(new Intent(this, EnlistmentActivity.class));
        finish();
    }
}