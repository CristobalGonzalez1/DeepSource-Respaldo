# Ejecutar desde la raiz del proyecto: .\scripts\FIRMAR_APK_RELEASE.ps1
# Requiere Android Studio/SDK y Gradle instalado (o variable GRADLE_CMD con la ruta).
$ErrorActionPreference = "Stop"
$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
Set-Location $root
$keystore = Join-Path $env:USERPROFILE "deepsource-release-key.p12"
$alias = "deepsource-release"
$keytool = "keytool"
if (-not (Test-Path $keystore)) {
    Write-Host "Se creara una NUEVA clave privada para firmar las versiones release." -ForegroundColor Yellow
    Write-Host "Conserva el archivo .p12 y su contrasena; sin ellos no podras actualizar el mismo APK firmado." -ForegroundColor Yellow
    & $keytool -genkeypair -v -keystore $keystore -storetype PKCS12 -alias $alias -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=DeepSource EFT, OU=Duoc UC, O=DeepSource, L=Santiago, C=CL"
    if ($LASTEXITCODE -ne 0) { throw "No se pudo generar el keystore" }
}
$storePass = Read-Host "Contrasena del keystore para esta compilacion" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($storePass)
try { $plain = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr) }
finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr) }
$env:DEEPSOURCE_KEYSTORE_PATH = $keystore
$env:DEEPSOURCE_STORE_PASSWORD = $plain
$env:DEEPSOURCE_KEY_ALIAS = $alias
$env:DEEPSOURCE_KEY_PASSWORD = $plain
$gradleCommand = $env:GRADLE_CMD
if (-not $gradleCommand) {
    if (Test-Path (Join-Path $root "gradlew.bat")) { $gradleCommand = Join-Path $root "gradlew.bat" }
    else { $gradleCommand = "gradle" }
}
try {
    & $gradleCommand ":app:assembleRelease" --no-daemon --rerun-tasks
    if ($LASTEXITCODE -ne 0) { throw "Gradle no pudo compilar la release" }
    $apk = Join-Path $root "app\build\outputs\apk\release\app-release.apk"
    if (-not (Test-Path $apk)) { throw "APK firmado no encontrado: $apk" }
    Write-Host "APK release generado: $apk" -ForegroundColor Green
} finally {
    Remove-Item Env:DEEPSOURCE_KEYSTORE_PATH -ErrorAction SilentlyContinue
    Remove-Item Env:DEEPSOURCE_STORE_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:DEEPSOURCE_KEY_ALIAS -ErrorAction SilentlyContinue
    Remove-Item Env:DEEPSOURCE_KEY_PASSWORD -ErrorAction SilentlyContinue
    $plain = $null
}
