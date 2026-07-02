package com.example.movierent;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "cinealquiler.db";
    private static final int DB_VERSION = 1;
    public static final String TABLE_PELICULAS = "peliculas";

    // Columnas
    public static final String COL_ID            = "id";
    public static final String COL_TMDB_ID       = "tmdb_id";
    public static final String COL_TITULO        = "titulo";
    public static final String COL_DESCRIPCION   = "descripcion";
    public static final String COL_GENERO        = "genero";
    public static final String COL_PUNTUACION    = "puntuacion";
    public static final String COL_POSTER        = "poster_url";
    public static final String COL_ANIO          = "anio";
    public static final String COL_PRECIO        = "precio_alquiler";
    public static final String COL_ESTADO        = "estado";           // "disponible" | "alquilada"
    public static final String COL_CLIENTE       = "cliente";
    public static final String COL_FECHA_ALQ     = "fecha_alquiler";
    public static final String COL_FECHA_DEV     = "fecha_devolucion";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_PELICULAS + " (" +
                    COL_ID          + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TMDB_ID     + " INTEGER, " +
                    COL_TITULO      + " TEXT NOT NULL, " +
                    COL_DESCRIPCION + " TEXT, " +
                    COL_GENERO      + " TEXT, " +
                    COL_PUNTUACION  + " REAL, " +
                    COL_POSTER      + " TEXT, " +
                    COL_ANIO        + " TEXT, " +
                    COL_PRECIO      + " REAL DEFAULT 5.0, " +
                    COL_ESTADO      + " TEXT DEFAULT 'disponible', " +
                    COL_CLIENTE     + " TEXT, " +
                    COL_FECHA_ALQ   + " TEXT, " +
                    COL_FECHA_DEV   + " TEXT" +
                    ")";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PELICULAS);
        onCreate(db);
    }

    // ─── CREATE ───────────────────────────────────────────────
    public long insertarPelicula(int tmdbId, String titulo, String descripcion,
                                 String genero, double puntuacion, String posterUrl,
                                 String anio, double precio) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TMDB_ID,     tmdbId);
        values.put(COL_TITULO,      titulo);
        values.put(COL_DESCRIPCION, descripcion);
        values.put(COL_GENERO,      genero);
        values.put(COL_PUNTUACION,  puntuacion);
        values.put(COL_POSTER,      posterUrl);
        values.put(COL_ANIO,        anio);
        values.put(COL_PRECIO,      precio);
        values.put(COL_ESTADO,      "disponible");
        return db.insert(TABLE_PELICULAS, null, values);
    }

    // ─── READ ─────────────────────────────────────────────────
    public Cursor obtenerTodas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_PELICULAS + " ORDER BY " + COL_TITULO + " ASC", null);
    }

    public Cursor obtenerDisponibles() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PELICULAS + " WHERE " + COL_ESTADO + " = 'disponible' ORDER BY " + COL_TITULO + " ASC",
                null);
    }

    public Cursor obtenerAlquiladas() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PELICULAS + " WHERE " + COL_ESTADO + " = 'alquilada' ORDER BY " + COL_FECHA_DEV + " ASC",
                null);
    }

    public Cursor obtenerPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE_PELICULAS + " WHERE " + COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    public boolean existeTmdbId(int tmdbId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + COL_ID + " FROM " + TABLE_PELICULAS + " WHERE " + COL_TMDB_ID + " = ?",
                new String[]{String.valueOf(tmdbId)});
        boolean existe = c.getCount() > 0;
        c.close();
        return existe;
    }

    // Estadísticas para dashboard
    public int contarTodas() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PELICULAS, null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public int contarDisponibles() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PELICULAS + " WHERE " + COL_ESTADO + " = 'disponible'", null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    public int contarAlquiladas() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PELICULAS + " WHERE " + COL_ESTADO + " = 'alquilada'", null);
        int total = 0;
        if (c.moveToFirst()) total = c.getInt(0);
        c.close();
        return total;
    }

    // ─── UPDATE ───────────────────────────────────────────────
    public int actualizarPelicula(int id, String titulo, String genero, double precio) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITULO,  titulo);
        values.put(COL_GENERO,  genero);
        values.put(COL_PRECIO,  precio);
        return db.update(TABLE_PELICULAS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int registrarAlquiler(int id, String cliente, String fechaAlquiler, String fechaDevolucion) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ESTADO,     "alquilada");
        values.put(COL_CLIENTE,    cliente);
        values.put(COL_FECHA_ALQ,  fechaAlquiler);
        values.put(COL_FECHA_DEV,  fechaDevolucion);
        return db.update(TABLE_PELICULAS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public int devolverPelicula(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_ESTADO,    "disponible");
        values.put(COL_CLIENTE,   (String) null);
        values.put(COL_FECHA_ALQ, (String) null);
        values.put(COL_FECHA_DEV, (String) null);
        return db.update(TABLE_PELICULAS, values, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ─── DELETE ───────────────────────────────────────────────
    public int eliminarPelicula(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PELICULAS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }
}