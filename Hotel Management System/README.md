# Hotel Management — MySQL Edition

This replaces the old file-based (`ObjectOutputStream`) persistence with a real
MySQL database. All room, booking, and food-order data now lives in
MySQL instead of in memory / a serialized `backup` file.

## 1. Install prerequisites

- MySQL Server 8.0+
- JDK 8+
- A JDBC driver on your classpath. Any of these work:
  - **MariaDB Connector/J** (`mariadb-java-client.jar`) — understands `jdbc:mysql://` URLs too.
    On Debian/Ubuntu: `sudo apt-get install libmariadb-java` (jar lands at
    `/usr/share/java/mariadb-java-client.jar`)
  - or the official **MySQL Connector/J** (`mysql-connector-j-x.x.x.jar`) from
    https://dev.mysql.com/downloads/connector/j/ — if you use this, change
    `Class.forName("org.mariadb.jdbc.Driver")` in `DBConnection.java` to
    `Class.forName("com.mysql.cj.jdbc.Driver")`.

## 2. Create the database

```bash
mysql -u root -p < schema.sql
```

This creates the `hotel_management` database, two tables (`rooms`,
`food_orders`), and seeds 60 rooms (matching the original numbering):

| Room numbers | Type            |
|--------------|------------------|
| 1–10         | Luxury Double   |
| 11–30        | Deluxe Double   |
| 31–40        | Luxury Single   |
| 41–60        | Deluxe Single   |

## 3. Create a database user (recommended over using root)

```sql
CREATE USER 'hotel_app'@'localhost' IDENTIFIED WITH mysql_native_password BY 'HotelApp@123';
GRANT ALL PRIVILEGES ON hotel_management.* TO 'hotel_app'@'localhost';
FLUSH PRIVILEGES;
```

> **Note:** MySQL 8's default `caching_sha2_password` auth plugin needs an
> RSA key exchange that some JDBC drivers can't do out of the box. Using
> `mysql_native_password` for this app user avoids that entirely. (Alternatively,
> add `serverRsaPublicKeyFile=...` / `allowPublicKeyRetrieval=true` to the JDBC URL
> if you'd rather keep `caching_sha2_password`.)

Update the credentials in `DBConnection.java` (or set the `JDBC_URL`,
`JDBC_USER`, `JDBC_PASSWORD` environment variables) to match whatever
user/password you actually created.

## 4. Compile and run

```bash
javac -cp /usr/share/java/mariadb-java-client.jar *.java
java -cp .:/usr/share/java/mariadb-java-client.jar Main
```

(On Windows, use `;` instead of `:` in the classpath.)

## What changed vs. the file-based version

- **`DBConnection.java`** *(new)* — opens a JDBC connection to MySQL.
- **`schema.sql`** *(new)* — creates the database/tables and seeds 60 rooms.
- **`Hotel.java`** — every method (`bookroom`, `availability`, `bill`,
  `deallocate`, `order`, ...) now runs SQL against the `rooms` and
  `food_orders` tables instead of touching in-memory arrays.
- **`Main.java`** — no longer reads/writes a serialized `backup` file on
  startup/exit (MySQL *is* the persistent store now), and reuses a single
  shared `Scanner` (see bug note below).
- **`holder.java`, `Singleroom.java`, `Doubleroom.java`, `write.java`** —
  removed. Their job (representing/persisting room + guest data) is now
  done by the `rooms` table itself.
- **`Food.java`** — repurposed into a small helper with the menu prices,
  used when inserting/printing food orders instead of an in-memory list
  attached to a room object.

## Bug fixed along the way

The original code created **two separate `Scanner` objects** on
`System.in` (one in `Hotel`, one in `Main`). Two scanners reading the same
underlying stream can silently drop input — it happened to work when
typing interactively but broke immediately under any piped/scripted
input. `Main` now reuses `Hotel.sc` instead of creating its own.
