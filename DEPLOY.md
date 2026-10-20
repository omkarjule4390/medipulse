# Deploy MediPulse on Render (free) with Neon Postgres

## 1. Database (Neon)
1. https://neon.com/signup (no card). Create project `medipulse`.
2. Connection details: turn **Connection pooling OFF** (use the direct host,
   without `-pooler`, because Flyway migrations need a direct connection).
3. Build the JDBC URL from the host + database name:
   `jdbc:postgresql://<HOST>/<DBNAME>?sslmode=require`
   Username and password go in separate variables.

## 2. GitHub
Run `github_push.bat` (or the git commands in the chat).

## 3. Render
New > Blueprint > select repo > fill DB_URL, DB_USERNAME, DB_PASSWORD > Deploy Blueprint.

Open: https://medipulse.onrender.com/  and  /swagger-ui.html

Notes: free web service sleeps after ~15 min idle (first load can take 2-3 min).
