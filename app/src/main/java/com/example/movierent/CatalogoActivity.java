package com.example.movierent;


import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;

public class CatalogoActivity extends AppCompatActivity
        implements CatalogoAdapter.OnItemActionListener {

    private RecyclerView   rvCatalogo;
    private CatalogoAdapter adapter;
    private List<Pelicula> listaPeliculas = new ArrayList<>();
    private TabLayout      tabLayout;
    private TextView       tvVacio;

    private String filtroActual = "todas";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        rvCatalogo = findViewById(R.id.rvCatalogo);
        tabLayout  = findViewById(R.id.tabLayoutCatalogo);
        tvVacio    = findViewById(R.id.tvCatalogoVacio);

        adapter = new CatalogoAdapter(this, listaPeliculas, this);
        rvCatalogo.setLayoutManager(new LinearLayoutManager(this));
        rvCatalogo.setAdapter(adapter);

        // Leer filtro del Intent
        String filtroExtra = getIntent().getStringExtra("filtro");
        if ("alquiladas".equals(filtroExtra)) {
            filtroActual = "alquiladas";
            tabLayout.selectTab(tabLayout.getTabAt(2));
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()) {
                    case 0: filtroActual = "todas";      break;
                    case 1: filtroActual = "disponibles"; break;
                    case 2: filtroActual = "alquiladas";  break;
                }
                cargarPeliculas();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Catálogo");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarPeliculas();
    }

    private void cargarPeliculas() {
        String estado = null;
        switch (filtroActual) {
            case "disponibles": estado = "disponible"; break;
            case "alquiladas":  estado = "alquilada";  break;
        }

        String finalEstado = estado;
        new Thread(() -> {
            List<Pelicula> resultados = ApiClient.obtenerCatalogo(finalEstado);
            runOnUiThread(() -> {
                listaPeliculas.clear();
                listaPeliculas.addAll(resultados);
                adapter.notifyDataSetChanged();
                tvVacio.setVisibility(listaPeliculas.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    @Override
    public void onAlquilar(Pelicula pelicula) {
        Intent intent = new Intent(this, AlquilarActivity.class);
        intent.putExtra("pelicula_id", pelicula.getId());
        intent.putExtra("titulo",      pelicula.getTitulo());
        intent.putExtra("precio",      pelicula.getPrecioAlquiler());
        startActivity(intent);
    }

    @Override
    public void onDevolver(Pelicula pelicula) {
        new Thread(() -> {
            boolean ok = ApiClient.devolverPelicula(pelicula.getId());
            runOnUiThread(() -> {
                android.widget.Toast.makeText(this,
                        ok ? "✓ Película devuelta" : "Error al devolver",
                        android.widget.Toast.LENGTH_SHORT).show();
                if (ok) cargarPeliculas();
            });
        }).start();
    }

    @Override
    public void onEliminar(Pelicula pelicula) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Eliminar película")
                .setMessage("¿Deseas eliminar \"" + pelicula.getTitulo() + "\" del catálogo?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    new Thread(() -> {
                        boolean ok = ApiClient.eliminarPelicula(pelicula.getId());
                        runOnUiThread(() -> {
                            if (ok) cargarPeliculas();
                            android.widget.Toast.makeText(this,
                                    ok ? "Película eliminada" : "Error al eliminar",
                                    android.widget.Toast.LENGTH_SHORT).show();
                        });
                    }).start();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}