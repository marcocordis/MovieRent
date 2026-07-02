package com.example.movierent;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class BuscarPeliculaActivity extends AppCompatActivity
        implements PeliculaAdapter.OnPeliculaClickListener {

    private EditText      etBuscar;
    private MaterialButton btnBuscar;
    private RecyclerView  rvResultados;
    private ProgressBar   progressBar;
    private TextView      tvSinResultados;
    private PeliculaAdapter adapter;
    private List<Pelicula> listaResultados = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buscar);

        etBuscar        = findViewById(R.id.etBuscar);
        btnBuscar       = findViewById(R.id.btnBuscar);
        rvResultados    = findViewById(R.id.rvResultados);
        progressBar     = findViewById(R.id.progressBar);
        tvSinResultados = findViewById(R.id.tvSinResultados);

        adapter = new PeliculaAdapter(this, listaResultados, this);
        rvResultados.setLayoutManager(new GridLayoutManager(this, 2));
        rvResultados.setAdapter(adapter);

        btnBuscar.setOnClickListener(v -> realizarBusqueda());

        // Cargar populares al inicio
        cargarPopulares();

        // Soporte botón atrás
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Buscar Películas");
        }
    }

    private void realizarBusqueda() {
        String query = etBuscar.getText().toString().trim();
        if (query.isEmpty()) {
            Toast.makeText(this, "Escribe el nombre de una película", Toast.LENGTH_SHORT).show();
            return;
        }
        mostrarCargando(true);

        new Thread(() -> {
            List<Pelicula> resultados = ApiClient.buscarPeliculas(query);
            runOnUiThread(() -> {
                mostrarCargando(false);
                listaResultados.clear();
                listaResultados.addAll(resultados);
                adapter.notifyDataSetChanged();
                tvSinResultados.setVisibility(resultados.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    private void cargarPopulares() {
        mostrarCargando(true);
        new Thread(() -> {
            List<Pelicula> populares = ApiClient.obtenerPopulares();
            runOnUiThread(() -> {
                mostrarCargando(false);
                listaResultados.clear();
                listaResultados.addAll(populares);
                adapter.notifyDataSetChanged();
                tvSinResultados.setVisibility(populares.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    private void mostrarCargando(boolean cargando) {
        progressBar.setVisibility(cargando ? View.VISIBLE : View.GONE);
        rvResultados.setVisibility(cargando ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onPeliculaClick(Pelicula pelicula) {
        Intent intent = new Intent(this, DetallePeliculaActivity.class);
        intent.putExtra("tmdb_id",    pelicula.getTmdbId());
        intent.putExtra("titulo",     pelicula.getTitulo());
        intent.putExtra("descripcion",pelicula.getDescripcion());
        intent.putExtra("genero",     pelicula.getGenero());
        intent.putExtra("puntuacion", pelicula.getPuntuacion());
        intent.putExtra("poster_url", pelicula.getPosterUrl());
        intent.putExtra("anio",       pelicula.getAnio());
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}