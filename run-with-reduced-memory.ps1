# Script pour exécuter l'application avec des paramètres de mémoire réduits

# Compiler le projet
Write-Host "Compilation du projet..."
mvn clean compile -DskipTests

# Vérifier si la compilation a réussi
if ($LASTEXITCODE -eq 0) {
    Write-Host "Compilation réussie. Démarrage de l'application..."
    
    # Exécuter l'application avec des paramètres de mémoire réduits
    java -Xmx256m -Xms128m -XX:MaxMetaspaceSize=128m -jar target/classes com.todoapp.TodoApplication
} else {
    Write-Host "La compilation a échoué. Veuillez vérifier les erreurs ci-dessus."
}