#!/bin/bash
# Script de deploy para MovieRent
# Requiere: Docker y Docker Compose en el servidor

set -e

echo "=== MovieRent Deploy ==="

# Verificar que existe .env con TMDB_API_KEY
if [ ! -f .env ]; then
  echo "ERROR: Crea un archivo .env en la raíz con TMDB_API_KEY=tu_key"
  echo "Ejemplo: echo 'TMDB_API_KEY=abc123' > .env"
  exit 1
fi

# Construir y levantar servicios
echo "Construyendo imágenes..."
docker compose build

echo "Levantando servicios..."
docker compose up -d

echo "=== Deploy completado ==="
echo "API disponible en: http://localhost:3000"
echo "Health check: http://localhost:3000/health"

# Mostrar logs
docker compose logs -f --tail=20
