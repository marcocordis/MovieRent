package com.example.movierent;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class MainActivity extends AppCompatActivity {

    private TextView tvTotal, tvDisponibles, tvAlquiladas, tvUserEmail;
    private TextView tvMisTotal, tvMisActivos, tvMisGastado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTotal       = findViewById(R.id.tvTotalPeliculas);
        tvDisponibles = findViewById(R.id.tvDisponibles);
        tvAlquiladas  = findViewById(R.id.tvAlquiladas);
        tvUserEmail   = findViewById(R.id.tvUserEmail);

        tvMisTotal   = findViewById(R.id.tvMisTotal);
        tvMisActivos = findViewById(R.id.tvMisActivos);
        tvMisGastado = findViewById(R.id.tvMisGastado);

        MaterialCardView cardBuscar     = findViewById(R.id.cardBuscar);
        MaterialCardView cardCatalogo   = findViewById(R.id.cardCatalogo);
        MaterialCardView cardAlquiladas = findViewById(R.id.cardAlquiladas);
        MaterialCardView cardHistorial  = findViewById(R.id.cardHistorial);
        MaterialButton   btnLogout      = findViewById(R.id.btnLogoutMain);

        if (AuthManager.isLoggedIn()) {
            String email = AuthManager.getEmail();
            if (email != null) tvUserEmail.setText(email);
        }

        cardBuscar.setOnClickListener(v ->
                startActivity(new Intent(this, BuscarPeliculaActivity.class)));

        cardCatalogo.setOnClickListener(v ->
                startActivity(new Intent(this, CatalogoActivity.class)));

        cardAlquiladas.setOnClickListener(v -> {
            Intent intent = new Intent(this, CatalogoActivity.class);
            intent.putExtra("filtro", "alquiladas");
            startActivity(intent);
        });

        cardHistorial.setOnClickListener(v ->
                startActivity(new Intent(this, HistorialActivity.class)));

        btnLogout.setOnClickListener(v -> logout());

        // Solicitar permiso de notificaciones (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
            }
        }
    }

    private void logout() {
        AuthManager.logout();
        Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarEstadisticas();
    }

    private void actualizarEstadisticas() {
        new Thread(() -> {
            int[] stats = ApiClient.obtenerEstadisticas();
            runOnUiThread(() -> {
                tvTotal.setText(String.valueOf(stats[0]));
                tvDisponibles.setText(String.valueOf(stats[1]));
                tvAlquiladas.setText(String.valueOf(stats[2]));
            });

            // Estadísticas del usuario logueado
            String misStatsJson = ApiClient.obtenerMisStats();
            if (misStatsJson != null) {
                try {
                    org.json.JSONObject obj = new org.json.JSONObject(misStatsJson);
                    int total = obj.optInt("total_alquileres", 0);
                    int activos = obj.optInt("activos", 0);
                    String gastado = obj.optString("total_gastado", "0.00");

                    String gastadoFinal = gastado;
                    runOnUiThread(() -> {
                        tvMisTotal.setText(String.valueOf(total));
                        tvMisActivos.setText(String.valueOf(activos));
                        tvMisGastado.setText("S/ " + gastadoFinal);
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}