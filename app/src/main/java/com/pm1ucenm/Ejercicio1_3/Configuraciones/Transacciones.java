package com.pm1ucenm.Ejercicio1_3.Configuraciones;

public class Transacciones {

    // Nombre de la base de datos
    public static final String DBNAME = "PersonasDB";

    // Nombre de la tabla
    public static final String TABLA_PERSONAS = "personas";

    // Campos de la tabla personas
    public static final String ID = "id";
    public static final String NOMBRES = "Nombres";
    public static final String APELLIDOS = "Apellidos";
    public static final String EDAD = "Edad";
    public static final String CORREO = "Correo";
    public static final String DIRECCION = "Direccion";

    // Consulta SQL para crear la tabla
    public static final String CREAR_TABLA_PERSONAS =
            "CREATE TABLE " + TABLA_PERSONAS + " (" +
                    ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    NOMBRES + " TEXT, " +
                    APELLIDOS + " TEXT, " +
                    EDAD + " INTEGER, " +
                    CORREO + " TEXT, " +
                    DIRECCION + " TEXT);";

    // Consulta SQL para eliminar la tabla
    public static final String ELIMINAR_TABLA_PERSONAS =
            "DROP TABLE IF EXISTS " + TABLA_PERSONAS;

    // Consulta para obtener todos los registros
    public static final String SELECT_TODOS_PERSONAS =
            "SELECT * FROM " + TABLA_PERSONAS;
}
