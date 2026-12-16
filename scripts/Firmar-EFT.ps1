$ErrorActionPreference = "Stop"
Set-Location (Split-Path $PSScriptRoot -Parent)
$path = Join-Path $env:USERPROFILE 'deepsource-release.jks'
if (-not (Test-Path $path)) {
    & keytool -genkeypair -storetype JKS -keystore $path -alias deepsource -keyalg RSA -keysize 3072 -validity 10000
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo generar JKS' }
}
$env:DEEPSOURCE_KEYSTORE_PATH = $path
$env:DEEPSOURCE_KEY_ALIAS = 'deepsource'
function Read-Secret($prompt) {
    $secure = Read-Host $prompt -AsSecureString
    $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try { [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
try {
    $env:DEEPSOURCE_STORE_PASSWORD = Read-Secret 'Clave del almacen'
    $env:DEEPSOURCE_KEY_PASSWORD = Read-Secret 'Clave de la llave'
    $gradle = if (Test-Path './gradlew.bat') { './gradlew.bat' } else { 'gradle' }
    & $gradle :app:testDebugUnitTest :app:assembleRelease
    if ($LASTEXITCODE -ne 0) { throw 'Gradle fallo' }
    $apk = 'app/build/outputs/apk/release/app-release.apk'
    if (-not (Test-Path $apk)) { throw 'No se encontro APK firmado' }
    $sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { $env:ANDROID_SDK_ROOT }
    if (-not $sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
    $signer = Get-ChildItem (Join-Path $sdk 'build-tools') -Recurse -Filter apksigner.bat | Sort-Object FullName -Descending | Select-Object -First 1
    if (-not $signer) { throw 'Instala Android SDK Build Tools para verificar la firma' }
    & $signer.FullName verify --verbose --print-certs $apk
    if ($LASTEXITCODE -ne 0) { throw 'Firma no valida' }
    Write-Host "APK verificado: $apk"
} finally {
    Remove-Item Env:DEEPSOURCE_STORE_PASSWORD, Env:DEEPSOURCE_KEY_PASSWORD -ErrorAction SilentlyContinue
}
