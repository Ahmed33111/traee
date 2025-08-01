# Todo App avec Spring Boot et Authentification Utilisateur

Une application de gestion de tâches (Todo List) avec authentification utilisateur, développée avec Spring Boot. Cette application permet aux utilisateurs de gérer leurs tâches efficacement avec une interface utilisateur moderne et sécurisée.

## Fonctionnalités

- **Authentification**: Inscription et connexion des utilisateurs
- **Ajouter des tâches**: Ajoutez facilement de nouvelles tâches à votre liste
- **Modifier des tâches**: Mettez à jour les tâches existantes en un clic
- **Supprimer des tâches**: Supprimez les tâches dont vous n'avez plus besoin
- **Marquer comme terminé**: Cochez les tâches au fur et à mesure que vous les terminez
- **Filtrer les tâches**: Affichez toutes les tâches, les tâches actives ou les tâches terminées
- **Effacer les tâches terminées**: Supprimez toutes les tâches terminées en une seule fois
- **Persistance des données**: Vos tâches sont sauvegardées dans une base de données
- **Design responsive**: Fonctionne sur les appareils de bureau et mobiles
- **Compteur de tâches**: Indique combien de tâches restent à accomplir

## Technologies utilisées

- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- Thymeleaf
- H2 Database (base de données en mémoire)
- Lombok
- HTML5/CSS3/JavaScript
- Font Awesome (pour les icônes)

## Prérequis

- Java 17 ou supérieur
- Maven

## Installation et exécution

1. Clonez ce dépôt
2. Naviguez vers le répertoire du projet
3. Exécutez l'application avec Maven :

```bash
mvn spring-boot:run
```

4. Accédez à l'application dans votre navigateur à l'adresse : http://localhost:8080

## Accès à la base de données H2

La console H2 est accessible à l'adresse : http://localhost:8080/h2-console

Paramètres de connexion :
- JDBC URL: jdbc:h2:mem:tododb
- Username: sa
- Password: (laissez vide)

## Accès mobile

Pour accéder à l'application depuis un appareil mobile sur le même réseau :

1. Trouvez l'adresse IP de votre ordinateur sur le réseau local
2. Modifiez le fichier `application.properties` pour ajouter :
   ```
   server.address=0.0.0.0
   ```
3. Redémarrez l'application
4. Accédez à l'application depuis votre appareil mobile en utilisant : http://[adresse-ip-de-votre-ordinateur]:8080

## Compte par défaut

Un compte administrateur est configuré par défaut :
- Nom d'utilisateur : admin
- Mot de passe : admin

## Structure du projet

```
src/main/java/com/todoapp/
├── controller/       # Contrôleurs pour gérer les requêtes HTTP
├── model/            # Entités JPA
├── repository/       # Interfaces de repository Spring Data
├── security/         # Configuration de sécurité
└── service/          # Services métier

src/main/resources/
├── static/           # Ressources statiques (CSS, JS)
├── templates/        # Templates Thymeleaf
└── application.properties  # Configuration de l'application
```

## License

This project is open source and available under the [MIT License](LICENSE).