# API Postman

Base URL:

```text
http://localhost:8090
```

Headers communs pour les endpoints qui utilisent un utilisateur:

```http
X-User-Id: 1
```

Header pour les requetes avec body JSON:

```http
Content-Type: application/json
```

## Users

### Creer Un User

```http
POST http://localhost:8090/api/users
```

Headers:

```http
Content-Type: application/json
```

Body:

```json
{
  "email": "alice@myapps.com",
  "firstName": "Alice",
  "lastName": "Durand"
}
```

### Lister Les Users

```http
GET http://localhost:8090/api/users?page=0&size=20&sort=id,asc
```

### Lire Un User

```http
GET http://localhost:8090/api/users/1
```

### Modifier Un User

```http
PUT http://localhost:8090/api/users/1
```

Headers:

```http
Content-Type: application/json
```

Body:

```json
{
  "email": "jean@myapps.com",
  "firstName": "Jean",
  "lastName": "Dupont"
}
```

### Desactiver Un User

```http
DELETE http://localhost:8090/api/users/1
```

### Reactiver Un User

```http
PATCH http://localhost:8090/api/users/1/activate
```

## Dashboard

### Lire Le Dashboard

```http
GET http://localhost:8090/api/dashboard
```

Headers:

```http
X-User-Id: 1
```

## Notes

### Creer Une Note

```http
POST http://localhost:8090/api/notes
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "title": "Architecture",
  "content": "Monolithe modulaire avec modules metier isoles.",
  "tags": ["WORK"],
  "favorite": false,
  "archived": false
}
```

### Lister Les Notes

```http
GET http://localhost:8090/api/notes?page=0&size=10&sort=createdAt,desc
```

Headers:

```http
X-User-Id: 1
```

### Filtrer Les Notes

```http
GET http://localhost:8090/api/notes?q=architecture&page=0&size=10
```

Headers:

```http
X-User-Id: 1
```

### Lire Une Note

```http
GET http://localhost:8090/api/notes/1
```

Headers:

```http
X-User-Id: 1
```

### Modifier Une Note

```http
PUT http://localhost:8090/api/notes/1
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "title": "Architecture cible",
  "content": "API REST, JPA, DTOs et MapStruct.",
  "tags": ["WORK", "IDEA"],
  "favorite": true,
  "archived": false
}
```

### Mettre Une Note En Favori

```http
PATCH http://localhost:8090/api/notes/1/favorite
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "enabled": true
}
```

### Retirer Une Note Des Favoris

```http
PATCH http://localhost:8090/api/notes/1/favorite
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "enabled": false
}
```

### Archiver Une Note

```http
PATCH http://localhost:8090/api/notes/1/archive
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "enabled": true
}
```

### Desarchiver Une Note

```http
PATCH http://localhost:8090/api/notes/1/archive
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "enabled": false
}
```

### Historique D'une Note

```http
GET http://localhost:8090/api/notes/1/history
```

Headers:

```http
X-User-Id: 1
```

### Supprimer Une Note

```http
DELETE http://localhost:8090/api/notes/1
```

Headers:

```http
X-User-Id: 1
```

## Tasks

### Creer Une Task

```http
POST http://localhost:8090/api/tasks
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "title": "Preparer MVP",
  "description": "Finaliser API backend",
  "status": "TODO",
  "priority": "HIGH",
  "dueDate": "2026-06-01T12:00:00Z",
  "reminderAt": "2026-06-01T09:00:00Z",
  "recurrenceType": "NONE",
  "recurrenceInterval": null,
  "parentTaskId": null
}
```

### Lister Les Tasks

```http
GET http://localhost:8090/api/tasks?page=0&size=10&sort=dueDate,asc
```

Headers:

```http
X-User-Id: 1
```

### Filtrer Les Tasks

```http
GET http://localhost:8090/api/tasks?status=TODO&priority=HIGH&page=0&size=10
```

Headers:

```http
X-User-Id: 1
```

### Lire Les Stats Tasks

```http
GET http://localhost:8090/api/tasks/stats
```

Headers:

```http
X-User-Id: 1
```

### Lire Une Task

```http
GET http://localhost:8090/api/tasks/1
```

Headers:

```http
X-User-Id: 1
```

### Modifier Une Task

```http
PUT http://localhost:8090/api/tasks/1
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "title": "Preparer MVP",
  "description": "API validee",
  "status": "IN_PROGRESS",
  "priority": "HIGH",
  "dueDate": "2026-06-01T12:00:00Z",
  "reminderAt": "2026-06-01T09:00:00Z",
  "recurrenceType": "NONE",
  "recurrenceInterval": null,
  "parentTaskId": null
}
```

### Supprimer Une Task

```http
DELETE http://localhost:8090/api/tasks/1
```

Headers:

```http
X-User-Id: 1
```

## Budget Transactions

### Creer Une Transaction Revenu

```http
POST http://localhost:8090/api/budget/transactions
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "label": "Salaire",
  "amount": 2500.00,
  "category": "INCOME",
  "transactionDate": "2026-05-01T08:00:00Z"
}
```

### Creer Une Transaction Depense

```http
POST http://localhost:8090/api/budget/transactions
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "label": "Metro",
  "amount": 35.50,
  "category": "TRANSPORT",
  "transactionDate": "2026-05-02T08:00:00Z"
}
```

### Lister Les Transactions

```http
GET http://localhost:8090/api/budget/transactions?page=0&size=10&sort=transactionDate,desc
```

Headers:

```http
X-User-Id: 1
```

### Filtrer Les Transactions

```http
GET http://localhost:8090/api/budget/transactions?category=TRANSPORT&dateFrom=2026-05-01T00:00:00Z&dateTo=2026-05-31T23:59:59Z&page=0&size=10
```

Headers:

```http
X-User-Id: 1
```

### Lire Une Transaction

```http
GET http://localhost:8090/api/budget/transactions/1
```

Headers:

```http
X-User-Id: 1
```

### Modifier Une Transaction

```http
PUT http://localhost:8090/api/budget/transactions/1
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "label": "Salaire mensuel",
  "amount": 2500.00,
  "category": "INCOME",
  "transactionDate": "2026-05-01T08:00:00Z"
}
```

### Supprimer Une Transaction

```http
DELETE http://localhost:8090/api/budget/transactions/1
```

Headers:

```http
X-User-Id: 1
```

### Lire Le Resume Budget

```http
GET http://localhost:8090/api/budget/summary
```

Headers:

```http
X-User-Id: 1
```

### Lire Le Resume Budget Filtre

```http
GET http://localhost:8090/api/budget/summary?dateFrom=2026-05-01T00:00:00Z&dateTo=2026-05-31T23:59:59Z
```

Headers:

```http
X-User-Id: 1
```

### Exporter Les Transactions En CSV

```http
GET http://localhost:8090/api/budget/transactions/export.csv
```

Headers:

```http
X-User-Id: 1
```

## Monthly Budgets

### Creer Ou Modifier Un Budget Mensuel

```http
POST http://localhost:8090/api/budget/monthly-budgets
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "category": "FOOD",
  "month": "2026-05",
  "plannedAmount": 400.00
}
```

### Lister Les Budgets Mensuels

```http
GET http://localhost:8090/api/budget/monthly-budgets?month=2026-05
```

Headers:

```http
X-User-Id: 1
```

### Comparer Prevu Et Reel

```http
GET http://localhost:8090/api/budget/monthly-budgets/comparison?month=2026-05
```

Headers:

```http
X-User-Id: 1
```

## Recurring Transactions

### Creer Une Transaction Recurrente

```http
POST http://localhost:8090/api/budget/recurring-transactions
```

Headers:

```http
X-User-Id: 1
Content-Type: application/json
```

Body:

```json
{
  "label": "Loyer",
  "amount": 780.00,
  "category": "HOUSING",
  "recurrenceType": "MONTHLY",
  "nextRunDate": "2026-06-01T08:00:00Z",
  "active": true
}
```

### Lister Les Transactions Recurrentes

```http
GET http://localhost:8090/api/budget/recurring-transactions
```

Headers:

```http
X-User-Id: 1
```
