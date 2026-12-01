# Kutubxona tizimi (Library System)

SOC2030 Application Programming in Java — guruh loyihasi.
Distributed (client–server) dastur: Swing GUI + TCP socket server + SQLite (JDBC).

## Jamoa

| # | Ism-familiya | Student ID | Vazifasi |
|---|---|---|---|
| 1 |  |  | Baza va DAO |
| 2 |  |  | Server va tarmoq |
| 3 |  |  | Client tarmoq qismi va login |
| 4 |  |  | GUI oynalari |
| 5 |  |  | Design patterns, test, hisobot |

## Ishga tushirish (Mac terminal)

1. Server:  `./run-server.sh`
2. Client:  `./run-client.sh`  (har safar yangi oyna ochiladi)

VS Code'da: Run and Debug panelida avval **1. Server**, keyin **2. Client** ni tanlang.

Testlar:  `./test.sh`  (vaqtinchalik bazada ishlaydi, asosiy bazaga tegmaydi)

Test foydalanuvchilar:
- `admin` / `admin123` — hamma narsa, o'chirish ham
- `librarian` / `lib123` — o'chirishdan tashqari hammasi

Boshqa kompyuterdan ulanish: client'da "Server" maydoniga server Mac'ining IP manzilini yozing
(System Settings → Wi-Fi → Details → IP address). Ikkala kompyuter bitta Wi-Fi'da bo'lishi kerak.

## Baholash mezonlari bo'yicha

| Mezon | Qayerda |
|---|---|
| GUI (3) | `client/ui` — LoginFrame, MainFrame, 3 ta tab, dialoglar, FlatLaf, tungi rejim |
| DBMS (3) | `server/db`, `server/dao` — SQLite, 4 jadval, PreparedStatement, JOIN, tranzaksiya |
| Design patterns (2) | Singleton `Database`, DAO `Dao/BookDao...`, Factory `RequestHandlerFactory`, Builder `Book.Builder`, Observer `DataChangeListener` + `ServerEvent` |
| Network (2) | `server/LibraryServer`, `ClientHandler` (thread har client'ga), `client/net/ServerConnection` |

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
