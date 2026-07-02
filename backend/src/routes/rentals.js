const express = require('express');
const router = express.Router();
const Movie = require('../models/movie');
const Rental = require('../models/rental');
const { optionalAuth } = require('../middleware/auth');

router.get('/', async (req, res, next) => {
  try {
    const rentals = await Rental.findAll();
    res.json({ results: rentals });
  } catch (err) { next(err); }
});

router.post('/', optionalAuth, async (req, res, next) => {
  try {
    const { pelicula_id, cliente, fecha_alquiler, fecha_devolucion } = req.body;
    if (!pelicula_id || !cliente || !fecha_alquiler || !fecha_devolucion) {
      return res.status(400).json({ error: 'Faltan campos requeridos' });
    }

    const movie = await Movie.findById(pelicula_id);
    if (!movie) return res.status(404).json({ error: 'Película no encontrada' });
    if (movie.estado !== 'disponible') return res.status(409).json({ error: 'La película no está disponible' });

    const user_id = req.user ? req.user.uid : null;
    const rental = await Rental.create({ pelicula_id, user_id, cliente, fecha_alquiler, fecha_devolucion });
    await Movie.update(pelicula_id, {
      estado: 'alquilada',
      cliente,
      user_id,
      fecha_alquiler,
      fecha_devolucion,
    });

    res.status(201).json({ rental, movie: await Movie.findById(pelicula_id) });
  } catch (err) { next(err); }
});

router.post('/:id/return', async (req, res, next) => {
  try {
    const movie = await Movie.findById(parseInt(req.params.id));
    if (!movie) return res.status(404).json({ error: 'Película no encontrada' });
    if (movie.estado !== 'alquilada') return res.status(409).json({ error: 'La película no está alquilada' });

    await Movie.update(movie.id, {
      estado: 'disponible',
      cliente: null,
      user_id: null,
      fecha_alquiler: null,
      fecha_devolucion: null,
    });

    res.json({ message: 'Película devuelta correctamente', movie: await Movie.findById(movie.id) });
  } catch (err) { next(err); }
});

module.exports = router;
