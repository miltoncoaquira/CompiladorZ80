# Script para compilar y ejecutar la GUI del Compilador Z80
# Este script compila el lexer, parser y la interfaz gráfica, y luego ejecuta la GUI

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$libDir = Join-Path $projectRoot "lib"
$srcDir = Join-Path $projectRoot "src"

Write-Host "=== Z80 Compiler GUI Build ===" -ForegroundColor Green

# 1. Generar Parser con CUP
Write-Host "`n[1/5] Generando parser con CUP..." -ForegroundColor Yellow
Push-Location (Join-Path $srcDir "main\java\parser")
java -jar (Join-Path $libDir "java-cup-11b.jar") -parser ParserZ80 -symbols sym parserZ80.cup
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error en CUP" -ForegroundColor Red
    exit 1
}
Pop-Location

# 2. Generar Lexer con JFlex
Write-Host "[2/5] Generando lexer con JFlex..." -ForegroundColor Yellow
Push-Location (Join-Path $srcDir "main\java\lexer")
java -jar (Join-Path $libDir "jflex-full-1.9.1.jar") lexerZ80_CUP.flex
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error en JFlex" -ForegroundColor Red
    exit 1
}
Pop-Location

# 3. Crear directorio de compilación
Write-Host "[3/5] Preparando directorios..." -ForegroundColor Yellow
$outputDir = Join-Path $projectRoot "build"
if (Test-Path $outputDir) {
    Remove-Item $outputDir -Recurse -Force
}
New-Item -ItemType Directory -Path $outputDir | Out-Null

# 4. Compilar archivos Java
Write-Host "[4/5] Compilando archivos Java..." -ForegroundColor Yellow
$classPath = Join-Path $libDir "java-cup-11b-runtime.jar"
$files = @(

    (Join-Path $srcDir "main\java\semantic\TipoDato.java"),
    (Join-Path $srcDir "main\java\semantic\CategoriaSimbolo.java"),
    (Join-Path $srcDir "main\java\semantic\ErrorSemantico.java"),
    (Join-Path $srcDir "main\java\semantic\Simbolo.java"),
    (Join-Path $srcDir "main\java\semantic\Scope.java"),
    (Join-Path $srcDir "main\java\semantic\TablaSimbolos.java"),
    (Join-Path $srcDir "main\java\semantic\AnalizadorSemantico.java"),
    (Join-Path $srcDir "main\java\semantic\GeneradorZ80.java"),
    (Join-Path $srcDir "main\java\semantic\ASTCodeGenerator.java"),
    (Join-Path $srcDir "main\java\ast\ASTNode.java"),
    (Join-Path $srcDir "main\java\ast\IntermediateVisitor.java"),
    (Join-Path $srcDir "main\java\ast\Expr.java"),
    (Join-Path $srcDir "main\java\ast\Stmt.java"),
    (Join-Path $srcDir "main\java\ast\Program.java"),
    (Join-Path $srcDir "main\java\ast\Function.java"),
    (Join-Path $srcDir "main\java\ast\VarDecl.java"),
    (Join-Path $srcDir "main\java\ast\Assign.java"),
    (Join-Path $srcDir "main\java\ast\IfStmt.java"),
    (Join-Path $srcDir "main\java\ast\WhileStmt.java"),
    (Join-Path $srcDir "main\java\ast\ReturnStmt.java"),
    (Join-Path $srcDir "main\java\ast\LiteralExpr.java"),
    (Join-Path $srcDir "main\java\ast\VarExpr.java"),
    (Join-Path $srcDir "main\java\ast\BinaryExpr.java"),
    (Join-Path $srcDir "main\java\ast\CallExpr.java"),
    (Join-Path $srcDir "main\java\ast\UnaryExpr.java"),
    (Join-Path $srcDir "main\java\ir\IRInstruction.java"),
    (Join-Path $srcDir "main\java\ir\IRProgram.java"),
    (Join-Path $srcDir "main\java\ir\IntermediateCodeGenerator.java"),
    (Join-Path $srcDir "main\java\ast\ASTVisitor.java"),
    (Join-Path $srcDir "main\java\parser\sym.java"),
    (Join-Path $srcDir "main\java\parser\SyntaxErrorException.java"),
    (Join-Path $srcDir "main\java\parser\ParserZ80.java"),
    (Join-Path $srcDir "main\java\lexer\LexerZ80.java"),
    (Join-Path $srcDir "main\java\prueba\CompilerGUI.java")
)

javac --release 21 -cp $classPath -d $outputDir $files
if ($LASTEXITCODE -ne 0) {
    Write-Host "Error en javac" -ForegroundColor Red
    exit 1
}

Write-Host "`n=== Compilación completada ===" -ForegroundColor Green

# 5. Ejecutar la GUI
Write-Host "`n[5/5] Ejecutando GUI..." -ForegroundColor Yellow
Write-Host "Abriendo Compilador Z80 GUI..." -ForegroundColor Green
java -cp ($outputDir + ";" + $classPath) prueba.CompilerGUI

