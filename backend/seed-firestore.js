const https = require('https');
const http  = require('http');

const TMDB_KEY    = '91176676ceea9285ef54eabe1499893c';
const FIREBASE_KEY = 'AIzaSyA_zQW8Z3J06xrNiCtrcFJr0rmCAsGLtMk';
const PROJECT_ID   = 'movirent-256bf';

const BASE_URL  = `https://firestore.googleapis.com/v1/projects/${PROJECT_ID}/databases/(default)/documents`;

function calcularPrecio(puntuacion) {
  if (puntuacion >= 9.0) return 12;
  if (puntuacion >= 8.0) return 10;
  if (puntuacion >= 7.5) return 8;
  if (puntuacion >= 7.0) return 7;
  if (puntuacion >= 6.0) return 5;
  if (puntuacion >= 5.0) return 4;
  return 3;
}

function httpsGet(url) {
  return new Promise((resolve, reject) => {
    https.get(url, { headers: { 'Accept': 'application/json' } }, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        try { resolve(JSON.parse(data)); } catch (e) { reject(e); }
      });
    }).on('error', reject);
  });
}

function firestorePost(collection, docData) {
  return new Promise((resolve, reject) => {
    const body = JSON.stringify({ fields: docToFirestoreFields(docData) });
    const url = `${BASE_URL}/${collection}?key=${FIREBASE_KEY}`;
    const u = new URL(url);
    const req = https.request({
      hostname: u.hostname, path: u.pathname + u.search, method: 'POST',
      headers: { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(body) }
    }, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        if (res.statusCode >= 200 && res.statusCode < 300) {
          try { resolve(JSON.parse(data)); } catch (e) { resolve(data); }
        } else {
          reject(new Error(`HTTP ${res.statusCode}: ${data}`));
        }
      });
    });
    req.on('error', reject);
    req.write(body);
    req.end();
  });
}

function docToFirestoreFields(obj) {
  const fields = {};
  for (const [k, v] of Object.entries(obj)) {
    if (v === null || v === undefined) {
      fields[k] = { nullValue: null };
    } else if (typeof v === 'string') {
      fields[k] = { stringValue: v };
    } else if (typeof v === 'number') {
      if (Number.isInteger(v)) {
        fields[k] = { integerValue: String(v) };
      } else {
        fields[k] = { doubleValue: v };
      }
    } else if (typeof v === 'boolean') {
      fields[k] = { booleanValue: v };
    }
  }
  return fields;
}

function anioDesdeFecha(fecha) {
  if (!fecha) return '';
  const m = fecha.match(/^(\d{4})/);
  return m ? m[1] : '';
}

async function main() {
  console.log('Obteniendo géneros de TMDB...');
  const genreData = await httpsGet(
    `https://api.themoviedb.org/3/genre/movie/list?api_key=${TMDB_KEY}&language=es-ES`);
  const genreMap = {};
  for (const g of (genreData.genres || [])) genreMap[g.id] = g.name;
  console.log(`  → ${Object.keys(genreMap).length} géneros cargados`);

  let todas = [];
  for (let page = 1; page <= 3; page++) {
    console.log(`Obteniendo página ${page} de TMDB populares...`);
    const pop = await httpsGet(
      `https://api.themoviedb.org/3/movie/popular?api_key=${TMDB_KEY}&language=es-ES&page=${page}`);
    if (pop.results) {
      for (const m of pop.results) {
        const generos = (m.genre_ids || []).map(id => genreMap[id]).filter(Boolean);
        todas.push({
          tmdb_id:                m.id,
          titulo:                 m.title,
          descripcion:            m.overview || '',
          genero:                 generos.length > 0 ? generos.join(', ') : 'General',
          puntuacion:             m.vote_average || 0,
          poster_url:             m.poster_path
            ? `https://image.tmdb.org/t/p/w500${m.poster_path}` : '',
          anio:                   anioDesdeFecha(m.release_date),
          precio_alquiler:        calcularPrecio(m.vote_average || 0),
          estado:                 'disponible',
          cliente:                null,
          fecha_alquiler:         null,
          fecha_devolucion:       null,
          user_id:                null
        });
      }
    }
  }

  console.log(`Total películas a insertar: ${todas.length}`);

  for (let i = 0; i < todas.length; i++) {
    const p = todas[i];
    try {
      const result = await firestorePost('peliculas', p);
      console.log(`  [${i + 1}/${todas.length}] ✓ ${p.titulo} (S/ ${p.precio_alquiler})`);
    } catch (e) {
      console.error(`  [${i + 1}/${todas.length}] ✗ ${p.titulo}: ${e.message}`);
    }
    // pequeña pausa para no saturar
    await new Promise(r => setTimeout(r, 300));
  }

  console.log('\n✅ ¡Seed completado!');
}

main().catch(console.error);
