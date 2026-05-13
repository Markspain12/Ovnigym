package com.ovnigym.app.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ovnigym.app.R;

public class NutritionFragment extends Fragment {

    private TextView tvReceta;
    private Button btnEscanear;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle saved) {
        // Inflamos el layout del escáner que creamos antes
        return inflater.inflate(R.layout.fragment_nutrition, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);

        tvReceta = view.findViewById(R.id.tv_receta_ia);
        btnEscanear = view.findViewById(R.id.btn_escanear);

        btnEscanear.setOnClickListener(v -> {
            generarRecomendacionIA();
        });
    }

    private void generarRecomendacionIA() {
        // Simulamos que la IA analiza el estado del recluta
        tvReceta.setText("ANALIZANDO BIOMÉTRICA...\n\n" +
                "Recomendación: Batido de Proteína Estelar con Creatina.\n" +
                "Objetivo: Recuperación de fibras tras misión de fuerza.\n" +
                "Hidratación sugerida: 500ml de plasma electrolítico (agua).");

        Toast.makeText(getContext(), "Escáner completado", Toast.LENGTH_SHORT).show();
    }
}