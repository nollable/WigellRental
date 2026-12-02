# Startar lokal utvecklingsmiljö: databas (Docker) + frontend (Vite).
# Backend startas separat i IntelliJ med run-konfigurationen "Backend (lokal dev)".
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

Write-Host "Startar databasen..."
docker compose -f docker-compose.dev.yml up -d

Set-Location wigellfrontend
if (-not (Test-Path node_modules)) {
    Write-Host "Installerar npm-paket..."
    npm install
}
Write-Host "Startar frontend på http://localhost:5173"
npm run dev
