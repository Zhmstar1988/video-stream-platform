param([string]$BaseUrl="http://localhost:8080")
$services = @("auth","user","upload","catalog","ranking","video","payment","search","community","content","ops")
foreach ($svc in $services) {
    Write-Host -NoNewline "$svc : "
    try {
        $r = Invoke-WebRequest -Uri "$BaseUrl/api/$svc/health" -TimeoutSec 5 -UseBasicParsing
        Write-Host "OK ($($r.StatusCode))" -ForegroundColor Green
    } catch {
        Write-Host "FAIL" -ForegroundColor Red
    }
}
