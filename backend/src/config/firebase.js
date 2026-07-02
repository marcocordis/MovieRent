const admin = require('firebase-admin');

let app = null;

function getFirebaseApp() {
  if (app) return app;

  const serviceAccountBase64 = process.env.FIREBASE_SERVICE_ACCOUNT_B64;

  if (serviceAccountBase64) {
    const serviceAccount = JSON.parse(
      Buffer.from(serviceAccountBase64, 'base64').toString('utf-8')
    );
    app = admin.initializeApp({ credential: admin.credential.cert(serviceAccount) });
    console.log('Firebase Admin iniciado con service account');
  } else {
    app = admin.initializeApp({ projectId: process.env.FIREBASE_PROJECT_ID || 'movirent-256bf' });
    console.log('Firebase Admin iniciado con Application Default Credentials');
  }

  return app;
}

async function verifyToken(idToken) {
  try {
    const app = getFirebaseApp();
    const decoded = await app.auth().verifyIdToken(idToken);
    return decoded;
  } catch (err) {
    console.error('Error verificando token Firebase:', err.message);
    return null;
  }
}

module.exports = { getFirebaseApp, verifyToken };
