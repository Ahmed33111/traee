# Script PowerShell pour télécharger et exécuter Maven

$MAVEN_VERSION = "3.9.5"
$MAVEN_URL = "https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/$MAVEN_VERSION/apache-maven-$MAVEN_VERSION-bin.zip"
$MAVEN_ZIP = "$env:TEMP\maven.zip"
$MAVEN_DIR = "$env:TEMP\apache-maven-$MAVEN_VERSION"

# Télécharger Maven si nécessaire
if (-not (Test-Path $MAVEN_DIR)) {
    Write-Host "Téléchargement de Maven $MAVEN_VERSION..."
    Invoke-WebRequest -Uri $MAVEN_URL -OutFile $MAVEN_ZIP
    
    Write-Host "Extraction de Maven..."
    Expand-Archive -Path $MAVEN_ZIP -DestinationPath $env:TEMP -Force
}

# Exécuter Maven
$MAVEN_BIN = "$MAVEN_DIR\bin\mvn.cmd"
Write-Host "Exécution de Maven..."
& $MAVEN_BIN spring-boot:run