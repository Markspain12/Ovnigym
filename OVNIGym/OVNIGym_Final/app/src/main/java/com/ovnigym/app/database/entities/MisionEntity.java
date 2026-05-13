package com.ovnigym.app.database.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "misiones")
public class MisionEntity {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public String usuarioNick;
    public String fecha;
    public String titulo;
    public String descripcion;
    public int nivelRequerido;
    public boolean completada;
    public String tipo;

    public MisionEntity(String usuarioNick, String fecha, String titulo, String descripcion, int nivelRequerido, String tipo) {
        this.usuarioNick = usuarioNick;
        this.fecha = fecha;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.nivelRequerido = nivelRequerido;
        this.tipo = tipo;
        this.completada = false;
    }
}