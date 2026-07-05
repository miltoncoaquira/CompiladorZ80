# Script rápido para ejecutar la GUI (sin recompilar)
# Usa esto después de haber compilado al menos una vez

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$libDir = Join-Path $projectRoot "lib"
$outputDir = Join-Path $projectRoot "build"

if (-not (Test-Path $outputDir)) {
    Write-Host "Error: No se encontró el directorio 'build'" -ForegroundColor Red
    Write-Host "Ejecuta run-gui.ps1 primero para compilar" -ForegroundColor Yellow
    exit 1
}

$classPath = Join-Path $libDir "java-cup-11b-runtime.jar"
Write-Host "╔════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║   Z80 Compiler GUI - Iniciando...          ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""
java -cp ($outputDir + ";" + $classPath) prueba.CompilerGUI
