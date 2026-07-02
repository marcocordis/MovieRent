const pool = require('../config/db');

const Movie = {
  async findAll({ estado, orderBy = 'titulo ASC' } = {}) {
    let sql = 'SELECT * FROM peliculas';
    const params = [];
    if (estado) {
      sql += ' WHERE estado = $1';
      params.push(estado);
    }
    sql += ` ORDER BY ${orderBy}`;
    const { rows } = await pool.query(sql, params);
    return rows;
  },

  async findById(id) {
    const { rows } = await pool.query('SELECT * FROM peliculas WHERE id = $1', [id]);
    return rows[0] || null;
  },

  async findByTmdbId(tmdbId) {
    const { rows } = await pool.query('SELECT * FROM peliculas WHERE tmdb_id = $1', [tmdbId]);
    return rows[0] || null;
  },

  async create({ tmdb_id, titulo, descripcion, genero, puntuacion, poster_url, anio, precio_alquiler }) {
    const { rows } = await pool.query(
      `INSERT INTO peliculas (tmdb_id, titulo, descripcion, genero, puntuacion, poster_url, anio, precio_alquiler)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8)
       RETURNING *`,
      [tmdb_id, titulo, descripcion, genero, puntuacion, poster_url, anio, precio_alquiler || 5.0]
    );
    return rows[0];
  },

  async update(id, fields) {
    const keys = Object.keys(fields);
    if (keys.length === 0) return null;
    const setClauses = keys.map((k, i) => `${k} = $${i + 2}`);
    const values = keys.map((k) => fields[k]);
    const { rows } = await pool.query(
      `UPDATE peliculas SET ${setClauses.join(', ')}, updated_at = NOW() WHERE id = $1 RETURNING *`,
      [id, ...values]
    );
    return rows[0] || null;
  },

  async delete(id) {
    const { rowCount } = await pool.query('DELETE FROM peliculas WHERE id = $1', [id]);
    return rowCount > 0;
  },

  async count(estado) {
    let sql = 'SELECT COUNT(*)::int AS count FROM peliculas';
    const params = [];
    if (estado) {
      sql += ' WHERE estado = $1';
      params.push(estado);
    }
    const { rows } = await pool.query(sql, params);
    return rows[0].count;
  },
};

module.exports = Movie;
