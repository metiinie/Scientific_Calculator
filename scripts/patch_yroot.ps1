$ErrorActionPreference = 'Stop'
$path = 'c:\Users\hp\OneDrive\Desktop\Scientific_Calculator\src\ExpressionParser.java'
$c = Get-Content -LiteralPath $path -Raw
$pattern = 'if \(token\.equals\("pow"\)\) \{'
$replacement = 'if (token.equals("pow") || token.equals("yroot")) {'
$c2 = [regex]::Replace($c, $pattern, $replacement, [System.Text.RegularExpressions.RegexOptions]::None)
if ($c2 -ne $c) { Set-Content -LiteralPath $path -Value $c2 -Encoding UTF8; Write-Host 'Patched yroot as binary in RPN.' } else { Write-Host 'Pattern not found; no change.' }
