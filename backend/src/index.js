require('dotenv').config();
const path = require('path');
const express = require('express');
const cors = require('cors');
const errorHandler = require('./middleware/errorHandler');
const tmdbRoutes = require('./routes/tmdb');
const movieRoutes = require('./routes/movies');
const rentalRoutes = require('./routes/rentals');
const userRoutes = require('./routes/user');

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

app.use(express.static(path.join(__dirname, '..', 'public')));

app.get('/health', (req, res) => {
  res.json({ status: 'ok', service: 'MovieRent API' });
});

app.use('/api/tmdb', tmdbRoutes);
app.use('/api/peliculas', movieRoutes);
app.use('/api/alquileres', rentalRoutes);
app.use('/api/user', userRoutes);

app.get('*', (req, res) => {
  if (req.path.startsWith('/api/')) return next();
  res.sendFile(path.join(__dirname, '..', 'public', 'index.html'));
});

app.use(errorHandler);

app.listen(PORT, '0.0.0.0', () => {
  console.log(`MovieRent API corriendo en puerto ${PORT}`);
});
