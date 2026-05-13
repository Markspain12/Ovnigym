package com.ovnigym.app.logic;

public class RangoManager {
    public static final String[] RANGOS = {
            "RECLUTA", "EXPLORADOR", "CENTINELA", "CABALLERO ESTELAR", "COMANDANTE", "LEYENDA GALÁCTICA"
    };

    public static String obtenerNombreRango(int nivel) {
        if (nivel <= 0) return RANGOS[0];
        if (nivel > RANGOS.length) return RANGOS[RANGOS.length - 1];
        return RANGOS[nivel - 1];
    }

    public static int calcularXpNecesaria(int nivel) {
        return nivel * 300; // Nivel 1: 300XP, Nivel 2: 600XP...
    }
}