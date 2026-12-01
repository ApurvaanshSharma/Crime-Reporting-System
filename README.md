# Crime Reporting System

A Java Swing desktop application where citizens file crime reports and police officers review them.
It was built as a 2025 object-oriented programming project and later hardened after a security review.

## Features

- Account registration and login backed by MySQL
- Citizens submit reports (title, description, date) and see only their own reports
- Police officers see every report
- Reports are saved to a local file on a background thread (`threads/ReportSaver`)

## Security design

| Concern | How it is handled |
|---|---|
| Database credentials | Read from environment variables (`CRS_DB_USER`, `CRS_DB_PASSWORD`, optional `CRS_DB_URL`). Nothing is hardcoded. |
| Password storage | Salted PBKDF2-HMAC-SHA256 (600,000 iterations, JDK only), verified in constant time (`Util/PasswordHasher.java`) |
| SQL injection | All queries use `PreparedStatement` |
| Privilege escalation | Self-registration always creates a **Citizen**. Police accounts are promoted by a database administrator. |
| Report access control | Enforced in `CrimeSystem` by unique **username**, not display name |
| Report file integrity | Every field is URL-encoded, so `;` or line breaks in user input cannot split or forge records |
| Least privilege | `schema.sql` creates an app account with only `SELECT, INSERT` on `users` |

### Known limitations

- Reports are stored in a local plaintext file (`reports.txt`), not the database, and are not encrypted at rest.
- There is no login rate limiting or account lockout.
- This is a single-machine desktop app. Anyone with access to the machine's files can read `reports.txt`.

## Project structure

```
CrimeSystemManagement/
├── schema.sql               MySQL schema + least-privilege app user
└── src/
    ├── Main.java            Entry point (checks DB, launches GUI)
    ├── Util/                DatabaseUtil (env-based config), PasswordHasher
    ├── dao/Userdao.java     Login and registration queries
    ├── gui/                 Swing panels (login, register, report, view)
    ├── model/               Person, Citizen, PoliceOfficer, CrimeReport
    ├── system/CrimeSystem   Report storage and access control
    └── threads/ReportSaver  Asynchronous report persistence
```

## Setup

**Requirements:** JDK 11+, MySQL 8, and [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (`mysql-connector-j-*.jar`).

1. Create the database and app account. Edit the placeholder password in `schema.sql` first, then run:
   ```bash
   mysql -u root -p < CrimeSystemManagement/schema.sql
   ```
2. Set the connection variables.

   PowerShell:
   ```powershell
   $env:CRS_DB_USER = "crs_app"
   $env:CRS_DB_PASSWORD = "<the password you set>"
   ```
   bash:
   ```bash
   export CRS_DB_USER=crs_app
   export CRS_DB_PASSWORD='<the password you set>'
   ```
3. Compile and run from `CrimeSystemManagement/` (use `;` instead of `:` in the classpath on Windows):
   ```bash
   javac -d out $(find src -name "*.java")
   java -cp "out:path/to/mysql-connector-j.jar" Main
   ```
   Or open the folder in IntelliJ IDEA, add the Connector/J jar as a library, set the two environment variables in the run configuration, and run `Main`.

## Creating a police account

Register through the app, then promote the account as a database administrator:

```sql
UPDATE crime_system.users SET role = 'Police' WHERE username = 'officer_username';
```

## Author

Apurvaansh Sharma
