package com.ovnigym.app.logic;

public class Insignia {
    public String nombre;
    public String descripcion;
    public int nivelRequerido;
    public int misionesRequeridas;
    public boolean desbloqueada;

    public Insignia(String nombre, String descripcion, int nivelRequerido, int misionesRequeridas) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.nivelRequerido = nivelRequerido;
        this.misionesRequeridas = misionesRequeridas;
        this.desbloqueada = false;
    }
}