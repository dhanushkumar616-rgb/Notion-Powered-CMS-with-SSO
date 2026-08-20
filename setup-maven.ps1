$toolsDir = "d:\don\Yzone\Proto\.tools"
if (-not (Test-Path $toolsDir)) {
    New-Item -ItemType Directory -Path $toolsDir -Force | Out-Null
}

$zipPath = Join-Path $toolsDir "apache-maven-3.9.6-bin.zip"
$extractDir = Join-Path $toolsDir "apache-maven-3.9.6"

if (-not (Test-Path $extractDir)) {
    Write-Host "Downloading Apache Maven 3.9.6..."
    $url = "https://dlcdn.apache.org/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
    $backupUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
    try {
        Invoke-WebRequest -Uri $url -OutFile $zipPath -UseBasicParsing
    } catch {
        Write-Host "Falling back to archive.apache.org..."
        Invoke-WebRequest -Uri $backupUrl -OutFile $zipPath -UseBasicParsing
    }
    
    Write-Host "Extracting Maven..."
    Expand-Archive -Path $zipPath -DestinationPath $toolsDir -Force
    if (Test-Path $zipPath) {
        Remove-Item $zipPath -Force
    }
}

$mvnCmd = Join-Path $extractDir "bin\mvn.cmd"
Write-Host "Maven installed at: $mvnCmd"
& $mvnCmd -version
