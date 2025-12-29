# Training Center Management System

Système de gestion optimisée d'un centre de formation avec génération automatique de planning.

## 📋 Description

Application web complète pour gérer les formations, formateurs, étudiants, salles et matériel d'un centre de formation. Le système génère automatiquement un planning hebdomadaire optimisé en utilisant des algorithmes heuristiques (greedy + tabu search) pour maximiser l'utilisation des ressources et minimiser les conflits.

## 🎯 Fonctionnalités

### Gestion des Entités
- ✅ Ajout, modification et suppression des formateurs
- ✅ Gestion des étudiants
- ✅ Gestion des salles avec capacité
- ✅ Gestion du matériel avec quantités

### Gestion des Contraintes
- ✅ Disponibilité des formateurs
- ✅ Compatibilité des étudiants (groupes)
- ✅ Créneaux fixes indisponibles
- ✅ Capacité des salles
- ✅ Disponibilité du matériel

### Planification Automatique
- ✅ Génération automatique du planning hebdomadaire
- ✅ Algorithme d'optimisation (greedy + tabu search)
- ✅ Détection des conflits (salles, formateurs, étudiants, matériel)
- ✅ Affichage interactif du planning

### Statistiques
- 📊 Utilisation des salles
- 📊 Taux de satisfaction des préférences
- 📊 Nombre de conflits détectés

## 🛠️ Technologies

### Backend
- **Java 11+**
- **Maven** - Gestion de dépendances
- **Servlets** - API REST
- **MySQL** - Base de données
- **HikariCP** - Connection pooling
- **Gson** - Sérialisation JSON
- **SLF4J** - Logging

### Frontend
- **HTML5**
- **CSS3** (Design moderne avec variables CSS)
- **JavaScript** (Vanilla)

### Algorithmes
- **Greedy Heuristic** - Construction initiale du planning
- **Tabu Search** - Optimisation locale
- **Constraint Propagation** - Validation des contraintes

## 📦 Installation

### Prérequis
- Java JDK 11 ou supérieur
- Maven 3.6+
- MySQL 8.0+
- Serveur d'application (Tomcat 9+ recommandé)

### Étapes d'installation

1. **Cloner le projet**
```bash
cd C:\Users\Rabie\Desktop\project__java
```

2. **Créer la base de données**
```bash
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample_data.sql
```

3. **Configurer la connexion à la base de données**
Éditer `src/main/resources/config.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/training_center
db.username=root
db.password=votre_mot_de_passe
```

4. **Compiler le projet**
```bash
mvn clean package
```

5. **Déployer sur Tomcat**
- Copier le fichier `target/training-center.war` dans le dossier `webapps` de Tomcat
- Ou utiliser Maven Tomcat plugin:
```bash
mvn tomcat7:run
```

6. **Accéder à l'application**
```
http://localhost:8080/training-center
```

## 🚀 Utilisation

### Scénario 1 : Gestion des entités
1. Aller dans "Formateurs" et ajouter 3 formateurs
2. Aller dans "Étudiants" et ajouter 5 étudiants
3. Aller dans "Salles" et ajouter 2 salles
4. Aller dans "Matériel" et ajouter 3 types de matériel
5. Modifier la disponibilité d'un formateur
6. Supprimer un étudiant

### Scénario 2 : Gestion des contraintes
1. Définir les disponibilités des formateurs
2. Créer des groupes d'étudiants
3. Ajouter des créneaux indisponibles pour les salles
4. Le système détectera automatiquement les violations

### Scénario 3 : Planification automatique
1. Créer 10 sessions de formation
2. Aller dans "Planning"
3. Cliquer sur "Générer le planning"
4. Le système affiche le planning optimisé

### Scénario 4 : Détection des conflits
1. Affecter manuellement deux cours à la même salle au même créneau
2. Le système signale le conflit

## 📊 Architecture

### Structure du projet
```
project__java/
├── database/
│   ├── schema.sql          # Schéma de la base de données
│   └── sample_data.sql     # Données de test
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/trainingcenter/
│   │   │       ├── db/             # Connexion DB
│   │   │       ├── model/          # Entités
│   │   │       ├── dao/            # Accès aux données
│   │   │       ├── scheduling/     # Moteur de planification
│   │   │       ├── servlet/        # API REST
│   │   │       └── filter/         # Filtres HTTP
│   │   ├── resources/
│   │   │   └── config.properties
│   │   └── webapp/
│   │       ├── css/
│   │       ├── js/
│   │       ├── WEB-INF/
│   │       └── index.html
│   └── test/
└── pom.xml
```

### Algorithme d'optimisation

**Phase 1 : Construction Greedy**
- Trie les sessions par priorité (nombre d'étudiants)
- Assigne chaque session au meilleur créneau disponible
- Vérifie les contraintes dures

**Phase 2 : Optimisation Locale (Tabu Search)**
- Effectue des échanges de créneaux
- Maintient une liste tabu pour éviter les cycles
- Maximise le score global (préférences - conflits)

**Contraintes Dures**
- Disponibilité des formateurs
- Capacité des salles
- Disponibilité du matériel
- Pas de double réservation

**Contraintes Douces (Préférences)**
- Préférences horaires des formateurs
- Préférences des étudiants
- Utilisation optimale des salles

## 🧪 Tests

Les 7 scénarios de test sont décrits dans le document de spécifications et peuvent être exécutés via l'interface web.

## 📝 Livrables

- ✅ Code source complet (backend + frontend)
- ✅ Base de données MySQL avec schéma et données de test
- ✅ Documentation d'architecture (voir ARCHITECTURE.md)
- ✅ Documentation de l'algorithme d'optimisation (voir OPTIMIZATION.md)
- ⏳ Rapport collectif (à compléter par l'équipe)
- ⏳ Rapports individuels (à compléter par chaque membre)
- ⏳ Vidéo de démonstration (à enregistrer)

## 👥 Équipe

Projet développé dans le cadre du cours de gestion de centre de formation.

## 📄 Licence

Ce projet est développé à des fins éducatives.

## 🔧 Dépannage

### Erreur de connexion à la base de données
- Vérifier que MySQL est démarré
- Vérifier les identifiants dans `config.properties`
- Vérifier que la base de données `training_center` existe

### Erreur 404 sur les API
- Vérifier que l'application est bien déployée
- Vérifier l'URL de base dans `js/api.js`

### Le planning ne se génère pas
- Vérifier qu'il y a des sessions créées
- Vérifier les logs du serveur pour les erreurs
- Vérifier que les contraintes ne sont pas trop restrictives

## 📞 Support

Pour toute question ou problème, consulter la documentation ou contacter l'équipe de développement.
