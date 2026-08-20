$loginResp = Invoke-RestMethod -Uri "http://localhost:8080/api/auth/dev-login" -Method Post -Body '{"role":"VIEWER"}' -ContentType "application/json"
$token = $loginResp.token
$headers = @{ "Authorization" = "Bearer $token" }

$content = Invoke-RestMethod -Uri "http://localhost:8080/api/content" -Method Get -Headers $headers
Write-Host "Total records visible to VIEWER: $($content.Count)"
foreach ($item in $content) {
    Write-Host "  - Title: $($item.title) | Visibility: $($item.visibility -join ', ')"
}
