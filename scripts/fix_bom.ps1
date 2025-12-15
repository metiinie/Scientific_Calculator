$ErrorActionPreference = 'Stop'
$path = 'c:\Users\hp\OneDrive\Desktop\Scientific_Calculator\src\ExpressionParser.java'
$content = Get-Content -LiteralPath $path -Raw
$enc = New-Object System.Text.UTF8Encoding($false)
[System.IO.File]::WriteAllText($path, $content, $enc)
Write-Host 'Re-saved ExpressionParser.java without BOM'
