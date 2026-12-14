# Rebuild the Docker image and restart the container (Windows / PowerShell).
$ErrorActionPreference = "Stop"

$Image     = "demo-app"
$Container = "demo"
$Port      = "8080"

# Always run from the folder this script lives in
Set-Location -Path $PSScriptRoot

# Stop the script if a docker command fails
function Invoke-Docker {
    & docker @args
    if ($LASTEXITCODE -ne 0) { throw "docker $($args -join ' ') failed (exit code $LASTEXITCODE)" }
}

Write-Host "==> Building image '$Image'..."
Invoke-Docker build -t $Image .

Write-Host "==> Removing old container (if any)..."
try { docker rm -f $Container 2>&1 | Out-Null } catch { }

Write-Host "==> Starting new container '$Container' on port $Port..."
Invoke-Docker run -d --name $Container --restart unless-stopped `
    --network demo-net `
    -e DB_URL=jdbc:postgresql://demo-db:5432/demo `
    -p "${Port}:8080" $Image

Write-Host "==> Cleaning up old unused images..."
docker image prune -f | Out-Null

Write-Host "==> Done! Showing logs (Ctrl+C to exit logs, app keeps running):"
docker logs -f $Container
