$body = '{"phoneNumber":"+1234567890","email":"test@example.com","code":"WALLET123","initialBalance":100.00,"currency":"USD"}'
try {
    $r = Invoke-RestMethod -Uri 'http://localhost:8080/api/wallets' -Method Post -ContentType 'application/json' -Body $body
    Write-Host 'CREATE_OK'
    Write-Host ($r | ConvertTo-Json -Depth 5)
} catch {
    Write-Host 'CREATE_ERROR'
    Write-Host $_.Exception.Message
}
Write-Host '---'
try {
    $b = Invoke-RestMethod -Uri 'http://localhost:8080/api/wallets/%2B1234567890/balance' -Method Get
    Write-Host 'BALANCE_OK'
    Write-Host ($b | ConvertTo-Json -Depth 5)
} catch {
    Write-Host 'BALANCE_ERROR'
    Write-Host $_.Exception.Message
}
