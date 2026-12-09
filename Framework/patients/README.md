# QR codes patients

## Architecture étudiée

- `PatientController` et `FrontServlet` fournissent les pages et les contrôles de rôle du framework Java.
- `Framework/patients/api/index.php` gère l'API JSON des comptes et des patients. La création patient est transactionnelle et récupère l'identifiant dans `patients`.
- `Framework/patients/db.sql` est le schéma initial. La migration `migrations/001_qr_codes.sql` ajoute la table QR à une installation existante sans supprimer ni modifier ses données.
- `api/router.php` distribue séparément les routes `/qr/...` vers `qr-api/index.php` ; cette API partage le connecteur PDO de `shared/database.php`.

## Installation

Installer les dépendances PHP (PHP 8.1+, extensions PDO MySQL et GD, Composer) :

```bash
composer install --working-dir=Framework/patients
```

Pour une nouvelle base, exécuter `db.sql`, puis `donnees.sql`. Pour une base déjà installée, exécuter uniquement `migrations/001_qr_codes.sql`.

L'URL QR doit être joignable par le téléphone. Elle ne comporte pas d'adresse codée dans le code ; configurez-la au lancement de l'API. Exemple à adapter à l'adresse IP réelle du serveur :

```bash
PATIENTS_QR_BASE_URL='http://192.168.1.15:8000/qr/patient' ./Test/demarerApi.sh
```

Le script démarre PHP sur toutes les interfaces du port 8000. Remplacez l'adresse d'exemple, gardez le terminal ouvert et assurez-vous que le pare-feu autorise l'accès depuis le téléphone. Avec Apache, configurez par exemple `http://192.168.1.15/patients/api/qr/patient` et déployez `api/`, `qr-api/`, `shared/` et `vendor/` en conservant leur structure.

Le script de développement utilise `root`, un mot de passe MySQL vide, la base `gestion_patient` et la clé `patients-local`. Pour Apache ou un autre environnement, configurer `PATIENTS_DB_DSN`, `PATIENTS_DB_USER`, `PATIENTS_DB_PASSWORD` et `PATIENTS_API_KEY` côté PHP ; le processus Java doit utiliser la même `PATIENTS_API_KEY`. Ne pas conserver la clé de développement sur un serveur exposé.

La génération enregistre les PNG dans `Framework/patients/SDN/` par défaut. `PATIENTS_QR_DIR` permet de configurer un autre emplacement accessible en écriture au processus PHP. La table contient un chemin relatif comme `SDN/patient_9.png`.

Les patients déjà présents avant l'installation n'ont pas de QR. Après la migration, générer les QR manquants une seule fois :

```bash
PATIENTS_QR_BASE_URL='http://192.168.1.15:8000/qr/patient' php Framework/patients/generer_qr_existants.php
```

Cette commande ignore les patients qui possèdent déjà une ligne QR et ne régénère pas leurs images.

## Sécurité et routes

`GET /qr/patient/{id}` est public et affiche une fiche HTML avec les informations personnelles et médicales du patient. Une requête avec `Accept: application/json` retourne aussi ces données au format JSON. Toute personne qui scanne le code ou connaît/devine l'ID peut consulter ces informations ; ne pas exposer cette route sur Internet avec de vraies données patients sans ajouter une protection d'accès adaptée.

`GET /qr/internal/image/{id}` est réservé à l'appel du serveur Java : clé de service et rôle médecin validés. Le Java récupère cette image et l'affiche en base64 sur `/patient?id=...`.

La page médecin `/patient?id=...` montre les données personnelles et le QR. La gestion médicale déjà existante reste sur `/patient/medical?id=...` et n'est pas affichée dans le détail personnel.
