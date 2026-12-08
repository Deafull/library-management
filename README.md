# Library Management System

A Java console application for managing a library's books, members and loans,
backed by a relational database (SQLite). Built as a learning project to practice
object-oriented design, relational databases, data structures and unit testing.

## Features

- CRUD operations for books and members (JDBC + SQLite)
- Borrow and return books with business rules:
  - a book that is already on loan cannot be borrowed again
  - a member can have at most 3 active loans
  - a book can only be returned once
- Loans are handled in database transactions (commit / rollback), so a failed
  operation never leaves the data half-updated
- Custom hash map implementation used as an in-memory index to search books by title
- Unit tests with JUnit 5

## Tech stack

- Java 17+
- SQLite via JDBC (`sqlite-jdbc`)
- Maven
- JUnit 5

## Project structure

```
src/main/java/com/mycompany/library/management2/
├── Book, Member, Loan          # domain classes
├── BookDAO, MemberDAO, LoanDAO # data access (all SQL lives here)
├── LibraryService              # business rules and transactions
├── LibraryException            # custom exception for rule violations
├── CustomHashMap               # hash map built from scratch (separate chaining)
├── BookIndex                   # title search index using CustomHashMap
├── SearchBenchmark             # linear search vs hash map comparison
├── Database                    # connection and schema creation
└── LibraryManagement2          # demo entry point

src/test/java/...               # JUnit tests
```

The code is organized in layers: domain classes, DAOs that talk to the database,
and a service layer that holds the business rules.

## Database schema

Three tables: `books`, `members` and `loans`. `loans` references `books` and
`members` through foreign keys. The schema is created automatically on startup.

## Custom hash map

`CustomHashMap<K, V>` is implemented from scratch using separate chaining
(an array of linked lists). It resizes (doubles) when the load factor exceeds 0.75.

| Operation | Average | Worst case |
|-----------|---------|------------|
| get       | O(1)    | O(n)       |
| put       | O(1) amortized | O(n) |
| remove    | O(1)    | O(n)       |

The worst case happens if many keys collide in the same bucket. Resizing is O(n)
but happens rarely, so insertion is O(1) amortized.

## Search performance

I benchmarked the hash map index against a linear scan on 100,000 in-memory
books (200 searches, worst case for linear search):

| Strategy              | Time (200 searches) | Complexity               |
|-----------------------|---------------------|--------------------------|
| Linear search         | ~297 ms             | O(n)                     |
| Custom hash map index | ~0.26 ms            | O(1) average, O(n) worst |

This is a simple single-run benchmark (no JVM warm-up). Absolute numbers vary
by machine, but the difference in order of magnitude is consistent.

## How to run

1. Clone the repository and open it in an IDE with Maven support (e.g. NetBeans).
2. Run `LibraryManagement2` to see a demo of creating a loan, rejecting a
   duplicate loan and returning a book. This creates a local `library.db` file.
3. Run `SearchBenchmark` to reproduce the performance comparison.

## Tests

```
mvn test
```

11 tests cover the loan rules (borrow, double borrow, return, double return,
loan limit, unknown member) and the custom hash map (put/get, update, remove,
missing keys, resizing with 1,000 entries). Tests use a temporary database, so
they never touch real data.

## Limitations and next steps

- The entry point is a demo script, not an interactive menu.
- Possible improvements: interactive CLI, due dates and fines, a balanced
  search tree for prefix searches, JMH for more rigorous benchmarking.

## Author

Leandro Linares Guevara, Software Development student at Universidad Fidélitas.
