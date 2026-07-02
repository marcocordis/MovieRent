package com.example.movierent;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class HistorialActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private MaterialButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        recyclerView = findViewById(R.id.rvHistorial);
        tvEmpty      = findViewById(R.id.tvHistorialEmpty);
        btnVolver    = findViewById(R.id.btnHistorialVolver);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnVolver.setOnClickListener(v -> finish());

        cargarHistorial();
    }

    private void cargarHistorial() {
        tvEmpty.setText("Cargando...");

        new Thread(() -> {
            String json = ApiClient.obtenerHistorial();
            if (json == null) {
                runOnUiThread(() -> tvEmpty.setText("Error al conectar con el servidor"));
                return;
            }
            try {
                JSONObject root = new JSONObject(json);
                JSONArray resultados = root.optJSONArray("results");
                if (resultados == null || resultados.length() == 0) {
                    runOnUiThread(() -> tvEmpty.setText("No hay alquileres registrados"));
                    return;
                }
                List<HistorialItem> items = new ArrayList<>();
                for (int i = 0; i < resultados.length(); i++) {
                    JSONObject obj = resultados.getJSONObject(i);
                    HistorialItem item = new HistorialItem();
                    item.pelicula = obj.optString("titulo", "—");
                    item.cliente = obj.optString("cliente", "—");
                    item.fechaAlquiler = obj.optString("fecha_alquiler", "—");
                    item.fechaDevolucion = obj.optString("fecha_devolucion", "—");
                    items.add(item);
                }
                runOnUiThread(() -> {
                    tvEmpty.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                    recyclerView.setAdapter(new HistorialAdapter(items));
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> tvEmpty.setText("Error al procesar datos"));
            }
        }).start();
    }

    static class HistorialItem {
        String pelicula, cliente, fechaAlquiler, fechaDevolucion;
    }

    static class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {
        private final List<HistorialItem> items;

        HistorialAdapter(List<HistorialItem> items) { this.items = items; }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = View.inflate(parent.getContext(), R.layout.item_historial, null);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            HistorialItem item = items.get(position);
            holder.tvPelicula.setText(item.pelicula);
            holder.tvCliente.setText("Cliente: " + item.cliente);
            holder.tvAlquiler.setText("Alquiló: " + item.fechaAlquiler);
            holder.tvDevolucion.setText("Devuelve: " + item.fechaDevolucion);
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvPelicula, tvCliente, tvAlquiler, tvDevolucion;
            ViewHolder(View v) {
                super(v);
                tvPelicula   = v.findViewById(R.id.tvHistorialPelicula);
                tvCliente    = v.findViewById(R.id.tvHistorialCliente);
                tvAlquiler   = v.findViewById(R.id.tvHistorialFechaAlquiler);
                tvDevolucion = v.findViewById(R.id.tvHistorialFechaDevolucion);
            }
        }
    }
}
