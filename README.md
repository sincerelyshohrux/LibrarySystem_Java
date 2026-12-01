# Library System

SOC2030 Application Programming in Java — team project.
A distributed (client–server) application: Swing GUI + TCP socket server + SQLite database (JDBC).

## Team

| # | Name | Student ID | Role |
|---|---|---|---|
| 1 | Shohruxbek Maxamatjonov | U2510135 | Database and DAO, design patterns |
| 2 | Aslidin Xazratqulov | U2510142 | Server and networking, tests |
| 3 | Suxrob Muminov | U2510138 | Client and GUI windows |

## How to run

Requires Java 17 or newer. All libraries are in `lib/`.

```bash
./run-server.sh      # 1. start the server (port 5050)
./run-client.sh      # 2. start a client (run it several times for several clients)
./test.sh            # run the automated tests
```

In VS Code you can also use the "1. Server" and "2. Client" run configurations.

Test users:

| Login | Password | Role |
|---|---|---|
| admin | admin123 | ADMIN (can delete) |
| librarian | lib123 | LIBRARIAN |

The database is created in `data/library.db` on the first server start and filled with sample books, members and loans. Delete the `data/` folder to start again from a clean database.

## Features

- **GUI (Swing + FlatLaf):** login window, dashboard with statistics cards, a genre donut chart, a 7-day bar chart, top books and overdue loans. Pages for books, members and loans with search, add/edit/delete dialogs, status badges and avatars. Toast notifications and dark mode.
- **Database (SQLite + JDBC):** 4 tables (users, books, members, loans), PreparedStatement everywhere, JOIN queries, transactions with commit/rollback, aggregate statistics (COUNT, SUM, GROUP BY), SHA-256 password hashes.
- **Design patterns:** Singleton (`Database`), DAO (`BookDao`, `MemberDao`, `LoanDao`, `UserDao`, `StatsDao`), Factory (`RequestHandlerFactory`), Builder (`Book.Builder`), Observer (`DataChangeListener` + `ServerEvent`).
- **Network:** TCP sockets on port 5050, one thread per client, serialized Request/Response objects with a deserialization filter. When one client changes data, the server broadcasts an event and every other client updates in real time.

## Project structure

```
src/uz/inha/library/
  common/   model, net (Request/Response/ServerEvent), exception
  server/   ServerMain, LibraryServer, ClientHandler, db, dao, service, handler
  client/   ClientMain, net/ServerConnection, ui (windows, dialogs, charts, table model)
test/       LibraryTest — full check with a server and 2 clients
lib/        sqlite-jdbc, flatlaf
```
