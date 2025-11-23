package com.pm1ucenm.Ejercicio1_3.Configuraciones;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class ConexionSQLite extends SQLiteOpenHelper {

    public ConexionSQLite(@Nullable Context context, @Nullable String nombreBD, @Nullable SQLiteDatabase.CursorFactory factory, int version) {
        super(context, nombreBD, factory, version);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(Transacciones.CREAR_TABLA_PERSONAS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(Transacciones.ELIMINAR_TABLA_PERSONAS);
        onCreate(db);
    }
}
