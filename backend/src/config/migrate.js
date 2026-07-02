require('dotenv').config();
const pool = require('./db');

const SQL = `
CREATE TABLE IF NOT EXISTS peliculas (
  id              SERIAL PRIMARY KEY,
  tmdb_id         INTEGER UNIQUE NOT NULL,
  titulo          TEXT NOT NULL,
  descripcion     TEXT,
  genero          TEXT,
  puntuacion      REAL DEFAULT 0,
  poster_url      TEXT,
  anio            TEXT,
  precio_alquiler REAL DEFAULT 5.0,
  estado          TEXT DEFAULT 'disponible' CHECK (estado IN ('disponible', 'alquilada')),
  cliente         TEXT,
  fecha_alquiler  TEXT,
  fecha_devolucion TEXT,
  user_id         TEXT,
  created_at      TIMESTAMP DEFAULT NOW(),
  updated_at      TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS alquileres (
  id              SERIAL PRIMARY KEY,
  pelicula_id     INTEGER REFERENCES peliculas(id) ON DELETE CASCADE,
  user_id         TEXT,
  cliente         TEXT NOT NULL,
  fecha_alquiler  TEXT NOT NULL,
  fecha_devolucion TEXT NOT NULL,
  created_at      TIMESTAMP DEFAULT NOW()
);

-- Migrar datos existentes: agregar columna user_id si no existe
DO $$ BEGIN
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='peliculas' AND column_name='user_id') THEN
    ALTER TABLE peliculas ADD COLUMN user_id TEXT;
  END IF;
  IF NOT EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='alquileres' AND column_name='user_id') THEN
    ALTER TABLE alquileres ADD COLUMN user_id TEXT;
  END IF;
END $$;
`;

async function migrate() {
  try {
    await pool.query(SQL);
    console.log('Migraciones ejecutadas correctamente.');
  } catch (err) {
    console.error('Error ejecutando migraciones:', err);
  } finally {
    await pool.end();
  }
}

migrate();
