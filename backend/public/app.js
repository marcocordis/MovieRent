firebase.initializeApp(firebaseConfig);
const auth = firebase.auth();
const db = firebase.firestore();

const loginView = document.getElementById('loginView');
const dashboardView = document.getElementById('dashboardView');

auth.onAuthStateChanged(user => {
  if (user) {
    showDashboard(user);
  } else {
    showLogin();
  }
});

function showLogin() {
  loginView.classList.remove('hidden');
  dashboardView.classList.add('hidden');
}

function showDashboard(user) {
  loginView.classList.add('hidden');
  dashboardView.classList.remove('hidden');
  document.getElementById('userEmail').textContent = user.email;
  loadDashboard(user);
}

function getErrorMsg(err) {
  const map = {
    'auth/user-not-found': 'Usuario no encontrado',
    'auth/wrong-password': 'Contraseña incorrecta',
    'auth/invalid-credential': 'Credenciales inválidas',
    'auth/email-already-in-use': 'El correo ya está registrado',
    'auth/weak-password': 'La contraseña debe tener al menos 6 caracteres',
    'auth/network-request-failed': 'Error de red — verifica tu conexión a internet',
  };
  return map[err.code] || err.message || 'Error desconocido';
}

function showLoginError(msg) {
  document.getElementById('loginError').textContent = msg;
  document.getElementById('loginError').classList.remove('hidden');
}

function setLoginLoading(loading) {
  document.getElementById('loginLoading').classList.toggle('hidden', !loading);
  document.getElementById('btnLogin').disabled = loading;
  document.getElementById('btnRegister').disabled = loading;
}

async function login() {
  document.getElementById('loginError').classList.add('hidden');
  const email = document.getElementById('loginEmail').value.trim();
  const password = document.getElementById('loginPassword').value.trim();
  if (!email || !password) return showLoginError('Completa todos los campos');
  setLoginLoading(true);
  try {
    await auth.signInWithEmailAndPassword(email, password);
  } catch (err) {
    showLoginError(getErrorMsg(err));
  }
  setLoginLoading(false);
}

async function register() {
  document.getElementById('loginError').classList.add('hidden');
  const email = document.getElementById('loginEmail').value.trim();
  const password = document.getElementById('loginPassword').value.trim();
  if (!email || !password) return showLoginError('Completa todos los campos');
  if (password.length < 6) return showLoginError('La contraseña debe tener al menos 6 caracteres');
  setLoginLoading(true);
  try {
    await auth.createUserWithEmailAndPassword(email, password);
  } catch (err) {
    showLoginError(getErrorMsg(err));
  }
  setLoginLoading(false);
}

function logout() {
  auth.signOut();
}

async function loadDashboard(user) {
  const uid = user.uid;

  try {
    const [rentalsSnap, peliculasSnap] = await Promise.all([
      db.collection('alquileres').where('user_id', '==', uid).get(),
      db.collection('peliculas').where('user_id', '==', uid).get(),
    ]);

    const peliculasCache = {};
    let totalGastado = 0;

    const rentals = Array.from(rentalsSnap.docs).sort((a, b) => {
      const tA = a.data().created_at ? a.data().created_at.toMillis() : 0;
      const tB = b.data().created_at ? b.data().created_at.toMillis() : 0;
      return tB - tA;
    });
    const history = [];
    for (const doc of rentals) {
      const data = doc.data();
      const pelId = data.pelicula_id;

      if (!peliculasCache[pelId]) {
        const pelDoc = await db.collection('peliculas').doc(pelId).get();
        peliculasCache[pelId] = pelDoc.exists ? pelDoc.data() : null;
      }

      const pel = peliculasCache[pelId];
      const titulo = pel ? (pel.titulo || '—') : '—';
      const precio = pel ? (pel.precio_alquiler || 0) : 0;
      totalGastado += precio;

      history.push({
        titulo,
        cliente: data.cliente,
        fecha_alquiler: data.fecha_alquiler,
        fecha_devolucion: data.fecha_devolucion,
      });
    }

    const activeRentals = [];
    for (const doc of peliculasSnap.docs) {
      const data = doc.data();
      if (data.estado === 'alquilada') {
        activeRentals.push({
          titulo: data.titulo || '—',
          cliente: data.cliente,
          fecha_alquiler: data.fecha_alquiler,
          fecha_devolucion: data.fecha_devolucion,
        });
      }
    }

    document.getElementById('statTotal').textContent = history.length;
    document.getElementById('statActive').textContent = activeRentals.length;
    document.getElementById('statSpent').textContent = `S/ ${totalGastado.toFixed(2)}`;
    renderActiveRentals(activeRentals);
    renderHistory(history);

  } catch (err) {
    console.error('Error cargando dashboard:', err);
  }
}

function renderActiveRentals(rentals) {
  const container = document.getElementById('activeRentals');
  if (!rentals || rentals.length === 0) {
    container.innerHTML = '<p class="empty">No tienes películas alquiladas</p>';
    return;
  }
  container.innerHTML = rentals.map(r => `
    <div class="rental-card">
      <h3>${escapeHtml(r.titulo)}</h3>
      <div class="meta">Cliente: ${escapeHtml(r.cliente || '—')}</div>
      <div class="meta">Alquilado: ${r.fecha_alquiler || '—'}</div>
      <div class="meta">Devuelve: ${r.fecha_devolucion || '—'}</div>
      <span class="badge badge-active">En curso</span>
    </div>
  `).join('');
}

function renderHistory(rentals) {
  const container = document.getElementById('rentalHistory');
  if (!rentals || rentals.length === 0) {
    container.innerHTML = '<p class="empty">No hay historial</p>';
    return;
  }
  container.innerHTML = rentals.map(r => `
    <div class="rental-card">
      <h3>${escapeHtml(r.titulo)}</h3>
      <div class="meta">Cliente: ${escapeHtml(r.cliente || '—')} | ${r.fecha_alquiler || '—'} → ${r.fecha_devolucion || '—'}</div>
    </div>
  `).join('');
}

function escapeHtml(str) {
  if (!str) return '';
  const div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}
