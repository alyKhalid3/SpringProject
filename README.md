# Library API (01-library)

مشروع **week-06 / 01-library**: سيستم مكتبة كلية فيه مؤلفين وكتب وأعضاء واستلافات.

- Spring Boot 4.1.2
- Java 21
- PostgreSQL
- Spring Data JPA + Bean Validation
- `spring.jpa.hibernate.ddl-auto=validate` (مفيش أي create/update للجداول من Hibernate)

## Database setup

الداتابيز جاهزة ومطابقة للـ schema اللي في الريبو الأصلي. لو هتجهزها من الأول:

```sql
CREATE USER library WITH PASSWORD 'library';
CREATE DATABASE library OWNER library;
```

بعدين شغّل `db/schema.sql` جوّه الداتابيز (نفس `schema.sql` بتاع `01-library`):

```powershell
psql -U library -d library -f db/schema.sql
```

الإعدادات في `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library
spring.datasource.username=library
spring.datasource.password=library

spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
```

## Run

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-25'   # Java 21+
.\mvnw.cmd spring-boot:run
```

التطبيق بيقوم على `http://localhost:8080`. لو الـ mapping غلط، Hibernate بيرمي
`Schema-validation: missing column ...` والتطبيق مش هيقوم.

## Mapping

| Table | Entity | Columns / relations |
| --- | --- | --- |
| `authors` | `Author` | `id`, `name`, `country` |
| `books` | `Book` | `id`, `title`, `isbn`, `published_year`, `copies`, `@ManyToOne author` (`author_id`) |
| `members` | `Member` | `id`, `name`, `email`, `joined_on` |
| `loans` | `Loan` | `id`, `@ManyToOne book` (`book_id`), `@ManyToOne member` (`member_id`), `borrowed_on`, `due_on`, `returned` |

كل الطبقات في `com.library`: `model` / `repository` / `service` / `web` / `web.dto` / `exception`.

## Endpoints

| Method | Path | Success | Notes |
| --- | --- | --- | --- |
| GET | `/api/authors` | 200 | list of `AuthorDto` |
| GET | `/api/authors/{id}` | 200 | 404 if missing |
| POST | `/api/authors` | 201 + `Location` | `name` required, `country` max 60 |
| PUT | `/api/authors/{id}` | 200 | 404 if missing |
| DELETE | `/api/authors/{id}` | 204 | 409 if the author still has books |
| GET | `/api/authors/{id}/books` | 200 | 404 if author missing |
| GET | `/api/books` | 200 | list of `BookDto` (`authorId`, `authorName`) |
| GET | `/api/books/{id}` | 200 | 404 if missing |
| POST | `/api/books` | 201 + `Location` | `authorId` must exist (404) |
| PUT | `/api/books/{id}` | 200 | 404 if missing/book's author missing |
| DELETE | `/api/books/{id}` | 204 | 409 if the book has loans |
| GET | `/api/members` | 200 | list of `MemberDto` |
| GET | `/api/members/{id}` | 200 | 404 if missing |
| POST | `/api/members` | 201 + `Location` | `joinedOn` optional (defaults to today) |
| PUT | `/api/members/{id}` | 200 | 404 if missing |
| DELETE | `/api/members/{id}` | 204 | 409 if the member has loans |
| GET | `/api/members/{id}/loans` | 200 | 404 if member missing |
| GET | `/api/loans` | 200 | list of `LoanDto` |
| GET | `/api/loans/{id}` | 200 | 404 if missing |
| POST | `/api/loans` | 201 + `Location` | body `{ bookId, memberId }` only |
| DELETE | `/api/loans/{id}` | 204 | 404 if missing |
| PUT | `/api/loans/{id}/return` | 200 | marks the loan returned, 404 if missing |

`borrowedOn` = today and `dueOn` = today + 14 days are computed by the service, not
taken from the client. Loan POST returns 409 when the member already has an active
loan for the same book (rule 3) or when all copies are out (rule 2).

## Validation

- `Author.name`, `Book.title`, `Book.isbn`, `Member.name`: required (`@NotBlank`).
- `Book.publishedYear`: 1450..2100; `Book.copies`: at least 1; `authorId`: required.
- `Member.email`: `@NotBlank` + `@Email`.
- Any validation failure: **400** with a `fields` map (`field -> message`).

## Error format

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "a book with the isbn '9780385264662' already exists",
  "fields": null,
  "timestamp": "2026-12-18T22:20:00"
}
```

| Status | Meaning |
| --- | --- |
| 400 | invalid request body / fields / path id type |
| 404 | entity id or referenced foreign id not found |
| 409 | business rule violation or deleting a referenced row |
| 500 | unexpected server error |

## Business rules (all 409)

1. Duplicate `isbn` on create/update -> `a book with the isbn '...' already exists`.
2. All copies out (`countByBookIdAndReturnedFalse(bookId) >= copies`) -> loan rejected.
3. Same member borrows the same book while a loan is still active -> rejected.
4. Returning a loan that is already returned -> rejected.
5. Deleting an author with books, a book with loans, or a member with loans -> rejected
   with a clear message instead of a database 500.

## Postman

Import `postman/01-library.postman_collection.json` directly in Postman
(**File -> Import**). `baseUrl` defaults to `http://localhost:8080`; change the
collection variable if your port is different.

The collection captures created ids automatically (`authorId`, `bookId`,
`memberAId`, `loanId`, ...), so no manual editing is needed. Open it and run the
folders top-to-bottom, or use the **Collection Runner** against a freshly seeded
database. It contains 73 requests and 113 assertions covering CRUD, validation,
404s, all four business rules, delete conflicts and 405/unknown paths.

## .http collection

`library.http` contains the same endpoints and error cases for IntelliJ HTTP
Client or VS Code REST Client. Run it top-to-bottom against a freshly seeded
database.
