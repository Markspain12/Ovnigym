package com.ovnigym.app.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.ovnigym.app.R;
import com.ovnigym.app.logic.Insignia;
import com.ovnigym.app.logic.RangoManager;
import com.ovnigym.app.ui.activities.LoginActivity;

import java.util.ArrayList;
import java.util.List;

public class ProfileFragment extends Fragment {

    private GridLayout gridInsignias;
    private TextView tvNick, tvRango, tvMisiones, tvLvl, tvXpDetalle;
    private ProgressBar pbXP;
    private MaterialButton btnCerrarSesion;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle saved) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);

        gridInsignias = view.findViewById(R.id.grid_insignias);
        tvNick = view.findViewById(R.id.tv_perfil_nick);
        tvRango = view.findViewById(R.id.tv_rango_nombre);
        tvMisiones = view.findViewById(R.id.tv_stats_misiones);
        tvLvl = view.findViewById(R.id.tv_stats_rango);
        tvXpDetalle = view.findViewById(R.id.tv_xp_detalle);
        pbXP = view.findViewById(R.id.pb_experiencia);
        btnCerrarSesion = view.findViewById(R.id.btn_cerrar_sesion);

        if (btnCerrarSesion != null) {
            btnCerrarSesion.setOnClickListener(v -> ejecutarEyeccionSesion());
        }

        // Carga inicial
        actualizarDatosPerfil();
    }

    private void ejecutarEyeccionSesion() {
        SharedPreferences prefs = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        prefs.edit().putBoolean("sesion_activa", false).apply();

        Toast.makeText(requireContext(), "SESIÓN EYECTADA", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);

        if (getActivity() != null) getActivity().finish();
    }

    private void actualizarDatosPerfil() {
        if (!isAdded() || getContext() == null) return;

        SharedPreferences prefs = requireContext().getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);

        // 1. OBTENEMOS EL NICK ACTUAL
        String nick = prefs.getString("nick_actual", "RECLUTA");

        // 2. OBTENEMOS XP Y MISIONES USANDO LA CLAVE DEL USUARIO
        // Importante: "xp_" + nick debe coincidir con lo que pusimos en HomeFragment
        int xpTotal = prefs.getInt("xp_" + nick, 0);
        int misionesTotal = prefs.getInt("misiones_total_" + nick, 0);

        // 3. CÁLCULO DINÁMICO DE NIVEL (Ejemplo: cada 500 XP subes nivel)
        int nivel = (xpTotal / 500) + 1;
        int xpEnEsteNivel = xpTotal % 500;
        int xpNecesariaSiguiente = 500; // Puedes usar RangoManager.calcularXpNecesaria(nivel) si lo tienes

        // 4. ACTUALIZACIÓN DE TEXTOS
        tvNick.setText(nick.toUpperCase());
        if(tvRango != null) tvRango.setText(RangoManager.obtenerNombreRango(nivel));
        if(tvMisiones != null) tvMisiones.setText(misionesTotal + "\nMisiones");
        if(tvLvl != null) tvLvl.setText("LVL\n" + nivel);
        if(tvXpDetalle != null) tvXpDetalle.setText(xpEnEsteNivel + " / " + xpNecesariaSiguiente + " XP");

        // 5. ANIMACIÓN DE LA BARRA
        if(pbXP != null) {
            pbXP.setMax(xpNecesariaSiguiente);
            android.animation.ObjectAnimator.ofInt(pbXP, "progress", 0, xpEnEsteNivel)
                    .setDuration(1000)
                    .start();
        }

        renderizarInsignias(nivel, misionesTotal);
    }

    private void renderizarInsignias(int nivel, int misiones) {
        if (gridInsignias == null) return;
        gridInsignias.removeAllViews();
        List<Insignia> lista = calcularLogros(nivel, misiones);
        for (Insignia ins : lista) {
            View itemView = getLayoutInflater().inflate(R.layout.item_insignia, gridInsignias, false);
            ImageView icon = itemView.findViewById(R.id.img_insignia);
            TextView name = itemView.findViewById(R.id.tv_insignia_nombre);

            if (ins.desbloqueada) {
                icon.setAlpha(1.0f);
                icon.setColorFilter(Color.parseColor("#39FF14"));
                name.setText(ins.nombre);
                name.setTextColor(Color.WHITE);
            } else {
                icon.setAlpha(0.2f);
                icon.setColorFilter(Color.GRAY);
                name.setText("BLOQUEADA");
                name.setTextColor(Color.parseColor("#40FFFFFF"));
            }

            itemView.setOnClickListener(v ->
                    Toast.makeText(requireContext(),
                            (ins.desbloqueada ? "LOGRADO: " : "REQUISITOS: ") + ins.descripcion,
                            Toast.LENGTH_SHORT).show()
            );
            gridInsignias.addView(itemView);
        }
    }

    private List<Insignia> calcularLogros(int nivel, int misiones) {
        List<Insignia> insignias = new ArrayList<>();
        insignias.add(new Insignia("PRIMER CONTACTO", "Completa 1 misión", 0, 1));
        insignias.add(new Insignia("PIONERO LUNAR", "Alcanza el Nivel 5", 5, 0));
        insignias.add(new Insignia("VETERANO ORIÓN", "Completa 25 misiones", 0, 25));
        insignias.add(new Insignia("DIOS ESTELAR", "Alcanza el Nivel 50", 50, 0));

        for (Insignia i : insignias) {
            if (nivel >= i.nivelRequerido && misiones >= i.misionesRequeridas) {
                i.desbloqueada = true;
            }
        }
        return insignias;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Recarga los datos cada vez que el usuario vuelve a esta pantalla
        actualizarDatosPerfil();
    }
}