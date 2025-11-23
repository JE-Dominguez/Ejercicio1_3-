package com.pm1ucenm.Ejercicio1_3;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.appcompat.app.AlertDialog;

import com.pm1ucenm.Ejercicio1_3.Configuraciones.ConexionSQLite;
import com.pm1ucenm.Ejercicio1_3.Configuraciones.Transacciones;
import com.pm1ucenm.Ejercicio1_3.databinding.FragmentSecondBinding;

public class SecondFragment extends Fragment {

    private FragmentSecondBinding binding;
    private boolean modoEdicion = false;
    private int idPersona = -1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSecondBinding.inflate(inflater, container, false);

        cargarDatosSiEditando();
        binding.guardar.setOnClickListener(v -> guardarPersona());

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void cargarDatosSiEditando() {
        Bundle args = getArguments();
        if (args != null && args.containsKey("id")) {
            modoEdicion = true;
            idPersona = args.getInt("id", -1);
            binding.nombre.setText(args.getString("Nombres"));
            binding.apellidos.setText(args.getString("Apellidos"));
            binding.edad.setText(String.valueOf(args.getInt("Edad")));
            binding.correo.setText(args.getString("Correo"));
            binding.direccion.setText(args.getString("Direccion"));
        }
    }

    private void guardarPersona() {
        String nombres = binding.nombre.getText().toString().trim();
        String apellidos = binding.apellidos.getText().toString().trim();
        String edadStr = binding.edad.getText().toString().trim();
        String correo = binding.correo.getText().toString().trim();
        String direccion = binding.direccion.getText().toString().trim();

        if (nombres.isEmpty() || apellidos.isEmpty() || edadStr.isEmpty() || correo.isEmpty()) {
            mostrarAlerta("Complete todos los campos obligatorios");
            return;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadStr);
        } catch (NumberFormatException e) {
            mostrarAlerta("Edad inválida");
            return;
        }

        ConexionSQLite conexion = new ConexionSQLite(getContext(), Transacciones.DBNAME, null, 1);
        SQLiteDatabase db = conexion.getWritableDatabase();

        try {
            ContentValues valores = new ContentValues();
            valores.put(Transacciones.NOMBRES, nombres);
            valores.put(Transacciones.APELLIDOS, apellidos);
            valores.put(Transacciones.EDAD, edad);
            valores.put(Transacciones.CORREO, correo);
            valores.put(Transacciones.DIRECCION, direccion);

            if (modoEdicion && idPersona != -1) {
                int filas = db.update(Transacciones.TABLA_PERSONAS, valores,
                        Transacciones.ID + "=?", new String[]{String.valueOf(idPersona)});
                if (filas > 0) mostrarAlerta("Persona actualizada correctamente");
                else mostrarAlerta("Error al actualizar la persona");
            } else {
                long resultado = db.insert(Transacciones.TABLA_PERSONAS, null, valores);
                if (resultado > 0) mostrarAlerta("Persona guardada correctamente");
                else mostrarAlerta("Error al guardar la persona");
            }

            limpiarCampos();

        } catch (Exception e) {
            mostrarAlerta("Error en BD: " + e.getMessage());
        } finally {
            if (db != null && db.isOpen()) db.close();
            if (conexion != null) conexion.close();
        }
    }

    private void limpiarCampos() {
        binding.nombre.setText("");
        binding.apellidos.setText("");
        binding.edad.setText("");
        binding.correo.setText("");
        binding.direccion.setText("");
        modoEdicion = false;
        idPersona = -1;
    }

    private void mostrarAlerta(String mensaje) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Aviso")
                .setMessage(mensaje)
                .setPositiveButton("OK", null)
                .show();
    }
}
