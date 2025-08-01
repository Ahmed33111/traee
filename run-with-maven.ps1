# Script pour exécuter l'application avec Maven et des paramètres de mémoire réduits

Write-Host "Démarrage de l'application avec Maven et mémoire réduite..."

# Définir les variables d'environnement pour réduire l'utilisation de la mémoire
$env:MAVEN_OPTS="-Xmx256m -Xms128m -XX:MaxMetaspaceSize=128m"

# Exécuter l'application avec Spring Boot Maven Plugin
mvn spring-boot:run -DskipTests