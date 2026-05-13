package com.ovnigym.app.ui.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.google.android.material.card.MaterialCardView;
import com.ovnigym.app.R;
import com.ovnigym.app.database.AppDatabase;
import com.ovnigym.app.database.entities.MisionEntity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PlanificacionFragment extends Fragment {
    private MaterialCardView cardFuerza, cardCardio, cardYoga;
    private View btnConfirmar;

    // Variables para capturar la selección del usuario
    private String tipoSeleccionado = "";
    private String tituloSeleccionado = "";
    private String descripcionSeleccionada = ""; // <--- NUEVA VARIABLE

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle saved) {
        return inflater.inflate(R.layout.fragment_planificacion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);
        cardFuerza = view.findViewById(R.id.card_fuerza);
        cardCardio = view.findViewById(R.id.card_cardio);
        cardYoga = view.findViewById(R.id.card_yoga);
        btnConfirmar = view.findViewById(R.id.btn_confirmar_mision);

        // Click para FUERZA
        cardFuerza.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionar("FUERZA",
                        "PROTOCOLO TITÁN",
                        "Entrenamiento de resistencia pesada enfocado en la hipertrofia y potencia muscular.",
                        cardFuerza);
            }
        });

        // Click para CARDIO
        cardCardio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionar("CARDIO",
                        "QUEMADOR NEBULAR",
                        "Circuito de alta intensidad diseñado para maximizar el gasto calórico y la resistencia.",
                        cardCardio);
            }
        });

        // Click para YOGA
        cardYoga.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                seleccionar("YOGA",
                        "FLUJO CÓSMICO",
                        "Sesión de movilidad y equilibrio para mejorar la flexibilidad y la conexión mental.",
                        cardYoga);
            }
        });

        // Botón Confirmar
        btnConfirmar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                guardarMisionYVolver();
            }
        });
    }

    private void seleccionar(String tipo, String titulo, String descripcion, MaterialCardView card) {
        // Restablecer grosores de borde de todas las tarjetas
        cardFuerza.setStrokeWidth(2);
        cardCardio.setStrokeWidth(2);
        cardYoga.setStrokeWidth(2);

        // Resaltar visualmente la tarjeta seleccionada
        card.setStrokeWidth(8);

        // Guardar los datos en las variables de clase
        this.tipoSeleccionado = tipo;
        this.tituloSeleccionado = titulo;
        this.descripcionSeleccionada = descripcion; // <--- SE GUARDA LA DESC DINÁMICA

        btnConfirmar.setVisibility(View.VISIBLE);
    }

    private void guardarMisionYVolver() {
        // CAPTURA DE DATOS: Creamos copias finales para el hilo secundario
        final String tituloFinal = this.tituloSeleccionado;
        final String tipoFinal = this.tipoSeleccionado;
        final String descFinal = this.descripcionSeleccionada;

        if (tituloFinal.isEmpty()) {
            Toast.makeText(getContext(), "Selecciona un protocolo primero", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                Context ctx = getContext();
                if (ctx == null) return;

                SharedPreferences p = ctx.getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
                String nick = p.getString("nick_actual", "Invitado");
                String hoy = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                // CREACIÓN DE LA MISIÓN CON LA DESCRIPCIÓN CORREGIDA
                MisionEntity m = new MisionEntity(
                        nick,
                        hoy,
                        tituloFinal,
                        descFinal,
                        1,
                        tipoFinal
                );

                AppDatabase.getDatabase(ctx).misionDao().insertarMision(m);

                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (isAdded()) {
                            Navigation.findNavController(requireView()).popBackStack();
                        }
                    }
                });
            }
        }).start();
    }
}