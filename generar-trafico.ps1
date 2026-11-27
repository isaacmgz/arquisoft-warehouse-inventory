# Genera trafico para ver datos en Grafana. Uso: powershell -ExecutionPolicy Bypass -File .\generar-trafico.ps1
$B = "http://localhost:8080"
for ($i = 1; $i -le 60; $i++) {
    Invoke-RestMethod -Uri "$B/api/products?warehouseId=1&page=0&size=5" -Headers @{ "X-API-Version" = "1" } | Out-Null
    Invoke-RestMethod -Uri "$B/api/products?warehouseId=1&page=0&size=5" -Headers @{ "X-API-Version" = "2" } | Out-Null
    Invoke-RestMethod -Uri "$B/api/warehouses?page=0&size=5" -Headers @{ "X-API-Version" = "1" } | Out-Null
    try { Invoke-RestMethod -Uri "$B/api/products?warehouseId=99999" -Headers @{ "X-API-Version" = "1" } | Out-Null } catch { }
    try { Invoke-RestMethod -Uri "$B/api/products?warehouseId=1" | Out-Null } catch { }
    Start-Sleep -Milliseconds 300
}
Write-Host "Listo. Revisa Grafana en http://localhost:3000"
