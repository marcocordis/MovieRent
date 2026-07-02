const express = require('express');
const router = express.Router();
const Movie = require('../models/movie');
const Rental = require('../models/rental');
const { requireAuth } = require('../middleware/auth');

router.get('/profile', requireAuth, (req, res) => {
  res.json({ uid: req.user.uid, email: req.user.email, name: req.user.name });
});

router.get('/rentals', requireAuth, async (req, res, next) => {
  try {
    const rentals = await Rental.findByUserId(req.user.uid);
    const withEstado = await Promise.all(rentals.map(async r => {
      const movie = await Movie.findById(r.pelicula_id);
      return { ...r, estado_pelicula: movie ? movie.estado : 'desconocido' };
    }));
    res.json({ results: withEstado });
  } catch (err) { next(err); }
});

router.get('/rentals/active', requireAuth, async (req, res, next) => {
  try {
    const rentals = await Rental.findActiveByUserId(req.user.uid);
    res.json({ results: rentals });
  } catch (err) { next(err); }
});

router.get('/stats', requireAuth, async (req, res, next) => {
  try {
    const [allRentals, activeRentals] = await Promise.all([
      Rental.findByUserId(req.user.uid),
      Rental.findActiveByUserId(req.user.uid),
    ]);
    const totalGastado = allRentals.reduce((sum, r) => sum + parseFloat(r.precio_alquiler || 0), 0);
    res.json({
      total_alquileres: allRentals.length,
      activos: activeRentals.length,
      total_gastado: totalGastado.toFixed(2),
    });
  } catch (err) { next(err); }
});

module.exports = router;
