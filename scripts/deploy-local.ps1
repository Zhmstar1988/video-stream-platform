Write-Host "===== 本地部署视频平台 =====" -ForegroundColor Cyan
Write-Host "1. 启动 Docker Compose 基础设施" -ForegroundColor Yellow
cd infra/docker
docker compose up -d
Write-Host "等待基础设施启动..."
Start-Sleep -Seconds 60
Write-Host "2. 启动各微服务 (后台)" -ForegroundColor Yellow
$svcs = @("gateway","auth","user","upload","catalog","ranking","video","payment","search","community","content","ops")
foreach ($svc in $svcs) {
    Start-Job -ScriptBlock { param($s) mvn -pl "apps/$s" spring-boot:run -DskipTests } -ArgumentList $svc -Name $svc | Out-Null
}
Write-Host "3. 所有服务启动中, 查看状态: Get-Job" -ForegroundColor Green
Write-Host "===== 完成 ====="
