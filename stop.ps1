# Stop the app container (Windows / PowerShell). Pass -All to also stop the database.
#   .\stop.ps1        stop the app
#   .\stop.ps1 -All   stop the app and the database
param([switch]$All)

$Container   = "demo"
$DbContainer = "demo-db"

function Stop-DemoContainer($Name) {
    $running = docker ps -q -f "name=^$Name$"
    if ($running) {
        Write-Host "==> Stopping '$Name'..."
        docker stop $Name | Out-Null
        if ($LASTEXITCODE -ne 0) { throw "Could not stop '$Name' (exit code $LASTEXITCODE)" }
        Write-Host "    '$Name' stopped."
    } else {
        Write-Host "==> '$Name' is not running."
    }
}

Stop-DemoContainer $Container

if ($All) {
    Stop-DemoContainer $DbContainer
}

Write-Host "==> Done. Start again with: docker start $Container (or .\rebuild.ps1 to rebuild)"
