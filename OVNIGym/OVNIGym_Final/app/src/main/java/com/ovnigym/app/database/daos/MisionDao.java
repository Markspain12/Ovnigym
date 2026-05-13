package com.ovnigym.app.database.daos;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.ovnigym.app.database.entities.MisionEntity;
import java.util.List;

@Dao
public interface MisionDao {
    @Insert
    void insertarMision(MisionEntity mision);

    @Query("SELECT * FROM misiones WHERE fecha = :fecha AND usuarioNick = :nick ORDER BY completada ASC")
    List<MisionEntity> obtenerMisionesPorFecha(String fecha, String nick);

    @Update
    void actualizarMision(MisionEntity mision);

    @Query("DELETE FROM misiones WHERE fecha = :fecha AND usuarioNick = :nick")
    void borrarMisionesDeFecha(String fecha, String nick);

    @Query("DELETE FROM misiones WHERE id = :id")
    void borrarMisionPorId(int id);
}