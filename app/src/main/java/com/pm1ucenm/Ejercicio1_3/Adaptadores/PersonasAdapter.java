package com.pm1ucenm.Ejercicio1_3.Adaptadores;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.pm1ucenm.Ejercicio1_3.Configuraciones.ConexionSQLite;
import com.pm1ucenm.Ejercicio1_3.Configuraciones.Transacciones;
import com.pm1ucenm.Ejercicio1_3.Modelos.Persona;
import com.pm1ucenm.Ejercicio1_3.R;

import java.util.ArrayList;
import java.util.List;

public class PersonasAdapter extends RecyclerView.Adapter<PersonasAdapter.PersonaViewHolder> {

    private final Context context;
    private final List<Persona> personasList;

    public PersonasAdapter(Context context, List<Persona> personasList) {
        this.context = context;
        this.personasList = personasList != null ? personasList : new ArrayList<>();
    }

    @NonNull
    @Override
    public PersonaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_persona_card, parent, false);
        return new PersonaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PersonaViewHolder holder, int position) {
        Persona persona = personasList.get(position);

        holder.nombre.setText(persona.getNombres());
        holder.apellidos.setText(persona.getApellidos());
        holder.edad.setText(String.valueOf(persona.getEdad()));
        holder.correo.setText(persona.getCorreo());
        holder.direccion.setText(persona.getDireccion());

        setupItemClickListeners(holder, persona);
    }

    @Override
    public int getItemCount() {
        return personasList.size();
    }

    public static class PersonaViewHolder extends RecyclerView.ViewHolder {
        public final CardView cardView;
        public final TextView nombre, apellidos, edad, correo, direccion;
        public final LinearLayout actions;
        public final ImageButton buttonEdit, buttonEliminar;

        public PersonaViewHolder(View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.persona_card);
            nombre = itemView.findViewById(R.id.text_nombre);
            apellidos = itemView.findViewById(R.id.text_apellidos);
            edad = itemView.findViewById(R.id.text_edad);
            correo = itemView.findViewById(R.id.text_correo);
            direccion = itemView.findViewById(R.id.text_direccion);
            actions = itemView.findViewById(R.id.persona_actions);
            buttonEdit = itemView.findViewById(R.id.button_edit);
            buttonEliminar = itemView.findViewById(R.id.button_eliminar);
        }
    }

    private void setupItemClickListeners(PersonaViewHolder holder, Persona persona) {
        holder.cardView.setOnClickListener(v ->
                holder.actions.setVisibility(holder.actions.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));

        holder.buttonEdit.setOnClickListener(v -> confirmarEdicion(v, persona));
        holder.buttonEliminar.setOnClickListener(v -> eliminarPersona(persona));
    }

    private void confirmarEdicion(View v, Persona persona) {
        new AlertDialog.Builder(context)
                .setTitle("Editar persona")
                .setMessage("¿Deseas editar a " + persona.getNombres() + "?")
                .setPositiveButton("Sí", (dialog, which) -> editarPersona(v, persona))
                .setNegativeButton("No", null)
                .show();
    }

    private void editarPersona(View v, Persona persona) {
        Bundle bundle = new Bundle();
        bundle.putInt("id", persona.getId());
        bundle.putString("Nombres", persona.getNombres());
        bundle.putString("Apellidos", persona.getApellidos());
        bundle.putInt("Edad", persona.getEdad());
        bundle.putString("Correo", persona.getCorreo());
        bundle.putString("Direccion", persona.getDireccion());

        androidx.navigation.NavController navController =
                androidx.navigation.Navigation.findNavController(v);
        navController.navigate(R.id.action_FirstFragment_to_SecondFragment, bundle);
    }

    private void eliminarPersona(Persona persona) {
        new AlertDialog.Builder(context)
                .setTitle("Eliminar persona")
                .setMessage("¿Deseas eliminar a " + persona.getNombres() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    ConexionSQLite conexion = new ConexionSQLite(context, Transacciones.DBNAME, null, 1);
                    SQLiteDatabase db = conexion.getWritableDatabase();
                    try {
                        int filas = db.delete(Transacciones.TABLA_PERSONAS, Transacciones.ID + "=?",
                                new String[]{String.valueOf(persona.getId())});
                        if (filas > 0) {
                            personasList.remove(persona);
                            notifyDataSetChanged();
                            alerta("Persona eliminada");
                        } else alerta("Error al eliminar persona");
                    } catch (Exception e) {
                        alerta("Error: " + e.getMessage());
                    } finally {
                        db.close();
                        conexion.close();
                    }
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void alerta(String mensaje) {
        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show();
    }

    public void updateList(List<Persona> newList) {
        personasList.clear();
        personasList.addAll(newList);
        notifyDataSetChanged();
    }
}