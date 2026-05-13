package com.ovnigym.app.logic;

import android.content.Context;
import android.content.SharedPreferences;
import com.ovnigym.app.database.entities.MisionEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AstroIAMotor {

    private Random random = new Random();

    // --- BASE DE DATOS DE EJERCICIOS POR CATEGORÍA ---
    private String[] ejerciciosFuerza = {
            "Sentadillas Estelares", "Flexiones de Gravedad Cero",
            "Press Militar Orbital", "Peso Muerto Lunar",
            "Dominadas en Anillos de Saturno", "Zancadas de Antimateria"
    };

    private String[] ejerciciosCardio = {
            "Carrera de Meteoritos", "Saltos Espaciales",
            "Escalada de Agujero Negro", "Burpees Supersónicos",
            "Sprint de Plasma"
    };

    private String[] ejerciciosRecuperacion = {
            "Meditación en el Vacío", "Estiramientos de Nebulosa",
            "Protocolo de Criogenización Activa", "Yoga de Pulsar"
    };

    /**
     * Genera una lista de misiones adaptadas al nivel, la fecha y el USUARIO ACTIVO.
     */
    public List<MisionEntity> generarPlanParaDia(Context context, String fecha, int nivelUsuario) {
        List<MisionEntity> misionesDia = new ArrayList<>();

        // 1. OBTENER EL USUARIO ACTUAL (Crucial para que no fallen los constructores)
        SharedPreferences prefs = context.getSharedPreferences("OVNI_DATA", Context.MODE_PRIVATE);
        String nickActual = prefs.getString("nick_actual", "Invitado");

        // 2. DETERMINAR EL TIPO DE ENTRENAMIENTO
        int diaDelMes = 1;
        try {
            diaDelMes = Integer.parseInt(fecha.substring(0, 2));
        } catch (Exception e) {
            diaDelMes = random.nextInt(28) + 1;
        }

        String tipoDia;
        if (diaDelMes % 4 == 0) {
            tipoDia = "RECUPERACION";
        } else if (diaDelMes % 2 == 0) {
            tipoDia = "FUERZA";
        } else {
            tipoDia = "CARDIO";
        }

        // 3. AJUSTAR VOLUMEN DE TRABAJO SEGÚN NIVEL
        int numEjercicios = 2 + (nivelUsuario / 5);
        if (numEjercicios > 5) numEjercicios = 5;

        // 4. GENERAR MISIONES ESPECÍFICAS
        if (tipoDia.equals("RECUPERACION")) {
            // CONSTRUCTOR CORREGIDO: Añadido nickActual al principio
            misionesDia.add(new MisionEntity(
                    nickActual,
                    fecha,
                    "Protocolo de Regeneración",
                    "Sesión de " + ejerciciosRecuperacion[random.nextInt(ejerciciosRecuperacion.length)] + " para estabilizar bioconectores.",
                    nivelUsuario,
                    "RECUPERACION"
            ));
        } else {
            for (int i = 0; i < numEjercicios; i++) {
                String titulo = (tipoDia.equals("FUERZA")) ?
                        ejerciciosFuerza[random.nextInt(ejerciciosFuerza.length)] :
                        ejerciciosCardio[random.nextInt(ejerciciosCardio.length)];

                int series = 3 + (nivelUsuario / 10);
                int reps = 8 + (nivelUsuario % 15);

                String dificultadPrefix = obtenerEtiquetaDificultad(nivelUsuario);
                String desc = dificultadPrefix + "\nRealizar " + series + " series de " + reps +
                        " repeticiones con control de oxígeno.";

                // CONSTRUCTOR CORREGIDO: Añadido nickActual al principio
                misionesDia.add(new MisionEntity(nickActual, fecha, titulo, desc, nivelUsuario, tipoDia));
            }
        }

        return misionesDia;
    }

    private String obtenerEtiquetaDificultad(int nivel) {
        if (nivel < 5) return "[NIVEL: RECLUTA - Gravedad 0.5G]";
        if (nivel < 15) return "[NIVEL: SOLDADO - Gravedad 1.0G]";
        if (nivel < 30) return "[NIVEL: COMANDANTE - Gravedad 1.5G]";
        return "[NIVEL: ELITE - Gravedad 2.0G]";
    }
}