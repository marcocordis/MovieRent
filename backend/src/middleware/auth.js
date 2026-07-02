const { verifyToken } = require('../config/firebase');

async function requireAuth(req, res, next) {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Token requerido' });
  }

  const token = authHeader.split(' ')[1];
  const decoded = await verifyToken(token);

  if (!decoded) {
    return res.status(401).json({ error: 'Token inválido o expirado' });
  }

  req.user = {
    uid: decoded.uid,
    email: decoded.email || 'unknown@email.com',
    name: decoded.name || decoded.email || 'Usuario',
  };

  next();
}

async function optionalAuth(req, res, next) {
  const authHeader = req.headers.authorization;
  if (!authHeader || !authHeader.startsWith('Bearer ')) {
    req.user = null;
    return next();
  }

  const token = authHeader.split(' ')[1];
  const decoded = await verifyToken(token);
  req.user = decoded ? { uid: decoded.uid, email: decoded.email || '' } : null;
  next();
}

module.exports = { requireAuth, optionalAuth };
