package com.example.movierent;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import java.util.List;

public class PeliculaAdapter extends RecyclerView.Adapter<PeliculaAdapter.PeliculaViewHolder> {

    public interface OnPeliculaClickListener {
        void onPeliculaClick(Pelicula pelicula);
    }

    private final Context                context;
    private final List<Pelicula>         lista;
    private final OnPeliculaClickListener listener;

    public PeliculaAdapter(Context context, List<Pelicula> lista, OnPeliculaClickListener listener) {
        this.context  = context;
        this.lista    = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PeliculaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pelicula_grid, parent, false);
        return new PeliculaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PeliculaViewHolder holder, int position) {
        Pelicula p = lista.get(position);

        holder.tvTitulo.setText(p.getTitulo());
        holder.tvAnio.setText(p.getAnio());
        holder.tvPuntuacion.setText(String.format("★ %.1f", p.getPuntuacion()));
        holder.tvGenero.setText(p.getGenero());

        if (p.getPosterUrl() != null && !p.getPosterUrl().isEmpty()) {
            Glide.with(context)
                    .load(p.getPosterUrl())
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_movie_placeholder)
                            .error(R.drawable.ic_movie_placeholder)
                            .centerCrop())
                    .into(holder.ivPoster);
        } else {
            holder.ivPoster.setImageResource(R.drawable.ic_movie_placeholder);
        }

        holder.itemView.setOnClickListener(v -> listener.onPeliculaClick(p));
    }

    @Override
    public int getItemCount() { return lista.size(); }

    static class PeliculaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView  tvTitulo, tvAnio, tvPuntuacion, tvGenero;

        PeliculaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster    = itemView.findViewById(R.id.ivPosterGrid);
            tvTitulo    = itemView.findViewById(R.id.tvTituloGrid);
            tvAnio      = itemView.findViewById(R.id.tvAnioGrid);
            tvPuntuacion= itemView.findViewById(R.id.tvPuntuacionGrid);
            tvGenero    = itemView.findViewById(R.id.tvGeneroGrid);
        }
    }
}
