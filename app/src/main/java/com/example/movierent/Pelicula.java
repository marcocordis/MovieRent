package com.example.movierent;

public class Pelicula {

    private int id;
    private int tmdbId;
    private String titulo;
    private String descripcion;
    private String genero;
    private double puntuacion;
    private String posterUrl;
    private String anio;
    private double precioAlquiler;
    private String estado;
    private String cliente;
    private String fechaAlquiler;
    private String fechaDevolucion;

    // Constructor vacío
    public Pelicula() {}

    // Constructor completo
    public Pelicula(int id, int tmdbId, String titulo, String descripcion, String genero,
                    double puntuacion, String posterUrl, String anio, double precioAlquiler,
                    String estado, String cliente, String fechaAlquiler, String fechaDevolucion) {
        this.id             = id;
        this.tmdbId         = tmdbId;
        this.titulo         = titulo;
        this.descripcion    = descripcion;
        this.genero         = genero;
        this.puntuacion     = puntuacion;
        this.posterUrl      = posterUrl;
        this.anio           = anio;
        this.precioAlquiler = precioAlquiler;
        this.estado         = estado;
        this.cliente        = cliente;
        this.fechaAlquiler  = fechaAlquiler;
        this.fechaDevolucion = fechaDevolucion;
    }

    // Getters y Setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }

    public int getTmdbId()                      { return tmdbId; }
    public void setTmdbId(int tmdbId)           { this.tmdbId = tmdbId; }

    public String getTitulo()                   { return titulo; }
    public void setTitulo(String titulo)         { this.titulo = titulo; }

    public String getDescripcion()              { return descripcion; }
    public void setDescripcion(String d)         { this.descripcion = d; }

    public String getGenero()                   { return genero; }
    public void setGenero(String genero)         { this.genero = genero; }

    public double getPuntuacion()               { return puntuacion; }
    public void setPuntuacion(double p)          { this.puntuacion = p; }

    public String getPosterUrl()                { return posterUrl; }
    public void setPosterUrl(String url)         { this.posterUrl = url; }

    public String getAnio()                     { return anio; }
    public void setAnio(String anio)             { this.anio = anio; }

    public double getPrecioAlquiler()           { return precioAlquiler; }
    public void setPrecioAlquiler(double precio) { this.precioAlquiler = precio; }

    public String getEstado()                   { return estado; }
    public void setEstado(String estado)         { this.estado = estado; }

    public String getCliente()                  { return cliente; }
    public void setCliente(String cliente)       { this.cliente = cliente; }

    public String getFechaAlquiler()            { return fechaAlquiler; }
    public void setFechaAlquiler(String f)       { this.fechaAlquiler = f; }

    public String getFechaDevolucion()          { return fechaDevolucion; }
    public void setFechaDevolucion(String f)     { this.fechaDevolucion = f; }

    public boolean isDisponible() {
        return "disponible".equals(estado);
    }
}