# Port Badge System - Port de Laâyoune

Système de gestion des badges d'accès sécurisés pour le **Port de Laâyoune**.

---

## Technologies utilisées

- Spring Boot 3.2.5
- Spring Web, Spring Data JPA, Spring Security
- MySQL/MariaDB (via Laragon)
- Lombok, Jakarta Validation
- JWT (jjwt 0.11.5) pour sécuriser les QR codes
- ZXing pour générer les QR codes
- OpenPDF pour générer les badges en PDF

---

## Installation avec Laragon

### 1. Installer Laragon
Télécharger et installer Laragon depuis [laragon.org](https://laragon.org).

### 2. Démarrer les services
- Ouvrir Laragon
- Cliquer **Start All** (Apache + MySQL)

### 3. Créer la base de données

Ouvrir **HeidiSQL** (inclus dans Laragon) ou phpMyAdmin, puis :

```sql
CREATE DATABASE IF NOT EXISTS port_badge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Ou via la console MySQL :
```bash
mysql -u root -e "CREATE DATABASE IF NOT EXISTS port_badge_db;"
```

La base peut aussi être créée automatiquement grâce à `createDatabaseIfNotExist=true` dans `application.properties`.

---

## Lancer le projet Spring Boot

```bash
cd port-badge-system
mvn clean install
mvn spring-boot:run
```

Le serveur démarre sur `http://localhost:8080`.

---

## Structure du projet

```
port-badge-system/
├── src/main/java/com/port/laayounebadge/
│   ├── controller/         # PersonnelController, BadgeController, VerificationController
│   ├── entity/             # Personnel, Badge
│   ├── enums/              # Zone, BadgeStatus
│   ├── repository/         # PersonnelRepository, BadgeRepository
│   ├── service/            # Tous les services métier
│   ├── dto/                # Request/Response DTOs
│   ├── exception/          # GlobalExceptionHandler, exceptions custom
│   ├── config/             # SecurityConfig, AppProperties
│   └── LaayouneBadgeApplication.java
├── src/main/resources/
│   └── application.properties
├── uploads/
│   ├── photos/             # Photos uploadées des personnels
│   └── qrcodes/            # Images QR code générées
└── pom.xml
```

---

## Endpoints disponibles

### Personnel

| Méthode | URL | Description |
|---------|-----|-------------|
| `POST` | `/api/personnels` | Ajouter un personnel (multipart) |
| `GET` | `/api/personnels` | Lister tous les personnels |
| `GET` | `/api/personnels/{id}` | Détails d'un personnel |
| `PUT` | `/api/personnels/{id}` | Modifier un personnel |
| `DELETE` | `/api/personnels/{id}` | Supprimer un personnel |
| `PATCH` | `/api/personnels/{id}/disable` | Désactiver un personnel |

### Badge

| Méthode | URL | Description |
|---------|-----|-------------|
| `POST` | `/api/badges/generate/{personnelId}` | Générer un badge |
| `GET` | `/api/badges/{id}` | Détails d'un badge |
| `GET` | `/api/badges/personnel/{personnelId}` | Badges d'un personnel |
| `GET` | `/api/badges/{id}/pdf` | Télécharger le badge en PDF |
| `PATCH` | `/api/badges/{id}/revoke` | Révoquer un badge |
| `PATCH` | `/api/badges/{id}/lost` | Marquer un badge comme perdu |

### Vérification

| Méthode | URL | Description |
|---------|-----|-------------|
| `POST` | `/api/verification/scan` | Scanner et vérifier un QR code |

---

## Tests Postman

### 1. Ajouter un personnel

**POST** `http://localhost:8080/api/personnels`

Type de corps : `form-data`

| Clé | Type | Valeur |
|-----|------|--------|
| `data` | Text (JSON) | `{"nomComplet":"Ahmed Benali","cin":"AB123456","fonction":"Technicien","zone":"B","numOrdre":"0045"}` |
| `photo` | File | _(sélectionner une image)_ |

### 2. Générer un badge

**POST** `http://localhost:8080/api/badges/generate/1`

Aucun corps nécessaire.

### 3. Télécharger le badge en PDF

**GET** `http://localhost:8080/api/badges/1/pdf`

Enregistrer le fichier retourné.

### 4. Vérifier un QR code

**POST** `http://localhost:8080/api/verification/scan`

Corps JSON :
```json
{
  "qrToken": "LE_TOKEN_JWT_ICI",
  "zoneControlee": "B"
}
```

Réponse si autorisé :
```json
{
  "valid": true,
  "message": "Accès autorisé",
  "nomComplet": "Ahmed Benali",
  "cin": "AB123456",
  "fonction": "Technicien",
  "zoneAutorisee": "B"
}
```

Réponse si refusé :
```json
{
  "valid": false,
  "message": "Badge invalide, expiré, modifié, révoqué ou zone non autorisée"
}
```

### 5. Désactiver un personnel

**PATCH** `http://localhost:8080/api/personnels/1/disable`

### 6. Révoquer un badge

**PATCH** `http://localhost:8080/api/badges/1/revoke`

---

## Sécurité du QR code

Le QR code contient un **token JWT signé** avec HMAC SHA-256.

Le token inclut :
- `badgeId`, `personnelId`
- `cin`, `nomComplet`, `zone`, `numOrdre`
- `dateCreation`, `dateExpiration`

Lors du scan, le système vérifie dans l'ordre :
1. Token présent et lisible
2. Signature valide (HMAC SHA-256)
3. Token non expiré
4. Badge existe en base
5. Badge status = ACTIVE
6. Personnel existe et est actif
7. CIN, nom, numOrdre, zone du token = ceux en base
8. Zone contrôlée = zone autorisée du badge

Toute modification du token (CIN, nom, zone...) invalide la signature et refuse l'accès.

---

## Configuration

Modifier `src/main/resources/application.properties` si nécessaire :

```properties
app.jwt.secret=CHANGE_ME_TO_A_LONG_SECRET_KEY_FOR_PORT_BADGE_SYSTEM_2024_LAAYOUNE
app.jwt.expiration-days=365
app.upload.photo-dir=uploads/photos
app.upload.qrcode-dir=uploads/qrcodes
```

---

## Notes importantes

- La **zone** n'est jamais visible sur le badge imprimé — elle est uniquement dans le token JWT du QR code.
- La photo sur le badge est affichée en **format carré** (comme une photo d'identité).
- Un personnel désactivé ne peut plus avoir de badge généré et ses badges existants sont refusés au scan.
- La révocation d'un ancien badge se fait automatiquement lors de la génération d'un nouveau badge.
