const pool = require('../config/db');

const Rental = {
  async create({ pelicula_id, user_id, cliente, fecha_alquiler, fecha_devolucion }) {
    const { rows } = await pool.query(
      `INSERT INTO alquileres (pelicula_id, user_id, cliente, fecha_alquiler, fecha_devolucion)
       VALUES ($1, $2, $3, $4, $5) RETURNING *`,
      [pelicula_id, user_id, cliente, fecha_alquiler, fecha_devolucion]
    );
    return rows[0];
  },

  async findByMovieId(peliculaId) {
    const { rows } = await pool.query(
      'SELECT * FROM alquileres WHERE pelicula_id = $1 ORDER BY created_at DESC',
      [peliculaId]
    );
    return rows;
  },

  async findByUserId(userId) {
    const { rows } = await pool.query(
      `SELECT a.*, p.titulo, p.poster_url, p.precio_alquiler, p.genero
       FROM alquileres a
       JOIN peliculas p ON p.id = a.pelicula_id
       WHERE a.user_id = $1
       ORDER BY a.created_at DESC`,
      [userId]
    );
    return rows;
  },

  async findActiveByUserId(userId) {
    const { rows } = await pool.query(
      `SELECT a.*, p.titulo, p.poster_url, p.precio_alquiler, p.genero, p.fecha_devolucion AS devuelve_el
       FROM alquileres a
       JOIN peliculas p ON p.id = a.pelicula_id
       WHERE a.user_id = $1 AND p.estado = 'alquilada'
       ORDER BY a.fecha_devolucion ASC`,
      [userId]
    );
    return rows;
  },

  async findAll() {
    const { rows } = await pool.query(
      'SELECT * FROM alquileres ORDER BY created_at DESC'
    );
    return rows;
  },
};

module.exports = Rental;
