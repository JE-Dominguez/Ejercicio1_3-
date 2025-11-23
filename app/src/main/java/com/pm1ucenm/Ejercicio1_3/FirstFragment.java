package com.pm1ucenm.Ejercicio1_3;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.pm1ucenm.Ejercicio1_3.Adaptadores.PersonasAdapter;
import com.pm1ucenm.Ejercicio1_3.Configuraciones.ConexionSQLite;
import com.pm1ucenm.Ejercicio1_3.Configuraciones.Transacciones;
import com.pm1ucenm.Ejercicio1_3.Modelos.Persona;
import com.pm1ucenm.Ejercicio1_3.databinding.FragmentFirstBinding;

import java.util.ArrayList;
import java.util.List;

public class FirstFragment extends Fragment {

    private FragmentFirstBinding binding;
    private RecyclerView recyclerView;
    private List<Persona> listaPersonas;
    private PersonasAdapter personasAdapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFirstBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        inicializarRecyclerView();
        cargarPersonasDB();

        return root;
    }

    private void inicializarRecyclerView() {
        recyclerView = binding.personListRecyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        listaPersonas = new ArrayList<>();
        personasAdapter = new PersonasAdapter(getContext(), listaPersonas);
        recyclerView.setAdapter(personasAdapter);
    }


    private void cargarPersonasDB() {
        ConexionSQLite conexion = null;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            conexion = new ConexionSQLite(getContext(), Transacciones.DBNAME, null, 1);
            db = conexion.getReadableDatabase();
            listaPersonas.clear();

            cursor = db.rawQuery("SELECT * FROM " + Transacciones.TABLA_PERSONAS, null);

            if (cursor.moveToFirst()) {
                do {
                    Persona persona = new Persona();
                    persona.setId(cursor.getInt(cursor.getColumnIndexOrThrow(Transacciones.ID)));
                    persona.setNombres(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.NOMBRES)));
                    persona.setApellidos(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.APELLIDOS)));
                    persona.setEdad(cursor.getInt(cursor.getColumnIndexOrThrow(Transacciones.EDAD)));
                    persona.setCorreo(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.CORREO)));
                    persona.setDireccion(cursor.getString(cursor.getColumnIndexOrThrow(Transacciones.DIRECCION)));
                    listaPersonas.add(persona);
                } while (cursor.moveToNext());
            }

            if (personasAdapter != null) {
                personasAdapter.notifyDataSetChanged();
            }

            actualizarMensajeVacio();

        } catch (Exception e) {
            alerta("Error al cargar personas: " + e.getMessage());
        } finally {
            if (cursor != null) cursor.close();
            if (db != null) db.close();
            if (conexion != null) conexion.close();
        }
    }

    private void actualizarMensajeVacio() {
        if (listaPersonas.isEmpty()) {
            binding.personListRecyclerView.setVisibility(View.GONE);
            binding.textoVacio.setVisibility(View.VISIBLE);
        } else {
            binding.personListRecyclerView.setVisibility(View.VISIBLE);
            binding.textoVacio.setVisibility(View.GONE);
        }
    }

    private void alerta(String mensaje) {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Aviso")
                .setMessage(mensaje)
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

}
