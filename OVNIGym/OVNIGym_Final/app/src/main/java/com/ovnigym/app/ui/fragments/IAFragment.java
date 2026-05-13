package com.ovnigym.app.ui.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.ovnigym.app.R;
import com.ovnigym.app.database.AppDatabase;
import com.ovnigym.app.database.entities.MisionEntity;
import com.ovnigym.app.logic.WgerService;

import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class IAFragment extends Fragment {

    private TextView tvChatLog;
    private EditText etInput;
    private ScrollView scrollChat;
    private AppDatabase db;
    private String objetivoDetectado = "";
    private String descripcionEjercicio = ""; // Guardaremos la descripción del JSON aquí
    private int estadoConversacion = 0;

    public IAFragment() { super(R.layout.fragment_ia); }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);

        db = AppDatabase.getDatabase(requireContext());
        tvChatLog = view.findViewById(R.id.tv_chat_log);
        etInput = view.findViewById(R.id.et_chat_input);
        scrollChat = view.findViewById(R.id.scroll_chat);
        Button btnSend = view.findViewById(R.id.btn_send_chat);

        btnSend.setOnClickListener(v -> {
            String msj = etInput.getText().toString().trim();
            if (msj.isEmpty()) return;

            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            tvChatLog.append("\nRECLUTA: " + msj.toUpperCase());
            etInput.setText("");
            ocultarTeclado(v);

            tvChatLog.postDelayed(() -> procesarIA(msj.toLowerCase()), 600);
            autoScroll();
        });
    }

    private void procesarIA(String mensaje) {
        String respuesta = "";

        if (estadoConversacion == 0) {
            if (mensaje.contains("espalda") || mensaje.contains("pierna") ||
                    mensaje.contains("pecho") || mensaje.contains("brazo") || mensaje.contains("hombro")) {

                objetivoDetectado = mensaje.toUpperCase();

                // Buscamos el ejercicio en el JSON según lo que pidió el usuario
                descripcionEjercicio = buscarEjercicioEnJson(mensaje);

                respuesta = "ASTRO-COACH: Escaneando sector " + objetivoDetectado + "...\n" +
                        "He localizado un ejercicio óptimo en la base de datos.\n" +
                        "¿En qué fecha aterrizamos esta misión? (Ej: " + getFechaHoy() + " o escribe 'hoy')";
                estadoConversacion = 1;
            } else if (mensaje.contains("hola") || mensaje.contains("saludos")) {
                respuesta = "ASTRO-COACH: Saludos, Recluta. Indica un grupo muscular para iniciar el protocolo de entrenamiento (Pecho, Espalda, Piernas, etc).";
            } else {
                respuesta = "ASTRO-COACH: Comando no reconocido. Especifica un sector: PECHO, PIERNAS, ESPALDA o BRAZOS.";
            }
        } else if (estadoConversacion == 1) {
            try {
                String fechaFinal = mensaje.contains("hoy") ? getFechaHoy() : mensaje;

                // 1. Obtener el nick actual del usuario
                SharedPreferences prefs = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
                String nickActual = prefs.getString("nick_actual", "Invitado");

                // 2. Crear la misión con el CONSTRUCTOR CORREGIDO (6 parámetros)
                MisionEntity nuevaMision = new MisionEntity(
                        nickActual,        // usuarioNick (NUEVO)
                        fechaFinal,        // fecha
                        "PROTOCOLO " + objetivoDetectado, // titulo
                        descripcionEjercicio, // descripción sacada del JSON
                        1,                 // nivel
                        "IA"               // tipo
                );

                new Thread(() -> {
                    db.misionDao().insertarMision(nuevaMision);
                    new Handler(Looper.getMainLooper()).post(() -> {
                        tvChatLog.append("\n\nASTRO-COACH: ¡MISIÓN SINCRONIZADA EN EL RADAR!\nObjetivo registrado para el " + fechaFinal);
                        autoScroll();
                    });
                }).start();

                respuesta = "ASTRO-COACH: ¿Deseas iniciar otro protocolo muscular?";
                estadoConversacion = 0;
            } catch (Exception e) {
                respuesta = "ASTRO-COACH: Error en enlace de datos. Reintenta la fecha.";
            }
        }

        tvChatLog.append("\n\n" + respuesta);
        autoScroll();
    }

    // LÓGICA PARA BUSCAR EN EL JSON DE 30 EJERCICIOS
    private String buscarEjercicioEnJson(String musculo) {
        try {
            InputStream is = requireContext().getAssets().open("ejercicios.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, StandardCharsets.UTF_8);

            Gson gson = new Gson();
            Type listType = new TypeToken<List<WgerService.ExerciseDetailed>>(){}.getType();
            List<WgerService.ExerciseDetailed> lista = gson.fromJson(json, listType);

            List<WgerService.ExerciseDetailed> filtrados = new ArrayList<>();

            for (WgerService.ExerciseDetailed e : lista) {
                String nombre = e.name.toLowerCase();
                String desc = e.description.toLowerCase();
                // Si el nombre o la descripción contienen lo que el usuario pidió
                if (nombre.contains(musculo) || desc.contains(musculo)) {
                    filtrados.add(e);
                }
            }

            if (!filtrados.isEmpty()) {
                Collections.shuffle(filtrados);
                return "EJERCICIO: " + filtrados.get(0).name + ". " + filtrados.get(0).description;
            } else {
                return "Completar entrenamiento intensivo de " + musculo;
            }

        } catch (Exception e) {
            return "Entrenamiento de " + musculo + " nivel 1.";
        }
    }

    private String getFechaHoy() {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
    }

    private void autoScroll() {
        scrollChat.post(() -> scrollChat.fullScroll(View.FOCUS_DOWN));
    }

    private void ocultarTeclado(View v) {
        if (getContext() != null) {
            InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        }
    }
}