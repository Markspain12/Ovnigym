package com.ovnigym.app.ui.activities;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.ovnigym.app.R;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etNick = findViewById(R.id.et_reg_nick);
        EditText etCorreo = findViewById(R.id.et_reg_correo);
        EditText etPass = findViewById(R.id.et_reg_password);
        EditText etPassRepeat = findViewById(R.id.et_reg_password_repeat);
        Button btnReg = findViewById(R.id.btn_confirmar_registro);

        btnReg.setOnClickListener(v -> {
            String nick = etNick.getText().toString().trim();
            String correo = etCorreo.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String passRep = etPassRepeat.getText().toString().trim();

            // Validaciones básicas
            if (nick.isEmpty() || correo.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "RELLENA TODOS LOS CAMPOS", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(passRep)) {
                Toast.makeText(this, "LAS CONTRASEÑAS NO COINCIDEN", Toast.LENGTH_SHORT).show();
                return;
            }

            // GUARDADO EN SHAREDPREFERENCES
            SharedPreferences prefs = getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();

            // Usamos el nick como CLAVE para guardar la contraseña
            editor.putString(nick, pass);
            editor.putString(nick + "_mail", correo);

            if (editor.commit()) {
                Toast.makeText(this, "RECLUTA " + nick + " REGISTRADO", Toast.LENGTH_LONG).show();
                finish(); // Volver al Login
            } else {
                Toast.makeText(this, "ERROR EN EL SISTEMA DE ALISTAMIENTO", Toast.LENGTH_SHORT).show();
            }
        });
    }
}