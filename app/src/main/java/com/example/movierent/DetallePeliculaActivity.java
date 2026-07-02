package com.example.movierent;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.chip.Chip;
import java.util.Locale;

public class DetallePeliculaActivity extends AppCompatActivity {

    private ImageView ivPoster;
    private TextView  tvTitulo, tvAnio, tvGenero, tvPuntuacion, tvDescripcion, tvYaEnCatalogo;
    private Chip      chipGenero;
    private TextInputEditText etPrecio;
    private MaterialButton btnAgregarCatalogo;

    private int    tmdbId;
    private String titulo, descripcion, genero, posterUrl, anio;
    private double puntuacion;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_pelicula);

        // Vistas
        ivPoster         = findViewById(R.id.ivPosterDetalle);
        tvTitulo         = findViewById(R.id.tvTituloDetalle);
        tvAnio           = findViewById(R.id.tvAnioDetalle);
        tvGenero         = findViewById(R.id.tvGeneroDetalle);
        tvPuntuacion     = findViewById(R.id.tvPuntuacionDetalle);
        tvDescripcion    = findViewById(R.id.tvDescripcionDetalle);
        tvYaEnCatalogo   = findViewById(R.id.tvYaEnCatalogo);
        chipGenero       = findViewById(R.id.chipGeneroDetalle);
        etPrecio         = findViewById(R.id.etPrecioDetalle);
        btnAgregarCatalogo = findViewById(R.id.btnAgregarCatalogo);

        // Datos del Intent
        tmdbId      = getIntent().getIntExtra("tmdb_id", 0);
        titulo      = getIntent().getStringExtra("titulo");
        descripcion = getIntent().getStringExtra("descripcion");
        genero      = getIntent().getStringExtra("genero");
        puntuacion  = getIntent().getDoubleExtra("puntuacion", 0.0);
        posterUrl   = getIntent().getStringExtra("poster_url");
        anio        = getIntent().getStringExtra("anio");

        // Llenar interfaz
        tvTitulo.setText(titulo);
        tvAnio.setText(anio);
        tvGenero.setText(genero);
        chipGenero.setText(genero);
        tvPuntuacion.setText(String.format("★ %.1f / 10", puntuacion));
        tvDescripcion.setText(descripcion != null && !descripcion.isEmpty() ? descripcion : "Sin descripción disponible.");

        if (posterUrl != null && !posterUrl.isEmpty()) {
            Glide.with(this)
                    .load(posterUrl)
                    .apply(new RequestOptions().placeholder(R.drawable.ic_movie_placeholder)
                            .error(R.drawable.ic_movie_placeholder))
                    .into(ivPoster);
        }

        // Precio sugerido según puntuación
        double precioSugerido = calcularPrecioSugerido(puntuacion);
        etPrecio.setText(String.format(Locale.US, "%.0f", precioSugerido));

        // Verificar si ya está en catálogo
        new Thread(() -> {
            boolean existe = ApiClient.existeTmdbId(tmdbId);
            runOnUiThread(() -> {
                if (existe) {
                    tvYaEnCatalogo.setVisibility(View.VISIBLE);
                    btnAgregarCatalogo.setEnabled(false);
                    btnAgregarCatalogo.setText("Ya está en el catálogo");
                }
            });
        }).start();

        btnAgregarCatalogo.setOnClickListener(v -> agregarAlCatalogo());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Detalle");
        }
    }

    private double calcularPrecioSugerido(double puntuacion) {
        if (puntuacion >= 9.0) return 12;
        if (puntuacion >= 8.0) return 10;
        if (puntuacion >= 7.5) return 8;
        if (puntuacion >= 7.0) return 7;
        if (puntuacion >= 6.0) return 5;
        if (puntuacion >= 5.0) return 4;
        return 3;
    }

    private void agregarAlCatalogo() {
        String precioTexto = etPrecio.getText() != null ? etPrecio.getText().toString().trim() : "";
        if (precioTexto.isEmpty()) {
            etPrecio.setError("Ingresa el precio de alquiler");
            return;
        }

        double precio;
        try {
            precio = Double.parseDouble(precioTexto);
            if (precio <= 0) {
                etPrecio.setError("El precio debe ser mayor a 0");
                return;
            }
        } catch (NumberFormatException e) {
            etPrecio.setError("Precio inválido");
            return;
        }

        new Thread(() -> {
            Pelicula creada = ApiClient.agregarAlCatalogo(
                    tmdbId, titulo, descripcion, genero, puntuacion, posterUrl, anio, precio);
            runOnUiThread(() -> {
                if (creada != null) {
                    Toast.makeText(this, "✓ Película agregada al catálogo", Toast.LENGTH_LONG).show();
                    tvYaEnCatalogo.setVisibility(View.VISIBLE);
                    btnAgregarCatalogo.setEnabled(false);
                    btnAgregarCatalogo.setText("Ya está en el catálogo");
                } else {
                    String err = ApiClient.lastError;
                    String msg = err != null ? "Error: " + err : "Error al agregar la película";
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}