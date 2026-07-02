package com.example.movierent;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AlquilarActivity extends AppCompatActivity {

    private int       peliculaId;
    private String    titulo;
    private double    precio;

    private TextView           tvTituloAlquiler, tvPrecioAlquiler;
    private TextInputEditText  etCliente, etFechaAlquiler, etFechaDevolucion;
    private MaterialButton     btnConfirmarAlquiler;

    private Calendar calAlquiler    = Calendar.getInstance();
    private Calendar calDevolucion  = Calendar.getInstance();
    private SimpleDateFormat sdf    = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alquilar);

        peliculaId = getIntent().getIntExtra("pelicula_id", -1);
        titulo     = getIntent().getStringExtra("titulo");
        precio     = getIntent().getDoubleExtra("precio", 0.0);

        tvTituloAlquiler  = findViewById(R.id.tvTituloAlquiler);
        tvPrecioAlquiler  = findViewById(R.id.tvPrecioAlquiler);
        etCliente         = findViewById(R.id.etCliente);
        etFechaAlquiler   = findViewById(R.id.etFechaAlquiler);
        etFechaDevolucion = findViewById(R.id.etFechaDevolucion);
        btnConfirmarAlquiler = findViewById(R.id.btnConfirmarAlquiler);

        tvTituloAlquiler.setText(titulo);
        tvPrecioAlquiler.setText(String.format("S/ %.2f / día", precio));

        // Fecha de alquiler: hoy por defecto
        etFechaAlquiler.setText(sdf.format(calAlquiler.getTime()));

        // Fecha de devolución: 3 días después por defecto
        calDevolucion.add(Calendar.DAY_OF_MONTH, 3);
        etFechaDevolucion.setText(sdf.format(calDevolucion.getTime()));

        // Selectores de fecha
        etFechaAlquiler.setOnClickListener(v -> mostrarDatePicker(true));
        etFechaDevolucion.setOnClickListener(v -> mostrarDatePicker(false));

        btnConfirmarAlquiler.setOnClickListener(v -> confirmarAlquiler());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Registrar Alquiler");
        }
    }

    private void mostrarDatePicker(boolean esAlquiler) {
        Calendar cal = esAlquiler ? calAlquiler : calDevolucion;
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    cal.set(year, month, dayOfMonth);
                    String fecha = sdf.format(cal.getTime());
                    if (esAlquiler) etFechaAlquiler.setText(fecha);
                    else            etFechaDevolucion.setText(fecha);
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void confirmarAlquiler() {
        String cliente     = etCliente.getText()         != null ? etCliente.getText().toString().trim()         : "";
        String fechaAlq    = etFechaAlquiler.getText()   != null ? etFechaAlquiler.getText().toString().trim()   : "";
        String fechaDev    = etFechaDevolucion.getText() != null ? etFechaDevolucion.getText().toString().trim() : "";

        if (cliente.isEmpty()) {
            etCliente.setError("Ingresa el nombre del cliente");
            return;
        }
        if (fechaAlq.isEmpty() || fechaDev.isEmpty()) {
            Toast.makeText(this, "Selecciona las fechas", Toast.LENGTH_SHORT).show();
            return;
        }
        if (peliculaId == -1) {
            Toast.makeText(this, "Error: película no encontrada", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> {
            boolean ok = ApiClient.registrarAlquiler(peliculaId, cliente, fechaAlq, fechaDev);
            runOnUiThread(() -> {
                if (ok) {
                    Toast.makeText(this,
                            "✓ Alquiler registrado para " + cliente,
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error al registrar el alquiler", Toast.LENGTH_SHORT).show();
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
