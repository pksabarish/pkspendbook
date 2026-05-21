# pkspendbook

Daily spending tracker — Spring Boot + Angular in one deploy (Cloud Run). WhatsApp expenses via Twilio, Google sign-in, charts, Neon PostgreSQL.

## Structure

```
pkspendbook/
├── backend/     # Spring Boot API + serves Angular static files
├── frontend/    # Angular UI (pkspendbook-ui)
└── .github/workflows/pkspendbook-deploy.yml
```

## Local development

### 1. Backend (H2 in-memory)

```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

API: http://localhost:8080/api  
UI (after full build): http://localhost:8080

### 2. Frontend (hot reload)

```bash
cd frontend
npm install
npm start
```

UI: http://localhost:4200 — proxy API to `http://localhost:8080` (see `proxy.conf.json`).

Set `src/environments/environment.ts` with your Google OAuth Web client ID.

### 3. Full single-JAR build (like production)

```bash
cd backend
mvn clean package -DskipTests
java -jar target/pkspendbook-*.jar --spring.profiles.active=local
```

## Environment variables

See `.env.example`. Required for production:

| Variable | Description |
|----------|-------------|
| `PKSPENDBOOK_GOOGLE_CLIENT_ID` | Google OAuth client ID |
| `PKSPENDBOOK_JWT_SECRET` | JWT signing secret |
| `DATABASE_URL` | Neon PostgreSQL JDBC URL |
| `PKSPENDBOOK_TWILIO_*` | Twilio WhatsApp webhook |

## WhatsApp message format

```
Food - 150
Investment - 5000
```

Category name, hyphen, amount (INR implied).

## Twilio webhook URL (production)

```
https://YOUR-CLOUD-RUN-URL/api/webhooks/pkspendbook/twilio/whatsapp
```

## Google OAuth redirect origins

- `http://localhost:4200`
- `http://localhost:8080`
- `https://YOUR-CLOUD-RUN-URL`

## Deploy guides

| Goal | Guide |
|------|--------|
| **Free — no GCP billing (Render + Neon)** | **[docs/DEPLOY-FREE.md](docs/DEPLOY-FREE.md)** ← start here |
| Google Cloud Run (needs billing card) | [docs/DEPLOY.md](docs/DEPLOY.md) |
| Cloud Shell / GCP Console | [docs/DEPLOY-CLOUDSHELL.md](docs/DEPLOY-CLOUDSHELL.md) |

## Deploy (Cloud Run)

Push to `main` triggers GitHub Actions, or manually:

```bash
cd backend
mvn clean package -DskipTests
# then deploy container from backend/Dockerfile
```

## License

Private — pkspendbook
