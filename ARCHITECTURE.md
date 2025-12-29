# Architecture Technique - Système de Gestion de Centre de Formation

## Vue d'ensemble

Le système est construit selon une architecture 3-tiers classique :

1. **Couche Présentation** : Interface web (HTML/CSS/JavaScript)
2. **Couche Métier** : Servlets Java + Moteur de planification
3. **Couche Données** : MySQL avec DAOs

## Schéma de Base de Données

### Tables Principales

#### Entités de Base
- `trainers` : Formateurs avec spécialisation
- `students` : Étudiants avec date d'inscription
- `rooms` : Salles avec capacité et équipement
- `materials` : Matériel avec type et quantité

#### Sessions et Planning
- `training_sessions` : Sessions de formation
- `session_students` : Inscription des étudiants aux sessions
- `session_materials` : Matériel nécessaire par session
- `time_slots` : Créneaux horaires disponibles
- `weekly_schedule` : Planning hebdomadaire généré

#### Contraintes
- `trainer_availability` : Disponibilités des formateurs
- `unavailable_slots` : Créneaux indisponibles (maintenance, etc.)
- `student_groups` : Groupes d'étudiants
- `trainer_preferences` : Préférences horaires des formateurs
- `student_preferences` : Préférences des étudiants

#### Gestion
- `schedule_conflicts` : Conflits détectés
- `statistics` : Cache de statistiques

### Relations Clés

```
trainers (1) ----< (N) training_sessions
students (N) ----< (N) training_sessions (via session_students)
rooms (1) ----< (N) training_sessions
materials (N) ----< (N) training_sessions (via session_materials)
training_sessions (1) ----< (N) weekly_schedule
time_slots (1) ----< (N) weekly_schedule
```

## Architecture Backend (Java)

### Packages

#### `com.trainingcenter.db`
- `DatabaseConnection` : Singleton avec HikariCP pour le pooling de connexions

#### `com.trainingcenter.model`
Entités POJO :
- `Trainer`, `Student`, `Room`, `Material`
- `TrainingSession`, `TimeSlot`, `ScheduleEntry`
- `Conflict`

#### `com.trainingcenter.dao`
Pattern DAO pour chaque entité :
- `TrainerDAO`, `StudentDAO`, `RoomDAO`, `MaterialDAO`
- `SessionDAO`, `TimeSlotDAO`, `ScheduleDAO`

Chaque DAO implémente :
- `create(entity)` : Insertion
- `getById(id)` : Récupération par ID
- `getAll()` : Liste complète
- `update(entity)` : Mise à jour
- `delete(id)` : Suppression

#### `com.trainingcenter.scheduling`

**`SchedulingEngine`** : Moteur principal
- `generateSchedule(week, year)` : Génère le planning
- `greedyInitialAssignment()` : Construction initiale
- `localSearchOptimization()` : Optimisation
- `evaluateSchedule()` : Fonction d'évaluation

**`ConflictDetector`** : Détection de conflits
- `detectRoomConflicts()` : Conflits de salles
- `detectTrainerConflicts()` : Conflits de formateurs
- `detectStudentConflicts()` : Conflits d'étudiants
- `detectMaterialConflicts()` : Conflits de matériel

**`ConstraintValidator`** : Validation de contraintes
- `isValid(entry, schedule)` : Validation globale
- `validateTrainerAvailability()` : Disponibilité formateur
- `validateRoomCapacity()` : Capacité salle
- `validateMaterialAvailability()` : Disponibilité matériel

#### `com.trainingcenter.servlet`
API REST avec servlets :
- `BaseServlet` : Classe de base avec utilitaires JSON
- `TrainerServlet` : CRUD formateurs
- `StudentServlet` : CRUD étudiants
- `RoomServlet` : CRUD salles
- `MaterialServlet` : CRUD matériel
- `SessionServlet` : CRUD sessions
- `ScheduleServlet` : Gestion du planning
- `StatisticsServlet` : Statistiques

#### `com.trainingcenter.filter`
- `CorsFilter` : Gestion CORS pour les requêtes cross-origin

## Architecture Frontend

### Structure
```
webapp/
├── index.html          # Page principale
├── css/
│   └── styles.css      # Design system complet
└── js/
    ├── api.js          # Couche API
    ├── utils.js        # Utilitaires
    └── app.js          # Logique application
```

### Design System (CSS)

**Variables CSS** :
- Couleurs (primary, secondary, accent, neutrals)
- Espacements (xs, sm, md, lg, xl, 2xl)
- Border radius (sm, md, lg, xl)
- Ombres (sm, md, lg, xl)
- Transitions

**Composants** :
- Sidebar navigation
- Cards
- Buttons (primary, secondary, success, danger)
- Tables
- Forms
- Modals
- Notifications
- Schedule grid

### JavaScript

**api.js** : Abstraction des appels API
```javascript
API.trainers.getAll()
API.schedule.generate(week, year)
```

**utils.js** : Fonctions utilitaires
- `showNotification()` : Notifications toast
- `showModal()` : Modales
- `confirm()` : Dialogues de confirmation
- `formatDate()`, `formatTime()` : Formatage

**app.js** : Logique principale
- Navigation entre pages
- Gestion CRUD des entités
- Affichage du planning
- Génération du planning

## Flux de Génération du Planning

```
1. Utilisateur clique "Générer le planning"
   ↓
2. Frontend : API.schedule.generate(week, year)
   ↓
3. ScheduleServlet reçoit la requête POST
   ↓
4. SchedulingEngine.generateSchedule()
   ↓
5. Phase 1 : greedyInitialAssignment()
   - Récupère toutes les sessions (SessionDAO)
   - Récupère tous les créneaux (TimeSlotDAO)
   - Pour chaque session :
     * Trouve le meilleur créneau disponible
     * Vérifie les contraintes (ConstraintValidator)
     * Calcule le score (préférences)
     * Assigne si valide
   ↓
6. Phase 2 : localSearchOptimization()
   - Effectue des swaps de créneaux
   - Maintient une liste tabu
   - Accepte si amélioration ou probabilité
   - Itère jusqu'à convergence
   ↓
7. Sauvegarde dans la BD (ScheduleDAO)
   ↓
8. Détection des conflits (ConflictDetector)
   ↓
9. Calcul des statistiques
   ↓
10. Retour JSON avec résultats
   ↓
11. Frontend affiche le planning dans la grille
```

## Sécurité

### Actuel
- Validation côté serveur dans les servlets
- PreparedStatements pour éviter les injections SQL
- CORS configuré

### À Améliorer (Production)
- Authentification (JWT ou sessions)
- Autorisation basée sur les rôles
- HTTPS obligatoire
- Validation plus stricte des entrées
- Rate limiting sur les API

## Performance

### Optimisations Actuelles
- HikariCP pour le pooling de connexions
- Index sur les colonnes fréquemment requêtées
- Chargement lazy des relations
- Cache de statistiques

### Optimisations Futures
- Cache Redis pour les données fréquentes
- Pagination des listes
- Compression des réponses JSON
- CDN pour les assets statiques

## Scalabilité

### Limitations Actuelles
- Serveur unique
- Base de données unique
- Pas de cache distribué

### Améliorations Possibles
- Load balancing (plusieurs instances Tomcat)
- Réplication MySQL (master-slave)
- Cache distribué (Redis)
- Microservices pour le moteur de planification

## Monitoring et Logs

### Actuel
- SLF4J pour les logs applicatifs
- Logs dans la console/fichiers

### À Ajouter
- Métriques (temps de réponse, taux d'erreur)
- Monitoring de la BD (connexions, requêtes lentes)
- Alertes sur les erreurs critiques
- Dashboard de monitoring (Grafana)

## Tests

### À Implémenter
- Tests unitaires (JUnit) pour les DAOs
- Tests d'intégration pour les servlets
- Tests de l'algorithme de planification
- Tests de charge (JMeter)
- Tests end-to-end (Selenium)

## Déploiement

### Environnements
1. **Développement** : Localhost avec Tomcat embarqué
2. **Test** : Serveur de test avec données de démo
3. **Production** : Serveur dédié avec sauvegardes

### Pipeline CI/CD (Recommandé)
```
Git Push → Jenkins/GitLab CI
  ↓
Build (Maven)
  ↓
Tests automatisés
  ↓
Build WAR
  ↓
Déploiement automatique
  ↓
Tests de fumée
  ↓
Notification
```

## Maintenance

### Sauvegardes
- Base de données : Quotidienne (mysqldump)
- Code source : Git
- Logs : Rotation hebdomadaire

### Mises à jour
- Dépendances Maven : Mensuel
- Base de données : Migrations versionnées (Flyway recommandé)
- Application : Déploiement sans interruption (blue-green)
