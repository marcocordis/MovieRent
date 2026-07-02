package com.example.movierent;

import android.util.Log;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String TMDB_KEY = "91176676ceea9285ef54eabe1499893c";
    private static final String TMDB_BASE = "https://api.themoviedb.org/3";
    public static String lastError = null;

    private static final java.util.Map<Integer, String> GENEROS = new java.util.HashMap<>();
    static {
        GENEROS.put(28, "Acción"); GENEROS.put(12, "Aventura"); GENEROS.put(16, "Animación");
        GENEROS.put(35, "Comedia"); GENEROS.put(80, "Crimen"); GENEROS.put(99, "Documental");
        GENEROS.put(18, "Drama"); GENEROS.put(10751, "Familia"); GENEROS.put(14, "Fantasía");
        GENEROS.put(36, "Historia"); GENEROS.put(27, "Terror"); GENEROS.put(10402, "Música");
        GENEROS.put(9648, "Misterio"); GENEROS.put(10749, "Romance"); GENEROS.put(878, "Ciencia Ficción");
        GENEROS.put(10770, "TV Movie"); GENEROS.put(53, "Suspense"); GENEROS.put(10752, "Bélica");
        GENEROS.put(37, "Western");
    }

    private static FirebaseFirestore getDB() {
        return FirebaseFirestore.getInstance();
    }

    private static String getUserId() {
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return null;
        return FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    // ─── TMDB (directo sin backend) ──────────────────────────

    public static List<Pelicula> buscarPeliculas(String query) {
        return tmdbFetch("/search/movie?query=" + urlEncode(query) + "&language=es-ES");
    }

    public static List<Pelicula> obtenerPopulares() {
        return tmdbFetch("/movie/popular?language=es-ES&page=1");
    }

    private static List<Pelicula> tmdbFetch(String endpoint) {
        List<Pelicula> resultados = new ArrayList<>();
        try {
            String json = hacerGetHTTP(TMDB_BASE + endpoint + "&api_key=" + TMDB_KEY);
            if (json == null) return resultados;
            JSONObject root = new JSONObject(json);
            JSONArray results = root.optJSONArray("results");
            if (results == null) return resultados;
            for (int i = 0; i < results.length(); i++) {
                resultados.add(tmdbJsonAPelicula(results.getJSONObject(i)));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return resultados;
    }

    private static String urlEncode(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    private static Pelicula tmdbJsonAPelicula(JSONObject obj) {
        Pelicula p = new Pelicula();
        p.setTmdbId(obj.optInt("id", 0));
        p.setId(obj.optInt("id", 0));
        p.setTitulo(obj.optString("title", "Sin título"));
        p.setDescripcion(obj.optString("overview", "Sin descripción"));
        // mapear genre_ids a nombres
        StringBuilder sb = new StringBuilder();
        JSONArray gids = obj.optJSONArray("genre_ids");
        if (gids != null) {
            for (int i = 0; i < gids.length(); i++) {
                String g = GENEROS.get(gids.optInt(i, 0));
                if (g != null) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(g);
                }
            }
        }
        p.setGenero(sb.length() > 0 ? sb.toString() : "General");
        p.setPuntuacion(obj.optDouble("vote_average", 0.0));
        String poster = obj.optString("poster_path", "");
        p.setPosterUrl(!poster.isEmpty() ? "https://image.tmdb.org/t/p/w500" + poster : "");
        String fecha = obj.optString("release_date", "");
        p.setAnio(fecha.length() >= 4 ? fecha.substring(0, 4) : "");
        p.setPrecioAlquiler(calcularPrecioTMDB(obj.optDouble("vote_average", 0.0)));
        p.setEstado("disponible");
        return p;
    }

    private static double calcularPrecioTMDB(double puntuacion) {
        if (puntuacion >= 9.0) return 12;
        if (puntuacion >= 8.0) return 10;
        if (puntuacion >= 7.5) return 8;
        if (puntuacion >= 7.0) return 7;
        if (puntuacion >= 6.0) return 5;
        if (puntuacion >= 5.0) return 4;
        return 3;
    }

    // ─── PELÍCULAS (Firestore) ───────────────────────────────

    public static List<Pelicula> obtenerCatalogo(String estado) {
        List<Pelicula> resultados = new ArrayList<>();
        try {
            Query q = getDB().collection("peliculas");
            if (estado != null) q = q.whereEqualTo("estado", estado);
            QuerySnapshot snap = Tasks.await(q.get(), 15, TimeUnit.SECONDS);
            for (DocumentSnapshot doc : snap.getDocuments()) {
                resultados.add(docToPelicula(doc));
            }
            Collections.sort(resultados, (a, b) -> {
                String ta = a.getTitulo() != null ? a.getTitulo() : "";
                String tb = b.getTitulo() != null ? b.getTitulo() : "";
                return ta.compareToIgnoreCase(tb);
            });
        } catch (Exception e) { e.printStackTrace(); }
        return resultados;
    }

    public static Pelicula agregarAlCatalogo(int tmdbId, String titulo, String descripcion,
                                              String genero, double puntuacion, String posterUrl,
                                              String anio, double precio) {
        lastError = null;
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("tmdb_id", tmdbId);
            data.put("titulo", titulo);
            data.put("descripcion", descripcion != null ? descripcion : "");
            data.put("genero", genero != null ? genero : "General");
            data.put("puntuacion", puntuacion);
            data.put("poster_url", posterUrl != null ? posterUrl : "");
            data.put("anio", anio != null ? anio : "");
            data.put("precio_alquiler", precio);
            data.put("estado", "disponible");
            data.put("cliente", null);
            data.put("fecha_alquiler", null);
            data.put("fecha_devolucion", null);
            data.put("user_id", null);
            data.put("created_at", FieldValue.serverTimestamp());

            DocumentReference ref = Tasks.await(
                    getDB().collection("peliculas").add(data), 15, TimeUnit.SECONDS);

            Pelicula p = new Pelicula();
            p.setId(999);
            p.setTmdbId(tmdbId);
            p.setTitulo(titulo);
            p.setDescripcion(descripcion);
            p.setGenero(genero);
            p.setPuntuacion(puntuacion);
            p.setPosterUrl(posterUrl);
            p.setAnio(anio);
            p.setPrecioAlquiler(precio);
            p.setEstado("disponible");
            return p;
        } catch (Exception e) { e.printStackTrace(); lastError = e.getMessage(); return null; }
    }

    public static boolean existeTmdbId(int tmdbId) {
        try {
            QuerySnapshot snap = Tasks.await(
                    getDB().collection("peliculas")
                            .whereEqualTo("tmdb_id", tmdbId)
                            .limit(1)
                            .get(),
                    10, TimeUnit.SECONDS);
            return !snap.isEmpty();
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public static boolean eliminarPelicula(int id) {
        try {
            QuerySnapshot snap = Tasks.await(
                    getDB().collection("peliculas")
                            .whereEqualTo("tmdb_id", id)
                            .limit(1)
                            .get(),
                    10, TimeUnit.SECONDS);
            if (!snap.isEmpty()) {
                Tasks.await(snap.getDocuments().get(0).getReference().delete(), 10, TimeUnit.SECONDS);
                return true;
            }
            return false;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ─── ESTADÍSTICAS (Firestore) ────────────────────────────

    public static int[] obtenerEstadisticas() {
        try {
            QuerySnapshot todas = Tasks.await(
                    getDB().collection("peliculas").get(), 15, TimeUnit.SECONDS);
            int total = todas.size();
            int disponibles = 0, alquiladas = 0;
            for (DocumentSnapshot doc : todas.getDocuments()) {
                String estado = doc.getString("estado");
                if ("disponible".equals(estado)) disponibles++;
                else if ("alquilada".equals(estado)) alquiladas++;
            }
            return new int[]{total, disponibles, alquiladas};
        } catch (Exception e) { e.printStackTrace(); return new int[]{0, 0, 0}; }
    }

    // ─── ALQUILERES (Firestore) ──────────────────────────────

    public static boolean registrarAlquiler(int peliculaId, String cliente,
                                            String fechaAlquiler, String fechaDevolucion) {
        try {
            QuerySnapshot snap = Tasks.await(
                    getDB().collection("peliculas")
                            .whereEqualTo("tmdb_id", peliculaId)
                            .limit(1)
                            .get(),
                    10, TimeUnit.SECONDS);
            if (snap.isEmpty()) return false;

            DocumentReference pelRef = snap.getDocuments().get(0).getReference();
            String uid = getUserId();

            Map<String, Object> alquiler = new HashMap<>();
            alquiler.put("pelicula_id", pelRef.getId());
            alquiler.put("user_id", uid);
            alquiler.put("cliente", cliente);
            alquiler.put("fecha_alquiler", fechaAlquiler);
            alquiler.put("fecha_devolucion", fechaDevolucion);
            alquiler.put("created_at", FieldValue.serverTimestamp());

            Tasks.await(getDB().collection("alquileres").add(alquiler), 15, TimeUnit.SECONDS);

            Map<String, Object> update = new HashMap<>();
            update.put("estado", "alquilada");
            update.put("cliente", cliente);
            update.put("fecha_alquiler", fechaAlquiler);
            update.put("fecha_devolucion", fechaDevolucion);
            update.put("user_id", uid);
            Tasks.await(pelRef.update(update), 10, TimeUnit.SECONDS);

            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public static boolean devolverPelicula(int peliculaId) {
        try {
            QuerySnapshot snap = Tasks.await(
                    getDB().collection("peliculas")
                            .whereEqualTo("tmdb_id", peliculaId)
                            .limit(1)
                            .get(),
                    10, TimeUnit.SECONDS);
            if (snap.isEmpty()) return false;

            DocumentReference pelRef = snap.getDocuments().get(0).getReference();

            Map<String, Object> update = new HashMap<>();
            update.put("estado", "disponible");
            update.put("cliente", null);
            update.put("fecha_alquiler", null);
            update.put("fecha_devolucion", null);
            update.put("user_id", null);
            Tasks.await(pelRef.update(update), 10, TimeUnit.SECONDS);

            return true;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // ─── HISTORIAL / STATS USUARIO (Firestore) ──────────────

    public static String obtenerHistorial() {
        try {
            QuerySnapshot snap = Tasks.await(
                    getDB().collection("alquileres")
                            .orderBy("created_at", Query.Direction.DESCENDING)
                            .get(),
                    15, TimeUnit.SECONDS);

            JSONArray arr = new JSONArray();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                JSONObject obj = new JSONObject();
                String pelRefId = doc.getString("pelicula_id");
                String titulo = "—";
                if (pelRefId != null) {
                    DocumentSnapshot pelDoc = Tasks.await(
                            getDB().collection("peliculas").document(pelRefId).get(),
                            5, TimeUnit.SECONDS);
                    if (pelDoc.exists()) titulo = pelDoc.getString("titulo");
                }
                obj.put("titulo", titulo != null ? titulo : "—");
                obj.put("cliente", doc.getString("cliente"));
                obj.put("fecha_alquiler", doc.getString("fecha_alquiler"));
                obj.put("fecha_devolucion", doc.getString("fecha_devolucion"));
                arr.put(obj);
            }

            JSONObject result = new JSONObject();
            result.put("results", arr);
            return result.toString();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    public static String obtenerMisAlquileres() {
        try {
            String uid = getUserId();
            if (uid == null) return null;

            QuerySnapshot snap = Tasks.await(
                    getDB().collection("alquileres")
                            .whereEqualTo("user_id", uid)
                            .orderBy("created_at", Query.Direction.DESCENDING)
                            .get(),
                    15, TimeUnit.SECONDS);

            JSONArray arr = new JSONArray();
            for (DocumentSnapshot doc : snap.getDocuments()) {
                JSONObject obj = new JSONObject();
                String pelRefId = doc.getString("pelicula_id");
                String titulo = "—";
                if (pelRefId != null) {
                    DocumentSnapshot pelDoc = Tasks.await(
                            getDB().collection("peliculas").document(pelRefId).get(),
                            5, TimeUnit.SECONDS);
                    if (pelDoc.exists()) titulo = pelDoc.getString("titulo");
                }
                obj.put("titulo", titulo != null ? titulo : "—");
                obj.put("cliente", doc.getString("cliente"));
                obj.put("fecha_alquiler", doc.getString("fecha_alquiler"));
                obj.put("fecha_devolucion", doc.getString("fecha_devolucion"));
                obj.put("estado_pelicula", "devuelta");
                arr.put(obj);
            }

            JSONObject result = new JSONObject();
            result.put("results", arr);
            return result.toString();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    public static String obtenerMisStats() {
        try {
            String uid = getUserId();
            if (uid == null) return "{\"total_alquileres\":0,\"activos\":0,\"total_gastado\":\"0.00\"}";

            QuerySnapshot snap = Tasks.await(
                    getDB().collection("alquileres")
                            .whereEqualTo("user_id", uid)
                            .get(),
                    15, TimeUnit.SECONDS);

            int total = snap.size();
            double gastado = 0;
            int activos = 0;

            for (DocumentSnapshot doc : snap.getDocuments()) {
                String pelRefId = doc.getString("pelicula_id");
                if (pelRefId != null) {
                    DocumentSnapshot pelDoc = Tasks.await(
                            getDB().collection("peliculas").document(pelRefId).get(),
                            5, TimeUnit.SECONDS);
                    if (pelDoc.exists()) {
                        double precio = pelDoc.getDouble("precio_alquiler") != null
                                ? pelDoc.getDouble("precio_alquiler") : 0;
                        gastado += precio;
                    }
                }
            }

            JSONObject result = new JSONObject();
            result.put("total_alquileres", total);
            result.put("activos", activos);
            result.put("total_gastado", String.format(Locale.US, "%.2f", gastado));
            return result.toString();
        } catch (Exception e) { e.printStackTrace(); return "{\"total_alquileres\":0,\"activos\":0,\"total_gastado\":\"0.00\"}"; }
    }

    // ─── UTILIDADES HTTP ──────────────────────────────────────

    private static String hacerGetHTTP(String urlStr) {
        try {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);
            conn.setRequestProperty("Accept", "application/json");
            if (conn.getResponseCode() != 200) return null;
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
            reader.close();
            return sb.toString();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    // ─── MAPEADORES ──────────────────────────────────────────

    private static Pelicula docToPelicula(DocumentSnapshot doc) {
        Pelicula p = new Pelicula();
        int tmdbId = doc.getLong("tmdb_id") != null ? doc.getLong("tmdb_id").intValue() : 0;
        p.setTmdbId(tmdbId);
        p.setId(tmdbId); // usamos tmdb_id como id para compatibilidad
        p.setTitulo(doc.getString("titulo"));
        p.setDescripcion(doc.getString("descripcion"));
        p.setGenero(doc.getString("genero"));
        p.setPuntuacion(doc.getDouble("puntuacion") != null ? doc.getDouble("puntuacion") : 0.0);
        p.setPosterUrl(doc.getString("poster_url"));
        p.setAnio(doc.getString("anio"));
        p.setPrecioAlquiler(doc.getDouble("precio_alquiler") != null ? doc.getDouble("precio_alquiler") : 5.0);
        p.setEstado(doc.getString("estado"));
        p.setCliente(doc.getString("cliente"));
        p.setFechaAlquiler(doc.getString("fecha_alquiler"));
        p.setFechaDevolucion(doc.getString("fecha_devolucion"));
        return p;
    }

}
