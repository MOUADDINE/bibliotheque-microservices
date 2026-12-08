# Bibliothèque : application en microservices

Mini-projet du module **Architecture orientée services et APIs** (Master DevOps et Cloud Computing).

Gestion d'une bibliothèque en 3 microservices : sécurité **OAuth2 / JWT (RS256)** et communication asynchrone par **Apache Kafka**.

## Architecture

```
                 auth-service :9000   (login, refresh, JWKS)
                        │  JWT signé RS256
        ┌───────────────┴───────────────┐
        ▼                               ▼
 livre-service :8091  ──────────►  emprunt-service :8082
   CRUD livres        bibliotheque.livres.v1    CRUD emprunts
   gère le stock  ◄──────────  bibliotheque.emprunts.v1   copie locale des livres
```

| Service | Port | Rôle | Base |
|---|---|---|---|
| auth-service | 9000 | Authentification, émission des JWT, publication de la clé publique (JWKS) | aucune (utilisateurs en mémoire) |
| livre-service | 8091 | CRUD des livres, gestion du stock, publie les événements `LIVRE_*` | H2 `livredb` |
| emprunt-service | 8082 | Emprunter et rendre, copie locale des livres, publie `EMPRUNT_*` | H2 `empruntdb` |

Aucun appel REST entre `livre-service` et `emprunt-service` : tout passe par Kafka.

## Technologies

Java 21, Spring Boot 3.3.5, Spring Security (OAuth2 Resource Server), Spring Data JPA, H2, Spring Kafka (KRaft, Kafka 3.9.1), Maven.

## Droits d'accès

| Action | USER | ADMIN |
|---|---|---|
| Consulter livres et catalogue | oui | oui |
| Créer, modifier, supprimer un livre | 403 | oui |
| Emprunter, rendre ses propres livres | oui | oui |
| Voir tous les emprunts | 403 | oui |
| Rendre l'emprunt d'un autre | 403 | oui |

Comptes de démonstration : `admin / admin123` (ADMIN, USER) et `user / user123` (USER).

## Topics Kafka

| Topic | Producteur | Consommateur | Événements |
|---|---|---|---|
| `bibliotheque.livres.v1` | livre-service | emprunt-service | `LIVRE_CREATED`, `LIVRE_UPDATED`, `LIVRE_DELETED` |
| `bibliotheque.emprunts.v1` | emprunt-service | livre-service | `EMPRUNT_CREATED`, `EMPRUNT_RETURNED` |

## Lancer le projet

1. **Générer les clés RSA** (elles ne sont pas publiées) : dans `auth-service`, exécuter `RsaKeyGenerator` avec le dossier de travail `auth-service`. Cela crée `keys/private.pem` et `keys/public.pem`.
2. **Démarrer Kafka** (KRaft) puis créer les topics :
   ```
   kafka-topics.bat --bootstrap-server localhost:9092 --create --topic bibliotheque.livres.v1 --partitions 1 --replication-factor 1
   kafka-topics.bat --bootstrap-server localhost:9092 --create --topic bibliotheque.emprunts.v1 --partitions 1 --replication-factor 1
   ```
3. Démarrer dans l'ordre : `auth-service`, `livre-service`, `emprunt-service`.

## API principales

| Méthode | URL | Accès |
|---|---|---|
| POST | `http://localhost:9000/api/auth/login` | public |
| POST | `http://localhost:9000/api/auth/refresh` | public |
| GET | `http://localhost:9000/.well-known/jwks.json` | public |
| GET / POST / PUT / DELETE | `http://localhost:8091/api/livres` | lecture : authentifié, écriture : ADMIN |
| GET | `http://localhost:8082/api/catalogue` | authentifié |
| POST | `http://localhost:8082/api/emprunts` | authentifié |
| POST | `http://localhost:8082/api/emprunts/{id}/retour` | propriétaire ou ADMIN |
| GET | `http://localhost:8082/api/emprunts/mes` | authentifié |
| GET | `http://localhost:8082/api/emprunts` | ADMIN |

Swagger : `/swagger-ui/index.html` sur les ports 8091 et 8082.

## Limites connues

- Bases H2 **en mémoire** : les données disparaissent à chaque redémarrage.
- Utilisateurs en mémoire, refresh tokens sans rotation ni révocation.
- Kafka en PLAINTEXT, un seul broker (poste local).
- Cohérence **éventuelle** : le stock affiché dans `emprunt-service` est mis à jour avec un léger délai.
- La clé privée RSA n'est pas versionnée.
