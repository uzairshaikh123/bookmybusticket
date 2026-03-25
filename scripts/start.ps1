$base = if ($env:APP_BASE_URL) { $env:APP_BASE_URL } else { "http://localhost:8081" }
$port = ([uri]$base).Port
$conn = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue
if ($conn) {
  $pidToKill = $conn[0].OwningProcess
  if ($pidToKill -ne $PID) {
    Write-Host "Stopping process on port ${port}: $pidToKill"
    Stop-Process -Id $pidToKill -Force
    Start-Sleep -Seconds 1
  } else {
    Write-Host "Port $port is bound by current shell; skipping self-termination"
  }
}
Write-Host "Starting Spring Boot app on $base"
& mvn.cmd spring-boot:run
