# Script de deploy para MovieRent en K3s (Windows)
param(
    [string]$DockerUser = "marcoowo",
    [string]$ImageName = "movierent-backend",
    [string]$ImageTag = "v1",
    [string]$Namespace = "40817962"
)

Write-Host "=== MovieRent Deploy a K3s ===" -ForegroundColor Cyan
Write-Host "Usuario Docker Hub: $DockerUser"
Write-Host "Imagen: $DockerUser/$ImageName`:$ImageTag"
Write-Host "Namespace: $Namespace"
Write-Host ""

# 1. Login a Docker Hub (solicita password)
Write-Host ">> Iniciando sesión en Docker Hub..." -ForegroundColor Yellow
docker login --username $DockerUser

# 2. Build imagen backend
Write-Host ">> Construyendo imagen..." -ForegroundColor Yellow
docker build -t "$DockerUser/$ImageName`:$ImageTag" (Join-Path $PSScriptRoot "..\backend")

# 3. Push a Docker Hub
Write-Host ">> Pusheando a Docker Hub..." -ForegroundColor Yellow
docker push "$DockerUser/$ImageName`:$ImageTag"

# 4. Aplicar manifests
Write-Host ">> Aplicando ConfigMap y Secrets..." -ForegroundColor Yellow
kubectl apply -f (Join-Path $PSScriptRoot "namespace.yaml")

Write-Host ">> Aplicando PostgreSQL..." -ForegroundColor Yellow
kubectl apply -f (Join-Path $PSScriptRoot "postgres.yaml")

Write-Host ">> Aplicando Backend..." -ForegroundColor Yellow
kubectl apply -f (Join-Path $PSScriptRoot "backend.yaml")

Write-Host ""
Write-Host "=== Deploy completado ===" -ForegroundColor Green
Write-Host "Verificando pods..."
kubectl get pods -n $Namespace

Write-Host ""
Write-Host "La API estará disponible en: http://<NODO_IP>:30080" -ForegroundColor Cyan
Write-Host "Para ver logs: kubectl logs -n $Namespace -l app=movierent-backend --tail=50"
