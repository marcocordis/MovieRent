package com.example.movierent;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import java.util.List;

public class CatalogoAdapter extends RecyclerView.Adapter<CatalogoAdapter.CatalogoViewHolder> {

    public interface OnItemActionListener {
        void onAlquilar(Pelicula pelicula);
        void onDevolver(Pelicula pelicula);
        void onEliminar(Pelicula pelicula);
    }

    private final Context              context;
    private final List<Pelicula>       lista;
    private final OnItemActionListener listener;

    public CatalogoAdapter(Context context, List<Pelicula> lista, OnItemActionListener listener) {
        this.context  = context;
        this.lista    = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CatalogoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_catalogo, parent, false);
        return new CatalogoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CatalogoViewHolder holder, int position) {
        Pelicula p = lista.get(position);

        holder.tvTitulo.setText(p.getTitulo());
        holder.tvAnio.setText(p.getAnio());
        holder.tvGenero.setText(p.getGenero());
        holder.tvPuntuacion.setText(String.format("★ %.1f", p.getPuntuacion()));
        holder.tvPrecio.setText(String.format("S/ %.2f", p.getPrecioAlquiler()));

        // Estado visual
        boolean disponible = p.isDisponible();
        holder.chipEstado.setText(disponible ? "Disponible" : "Alquilada");
        holder.chipEstado.setChipBackgroundColorResource(
                disponible ? R.color.estado_disponible_bg : R.color.estado_alquilada_bg);
        holder.chipEstado.setTextColor(ContextCompat.getColor(context,
                disponible ? R.color.estado_disponible_text : R.color.estado_alquilada_text));

        // Datos de alquiler
        if (!disponible) {
            holder.layoutAlquilerInfo.setVisibility(View.VISIBLE);
            holder.tvCliente.setText("👤 " + (p.getCliente() != null ? p.getCliente() : "—"));
            holder.tvFechaAlq.setText("📅 Alquiler: " + (p.getFechaAlquiler() != null ? p.getFechaAlquiler() : "—"));
            holder.tvFechaDev.setText("🔄 Devolución: " + (p.getFechaDevolucion() != null ? p.getFechaDevolucion() : "—"));
        } else {
            holder.layoutAlquilerInfo.setVisibility(View.GONE);
        }

        // Poster
        if (p.getPosterUrl() != null && !p.getPosterUrl().isEmpty()) {
            Glide.with(context)
                    .load(p.getPosterUrl())
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_movie_placeholder)
                            .centerCrop())
                    .into(holder.ivPoster);
        } else {
            holder.ivPoster.setImageResource(R.drawable.ic_movie_placeholder);
        }

        // Botones de acción
        if (disponible) {
            holder.btnAccion.setText("Alquilar");
            holder.btnAccion.setOnClickListener(v -> listener.onAlquilar(p));
        } else {
            holder.btnAccion.setText("Devolver");
            holder.btnAccion.setOnClickListener(v -> listener.onDevolver(p));
        }

        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(p));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class CatalogoViewHolder extends RecyclerView.ViewHolder {
        ImageView  ivPoster;
        TextView   tvTitulo, tvAnio, tvGenero, tvPuntuacion, tvPrecio;
        TextView   tvCliente, tvFechaAlq, tvFechaDev;
        Chip       chipEstado;
        View       layoutAlquilerInfo;
        MaterialButton btnAccion, btnEliminar;

        CatalogoViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster          = itemView.findViewById(R.id.ivPosterCatalogo);
            tvTitulo          = itemView.findViewById(R.id.tvTituloCatalogo);
            tvAnio            = itemView.findViewById(R.id.tvAnioCatalogo);
            tvGenero          = itemView.findViewById(R.id.tvGeneroCatalogo);
            tvPuntuacion      = itemView.findViewById(R.id.tvPuntuacionCatalogo);
            tvPrecio          = itemView.findViewById(R.id.tvPrecioCatalogo);
            chipEstado        = itemView.findViewById(R.id.chipEstadoCatalogo);
            layoutAlquilerInfo = itemView.findViewById(R.id.layoutAlquilerInfo);
            tvCliente         = itemView.findViewById(R.id.tvClienteCatalogo);
            tvFechaAlq        = itemView.findViewById(R.id.tvFechaAlqCatalogo);
            tvFechaDev        = itemView.findViewById(R.id.tvFechaDevCatalogo);
            btnAccion         = itemView.findViewById(R.id.btnAccionCatalogo);
            btnEliminar       = itemView.findViewById(R.id.btnEliminarCatalogo);
        }
    }
}
