$ErrorActionPreference = 'Stop'
$path = 'c:\Users\hp\OneDrive\Desktop\Scientific_Calculator\src\ExpressionParser.java'
$c = Get-Content -LiteralPath $path -Raw
$pattern = 'case "yroot" -> Math\.pow\(b, 1\.0 \/ a\);[^
]*'
$replacement = @'
case "yroot" -> {
                if (b < 0) {
                    double ai = Math.rint(a);
                    if (Math.abs(a - ai) < 1e-10 && ((long)Math.abs(ai)) % 2 == 1) {
                        yield -Math.pow(-b, 1.0 / a);
                    } else {
                        throw new ArithmeticException("Even root of negative number");
                    }
                }
                yield Math.pow(b, 1.0 / a);
            }
'@
$c2 = [regex]::Replace($c, $pattern, $replacement, [System.Text.RegularExpressions.RegexOptions]::Multiline)
if ($c2 -ne $c) {
    Set-Content -LiteralPath $path -Value $c2 -Encoding UTF8
    Write-Host 'Enhanced yroot handling for negative radicands.'
} else {
    Write-Host 'Pattern not found; no changes made.'
}
