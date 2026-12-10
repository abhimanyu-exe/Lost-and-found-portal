# Build and run UniFind

## Requirements

- JDK 11 or newer
- Apache Tomcat 10 or newer

## Build and deploy

Open PowerShell in this project folder and run:

```powershell
.\build.ps1 -TomcatWebapps "C:\path\to\apache-tomcat\webapps"
```

This compiles the account and report servlets, packages `unifind.war`, and copies it into Tomcat's `webapps` folder. Restart Tomcat after copying if it does not redeploy automatically.

Open `http://localhost:8080/unifind/`, create an account, and sign in. The protected dashboard uses the existing `dashboard.html` layout at `http://localhost:8080/unifind/dashboard.html`. Sign out with the button in the dashboard.

## Database

H2 stores accounts and lost item reports in `%USERPROFILE%\unifind-data\lost-found.mv.db`. The `users` and `lost_reports` tables are created automatically. Passwords are stored as salted PBKDF2 hashes, not plain text. Reports are associated with the signed-in account and appear on that account's dashboard.

## Admin account

Set these values in the same Command Prompt before starting Tomcat. Choose your own admin email and password:

```cmd
set "UNIFIND_ADMIN_EMAIL=admin@yourdomain.edu"
set "UNIFIND_ADMIN_PASSWORD=ChooseYourOwnStrong1@"
```

Start or restart Tomcat from that Command Prompt. UniFind creates the admin account on the first database connection. If the email already belongs to an account, that account is promoted to admin. Admins can sign in through the same login page, then use **Review submitted reports** in the account panel to view all lost reports and mark them reviewed. Normal sign-ups remain regular users.

Set `UNIFIND_DATA_DIR` before starting Tomcat to store the database in another writable folder. Back up that folder to preserve accounts and lost reports.
