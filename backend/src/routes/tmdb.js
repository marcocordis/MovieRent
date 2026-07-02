const express = require('express');
const router = express.Router();

const TMDB_BASE = 'https://api.themoviedb.org/3';
const IMAGE_BASE = 'https://image.tmdb.org/t/p/w500';
const LANGUAGE = 'es-MX';

function getApiKey() {
  const key = process.env.TMDB_API_KEY;
  if (!key || key === 'TU_API_KEY_AQUI') {
    throw new Error('TMDB_API_KEY no configurada. Regístrate en https://www.themoviedb.org/settings/api');
  }
  return key;
}

async function tmdbFetch(endpoint) {
  const url = `${TMDB_BASE}${endpoint}&language=${LANGUAGE}`;
  const res = await fetch(url);
  if (!res.ok) throw new Error(`TMDB error: ${res.status}`);
  return res.json();
}

function mapMovie(obj) {
  const genreMap = {
    28: 'Acción', 12: 'Aventura', 16: 'Animación', 35: 'Comedia',
    80: 'Crimen', 99: 'Documental', 18: 'Drama', 10751: 'Familia',
    14: 'Fantasía', 36: 'Historia', 27: 'Terror', 10402: 'Música',
    9648: 'Misterio', 10749: 'Romance', 878: 'Ciencia Ficción',
    10770: 'Película de TV', 53: 'Suspenso', 10752: 'Guerra', 37: 'Western',
  };
  const genreIds = obj.genre_ids || [];
  const genero = genreIds.length > 0 ? (genreMap[genreIds[0]] || 'General') : 'General';
  const anio = obj.release_date ? obj.release_date.substring(0, 4) : '—';
  const poster = obj.poster_path ? IMAGE_BASE + obj.poster_path : '';

  return {
    tmdb_id: obj.id,
    titulo: obj.title || 'Sin título',
    descripcion: obj.overview || 'Sin descripción',
    genero,
    puntuacion: obj.vote_average || 0,
    poster_url: poster,
    anio,
    precio_alquiler: 5.0,
  };
}

router.get('/search', async (req, res, next) => {
  try {
    const apiKey = getApiKey();
    const query = req.query.q;
    if (!query) return res.status(400).json({ error: 'Parámetro "q" requerido' });

    const data = await tmdbFetch(`/search/movie?api_key=${apiKey}&query=${encodeURIComponent(query)}&page=1`);
    const results = (data.results || []).slice(0, 20).map(mapMovie);
    res.json({ results });
  } catch (err) { next(err); }
});

router.get('/popular', async (req, res, next) => {
  try {
    const apiKey = getApiKey();
    const data = await tmdbFetch(`/movie/popular?api_key=${apiKey}&page=1`);
    const results = (data.results || []).slice(0, 20).map(mapMovie);
    res.json({ results });
  } catch (err) { next(err); }
});

module.exports = router;
