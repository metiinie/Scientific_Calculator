$ErrorActionPreference = 'Stop'
$path = 'c:\Users\hp\OneDrive\Desktop\Scientific_Calculator\src\ExpressionParser.java'
$c = Get-Content -LiteralPath $path -Raw

# 1) Treat yroot as binary function in RPN evaluation
$c = $c -replace 'if \(token\.equals\("pow"\)\) \{', 'if (token.equals("pow") || token.equals("yroot")) {'

# 2) Insert hyperbolic trig tokenization before plain trig
$c = $c -replace 'if \(expression\.startsWith\("sin", i\)\) \{', 'if (expression.startsWith("sinh", i)) {' + "`n" + '                    tokens.add("sinh");' + "`n" + '                    i += 3;' + "`n" + '                } else if (expression.startsWith("sin", i)) {'
$c = $c -replace '\} else if \(expression\.startsWith\("cos", i\)\) \{', '} else if (expression.startsWith("cosh", i)) {' + "`n" + '                    tokens.add("cosh");' + "`n" + '                    i += 3;' + "`n" + '                } else if (expression.startsWith("cos", i)) {'
$c = $c -replace '\} else if \(expression\.startsWith\("tan", i\)\) \{', '} else if (expression.startsWith("tanh", i)) {' + "`n" + '                    tokens.add("tanh");' + "`n" + '                    i += 3;' + "`n" + '                } else if (expression.startsWith("tan", i)) {'

# 3) Insert asinh/acosh/atanh before asin/acos/atan
$c = $c -replace '\} else if \(expression\.startsWith\("asin", i\)\) \{', '} else if (expression.startsWith("asinh", i)) {' + "`n" + '                    tokens.add("asinh");' + "`n" + '                    i += 4;' + "`n" + '                } else if (expression.startsWith("asin", i)) {'
$c = $c -replace '\} else if \(expression\.startsWith\("acos", i\)\) \{', '} else if (expression.startsWith("acosh", i)) {' + "`n" + '                    tokens.add("acosh");' + "`n" + '                    i += 4;' + "`n" + '                } else if (expression.startsWith("acos", i)) {'
$c = $c -replace '\} else if \(expression\.startsWith\("atan", i\)\) \{', '} else if (expression.startsWith("atanh", i)) {' + "`n" + '                    tokens.add("atanh");' + "`n" + '                    i += 4;' + "`n" + '                } else if (expression.startsWith("atan", i)) {'

# 4) Add sinh/cosh/tanh to isFunction()
$c = $c -replace 'token\.equals\("asin"\) \|\| token\.equals\("acos"\) \|\| token\.equals\("atan"\) \|\|(\s*)\r?\n\s*token\.equals\("asinh"\)', 'token.equals("asin") || token.equals("acos") || token.equals("atan") ||' + "`n                " + 'token.equals("sinh") || token.equals("cosh") || token.equals("tanh") ||' + "`n                " + 'token.equals("asinh")'

# 5) Add applyFunction cases for sinh/cosh/tanh before asinh
$c = $c -replace '(\}\r?\n\s*case "asinh")', "`n            case `"sinh`" -> Math.sinh(a);`n            case `"cosh`" -> Math.cosh(a);`n            case `"tanh`" -> Math.tanh(a);`n$1"

Set-Content -LiteralPath $path -Value $c -Encoding UTF8
Write-Host 'Updated ExpressionParser.java'
