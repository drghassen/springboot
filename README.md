# MyApps Hub

Backend Spring Boot 3.4.x pour un monolithe modulaire hébergeant plusieurs mini-applications métier : utilisateurs, notes, tâches et budget.

Le MVP n'intègre volontairement ni Spring Security, ni JWT. Les endpoints métier utilisent le header `X-User-Id` pour identifier l'utilisateur courant.

## Prérequis

- Java 21
- Maven 3.9+
- PostgreSQL 15+

## Configuration PostgreSQL

Option recommandee en local :

```bash
docker compose up -d postgres
```

Cette commande demarre PostgreSQL sur `localhost:5432` avec :

- database : `myapps_hub`
- username : `myapps`
- password : `myapps`

Option manuelle, si PostgreSQL est deja installe localement :

```sql
create database myapps_hub;
create user myapps with password 'myapps';
grant all privileges on database myapps_hub to myapps;
```

Option WSL/Ubuntu sans Docker :

```bash
sudo apt update
sudo apt install -y postgresql postgresql-contrib
sudo service postgresql start
sudo -u postgres psql
```

Puis dans `psql` :

```sql
create user myapps with password 'myapps';
create database myapps_hub owner myapps;
\q
```

Verifier que PostgreSQL ecoute :

```bash
pg_isready -h localhost -p 5432 -U myapps -d myapps_hub
```

Si tu lances Maven depuis WSL avec Docker Desktop et que `localhost:5432`
refuse la connexion alors que `docker compose ps` indique PostgreSQL `healthy`,
utilise l'adresse passerelle WSL exposee par Docker Desktop :

```bash
export DB_URL="jdbc:postgresql://$(ip route | awk '/default/ {print $3; exit}'):5432/myapps_hub"
export DB_USERNAME=myapps
export DB_PASSWORD=myapps
mvn spring-boot:run
```

Le profil `prod` lit les variables d'environnement :

```bash
export DB_URL=jdbc:postgresql://localhost:5432/myapps_hub
export DB_USERNAME=myapps
export DB_PASSWORD=myapps
```

## Lancer l'application

```bash
docker compose up -d postgres
mvn spring-boot:run
```

Interface web :

```text
http://localhost:8090/
```

L'interface est servie par Spring Boot depuis `src/main/resources/static` et consomme les endpoints REST existants. Le champ `X-User-Id` en haut de page controle le contexte utilisateur utilise pour Notes, Tasks et Budget.

Si le port `8090` est deja utilise :

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8091
```

## Migrations

Le schema est gere par Flyway dans `src/main/resources/db/migration`.

- `spring.jpa.hibernate.ddl-auto=validate`
- migration initiale : `V1__init_schema.sql`
- le profil `dev` active `spring.flyway.baseline-on-migrate=true` pour accepter une base locale deja creee avant l'introduction de Flyway

En production, ne modifie pas le schema avec Hibernate. Ajoute une migration Flyway versionnee.

Le profil actif par défaut est `dev`. Au démarrage en `dev` et `test`, un seed idempotent insere des donnees de demonstration.

Utilisateurs :

- `1` : Jean Dupont, `jean@myapps.com`
- `2` : Marie Martin, `marie@myapps.com`

Donnees fake :

- notes pour Jean et Marie
- tasks avec status `TODO`, `IN_PROGRESS`, `DONE`
- transactions budget avec categories `INCOME`, `HOUSING`, `FOOD`, `TRANSPORT`, `ENTERTAINMENT`, `OTHER`

Le seed ne duplique pas les lignes quand l'application redemarre. Si la base existait deja et que tu veux repartir de zero en dev, vide les tables ou recrée la base `myapps_hub`.

## Tests

```bash
mvn test
```

Les tests standards utilisent H2 en mémoire via le profil `test`, avec migration Flyway puis validation JPA.

Tests REST avec PostgreSQL reel via Testcontainers :

```bash
mvn -Pit verify
```

Ces tests demandent Docker. Si Docker n'est pas disponible, Testcontainers les desactive proprement.

## Endpoints

### Dashboard

```bash
curl -H "X-User-Id: 1" http://localhost:8090/api/dashboard
```

Retourne l'utilisateur courant, le nombre de notes, le nombre de tasks ouvertes et la balance budget.

### Users

Créer ou récupérer un utilisateur existant par email :

```bash
curl -X POST http://localhost:8090/api/users \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@myapps.com","firstName":"Alice","lastName":"Durand"}'
```

Lister les utilisateurs :

```bash
curl "http://localhost:8090/api/users?page=0&size=20&sort=id,asc"
```

Lire, modifier, desactiver et reactiver :

```bash
curl http://localhost:8090/api/users/1

curl -X PUT http://localhost:8090/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"email":"jean@myapps.com","firstName":"Jean","lastName":"Dupont"}'

curl -X DELETE http://localhost:8090/api/users/1

curl -X PATCH http://localhost:8090/api/users/1/activate
```

La route `DELETE /api/users/{id}` effectue une desactivation logique :
`active=false` et `deactivatedAt` renseigne. Les donnees rattachees au user
restent conservees pour garder la tracabilite.

La route `PATCH /api/users/{id}/activate` reactive le user :
`active=true` et `deactivatedAt=null`.

### Notes

```bash
curl -X POST http://localhost:8090/api/notes \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"title":"Architecture","content":"Monolithe modulaire avec modules métier isolés."}'

curl -H "X-User-Id: 1" "http://localhost:8090/api/notes?page=0&size=10&sort=createdAt,desc"

curl -H "X-User-Id: 1" "http://localhost:8090/api/notes?q=architecture&page=0&size=10"

curl -H "X-User-Id: 1" http://localhost:8090/api/notes/100

curl -X PUT http://localhost:8090/api/notes/100 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"title":"Architecture cible","content":"API REST, JPA, DTOs et MapStruct."}'

curl -X DELETE -H "X-User-Id: 1" http://localhost:8090/api/notes/100
```

### Tasks

```bash
curl -X POST http://localhost:8090/api/tasks \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"title":"Préparer MVP","description":"Finaliser API backend","status":"TODO","priority":"HIGH","dueDate":"2026-06-01T12:00:00Z"}'

curl -H "X-User-Id: 1" "http://localhost:8090/api/tasks?page=0&size=10&sort=dueDate,asc"

curl -H "X-User-Id: 1" "http://localhost:8090/api/tasks?status=TODO&priority=HIGH&page=0&size=10"

curl -H "X-User-Id: 1" http://localhost:8090/api/tasks/100

curl -X PUT http://localhost:8090/api/tasks/100 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"title":"Préparer MVP","description":"API validée","status":"IN_PROGRESS","priority":"HIGH","dueDate":"2026-06-01T12:00:00Z"}'

curl -X DELETE -H "X-User-Id: 1" http://localhost:8090/api/tasks/100
```

### Budget

```bash
curl -X POST http://localhost:8090/api/budget/transactions \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"label":"Salaire","amount":2500.00,"category":"INCOME","transactionDate":"2026-05-01T08:00:00Z"}'

curl -X POST http://localhost:8090/api/budget/transactions \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"label":"Metro","amount":35.50,"category":"TRANSPORT","transactionDate":"2026-05-02T08:00:00Z"}'

curl -H "X-User-Id: 1" "http://localhost:8090/api/budget/transactions?page=0&size=10&sort=transactionDate,desc"

curl -H "X-User-Id: 1" "http://localhost:8090/api/budget/transactions?category=TRANSPORT&dateFrom=2026-05-01T00:00:00Z&dateTo=2026-05-31T23:59:59Z&page=0&size=10"

curl -H "X-User-Id: 1" http://localhost:8090/api/budget/transactions/100

curl -H "X-User-Id: 1" http://localhost:8090/api/budget/summary

curl -H "X-User-Id: 1" "http://localhost:8090/api/budget/summary?dateFrom=2026-05-01T00:00:00Z&dateTo=2026-05-31T23:59:59Z"

curl -X PUT http://localhost:8090/api/budget/transactions/100 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 1" \
  -d '{"label":"Salaire mensuel","amount":2500.00,"category":"INCOME","transactionDate":"2026-05-01T08:00:00Z"}'

curl -X DELETE -H "X-User-Id: 1" http://localhost:8090/api/budget/transactions/100
```

## Schéma de base de données

```text
users
- id bigint primary key
- email varchar(255) not null unique
- first_name varchar(100) not null
- last_name varchar(100) not null
- created_at timestamp with time zone not null
- updated_at timestamp with time zone not null

notes
- id bigint primary key
- user_id bigint not null references users(id)
- title varchar(150) not null
- content varchar(5000) not null
- created_at timestamp with time zone not null
- updated_at timestamp with time zone not null

tasks
- id bigint primary key
- user_id bigint not null references users(id)
- title varchar(150) not null
- description varchar(2000)
- status varchar(20) not null -- TODO, IN_PROGRESS, DONE
- priority varchar(20) not null -- LOW, MEDIUM, HIGH
- due_date timestamp with time zone
- created_at timestamp with time zone not null
- updated_at timestamp with time zone not null

transactions
- id bigint primary key
- user_id bigint not null references users(id)
- label varchar(150) not null
- amount numeric(14,2) not null
- category varchar(30) not null -- FOOD, TRANSPORT, HOUSING, ENTERTAINMENT, INCOME, OTHER
- transaction_date timestamp with time zone not null
- created_at timestamp with time zone not null
```

## Architecture

- `controller` : API REST JSON, validation `@Valid`, extraction du header `X-User-Id`.
- `service` : règles métier, transactions, idempotence des créations, contrôle de propriété par utilisateur.
- `repository` : accès JPA uniquement.
- `mapper` : conversion DTO/entity via MapStruct.
- `shared` : réponses API, exceptions et gestion globale des erreurs.
- `dashboard` : agrégation read-only des indicateurs utilisateur.
