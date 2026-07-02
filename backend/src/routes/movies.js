const express = require('express');
const router = express.Router();
const Movie = require('../models/movie');

router.get('/', async (req, res, next) => {
  try {
    const { estado } = req.query;
    const movies = await Movie.findAll({ estado });
    res.json({ results: movies });
  } catch (err) { next(err); }
});

router.get('/stats', async (req, res, next) => {
  try {
    const total = await Movie.count();
    const disponibles = await Movie.count('disponible');
    const alquiladas = await Movie.count('alquilada');
    res.json({ total, disponibles, alquiladas });
  } catch (err) { next(err); }
});

router.get('/:id', async (req, res, next) => {
  try {
    const movie = await Movie.findById(req.params.id);
    if (!movie) return res.status(404).json({ error: 'Película no encontrada' });
    res.json(movie);
  } catch (err) { next(err); }
});

router.post('/', async (req, res, next) => {
  try {
    const { tmdb_id, titulo, descripcion, genero, puntuacion, poster_url, anio, precio_alquiler } = req.body;
    if (!tmdb_id || !titulo) {
      return res.status(400).json({ error: 'tmdb_id y titulo son requeridos' });
    }
    const existente = await Movie.findByTmdbId(tmdb_id);
    if (existente) return res.status(409).json({ error: 'La película ya está en el catálogo', movie: existente });

    const movie = await Movie.create({ tmdb_id, titulo, descripcion, genero, puntuacion, poster_url, anio, precio_alquiler });
    res.status(201).json(movie);
  } catch (err) { next(err); }
});

router.put('/:id', async (req, res, next) => {
  try {
    const allowed = ['titulo', 'genero', 'precio_alquiler'];
    const fields = {};
    for (const key of allowed) {
      if (req.body[key] !== undefined) fields[key] = req.body[key];
    }
    const movie = await Movie.update(parseInt(req.params.id), fields);
    if (!movie) return res.status(404).json({ error: 'Película no encontrada' });
    res.json(movie);
  } catch (err) { next(err); }
});

router.delete('/:id', async (req, res, next) => {
  try {
    const deleted = await Movie.delete(parseInt(req.params.id));
    if (!deleted) return res.status(404).json({ error: 'Película no encontrada' });
    res.json({ message: 'Película eliminada' });
  } catch (err) { next(err); }
});

module.exports = router;
