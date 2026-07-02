#!/bin/bash
# Script de deploy para MovieRent en K3s
# Requiere: Docker, kubectl configurado

set -e

DOCKER_USER="marcoowo"
IMAGE_NAME="movierent-backend"
IMAGE_TAG="v1"
NAMESPACE="40817962"

echo "=== MovieRent Deploy a K3s ==="
echo "Usuario Docker Hub: $DOCKER_USER"
echo "Imagen: $DOCKER_USER/$IMAGE_NAME:$IMAGE_TAG"
echo "Namespace: $NAMESPACE"
echo ""

# 1. Build imagen backend
echo ">> Construyendo imagen..."
docker build -t $DOCKER_USER/$IMAGE_NAME:$IMAGE_TAG ../backend

# 2. Push a Docker Hub
echo ">> Pusheando a Docker Hub..."
docker push $DOCKER_USER/$IMAGE_NAME:$IMAGE_TAG

# 3. Aplicar manifests
echo ">> Aplicando ConfigMap y Secrets..."
kubectl apply -f namespace.yaml

echo ">> Aplicando PostgreSQL..."
kubectl apply -f postgres.yaml

echo ">> Aplicando Backend..."
kubectl apply -f backend.yaml

echo ""
echo "=== Deploy completado ==="
echo "Esperando que los pods estén listos..."
kubectl wait --for=condition=ready pod -l app=movierent-backend -n $NAMESPACE --timeout=120s
kubectl get pods -n $NAMESPACE

echo ""
echo "La API estará disponible en: http://<NODO_IP>:30080"
echo "Para ver logs: kubectl logs -n $NAMESPACE -l app=movierent-backend --tail=50"
