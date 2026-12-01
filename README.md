# Kutubxona tizimi (Library System)

SOC2030 Application Programming in Java — guruh loyihasi.
Distributed (client–server) dastur: Swing GUI + TCP socket server + SQLite (JDBC).

## Jamoa

| # | Ism-familiya | Student ID | Vazifasi |
|---|---|---|---|
| 1 | Shohruxbek Maxamatjonov | U2510135 | Baza va DAO |
| 2 | Aslidin Xazratqulov | U2510142 | Server va tarmoq |
| 3 |  |  | Client tarmoq qismi va login |
| 4 |  |  | GUI oynalari |
| 5 |  |  | Design patterns, test, hisobot |

## Tuzilma

```
src/uz/inha/library/
  common/   model, net (Request/Response/ServerEvent), exception
  server/   ServerMain, LibraryServer, ClientHandler, db, dao, service, handler
  client/   ClientMain, net/ServerConnection, ui (oynalar, dialoglar, jadval modeli)
test/       LibraryTest — server + 2 client bilan to'liq tekshiruv
lib/        sqlite-jdbc, flatlaf
data/       library.db (server birinchi ishga tushganda yaratiladi)
```
