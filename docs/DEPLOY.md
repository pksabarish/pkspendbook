# pkspendbook — deploy, Google OAuth, Twilio WhatsApp

## See the Spend tracker after login (local)

1. Use **http://localhost:4200/dashboard** (not only `/`).
2. After Google login you should land on **Dashboard** with header **pkspendbook**, charts, **Add transaction**, and **Recent transactions**.
3. Add a test expense: Category `Food`, Amount `150` → **Add** — charts update.
4. **Settings** (top nav) → link WhatsApp before using Twilio.

If the page looks empty, open DevTools → Network → check `/api/pkspendbook/reports/monthly` (should be **200** with Bearer token).

---

## Part A — Deploy to Google Cloud Run

### A1. Prerequisites (Windows)

- [Google Cloud SDK](https://cloud.google.com/sdk/docs/install) (`gcloud`)
- Docker Desktop (for building the container image)
- GitHub repo with your `pkspendbook` code
- Free [Neon](https://neon.tech) PostgreSQL database

### A2. Create / use GCP project

```powershell
gcloud auth login
gcloud projects create pkspendbook-prod --name="pkspendbook"
gcloud config set project pkspendbook-prod
```

(Use your own project ID if `pkspendbook-prod` is taken.)

Enable billing on the project (Cloud Run free tier still needs a billing account).

```powershell
gcloud services enable run.googleapis.com artifactregistry.googleapis.com secretmanager.googleapis.com
```

### A3. Neon database (free)

1. Sign up at https://neon.tech  
2. Create project `pkspendbook` → copy **connection string**  
3. Convert to JDBC if needed:

   ```
   jdbc:postgresql://USER:PASSWORD@HOST/neondb?sslmode=require
   ```

### A4. Store secrets in GCP Secret Manager

```powershell
# Replace values with yours
echo -n "YOUR_GOOGLE_CLIENT_ID.apps.googleusercontent.com" | gcloud secrets create pkspendbook-google-client-id --data-file=-
echo -n "YOUR_LONG_JWT_SECRET_MIN_32_CHARS" | gcloud secrets create pkspendbook-jwt-secret --data-file=-
echo -n "jdbc:postgresql://..." | gcloud secrets create pkspendbook-database-url --data-file=-
echo -n "YOUR_TWILIO_ACCOUNT_SID" | gcloud secrets create pkspendbook-twilio-sid --data-file=-
echo -n "YOUR_TWILIO_AUTH_TOKEN" | gcloud secrets create pkspendbook-twilio-token --data-file=-
```

### A5. Build and deploy (manual, Windows)

```powershell
cd "c:\Users\HP\Sabarish Computer\CursorIDE\pkspendbook\frontend"
npm.cmd run build

cd ..\backend
mvn.cmd package -DskipTests -Pskip-frontend

$PROJECT = "pkspendbook-prod"
$REGION = "asia-south1"
$IMAGE = "$REGION-docker.pkg.dev/$PROJECT/pkspendbook/pkspendbook:latest"

gcloud auth configure-docker "$REGION-docker.pkg.dev"

docker build -t $IMAGE .
docker push $IMAGE

gcloud run deploy pkspendbook `
  --image $IMAGE `
  --region $REGION `
  --platform managed `
  --allow-unauthenticated `
  --set-env-vars "SPRING_PROFILES_ACTIVE=prod" `
  --set-secrets "PKSPENDBOOK_GOOGLE_CLIENT_ID=pkspendbook-google-client-id:latest,PKSPENDBOOK_JWT_SECRET=pkspendbook-jwt-secret:latest,DATABASE_URL=pkspendbook-database-url:latest,PKSPENDBOOK_TWILIO_ACCOUNT_SID=pkspendbook-twilio-sid:latest,PKSPENDBOOK_TWILIO_AUTH_TOKEN=pkspendbook-twilio-token:latest"
```

After deploy, note the URL:

```
https://pkspendbook-xxxxxxxxxx-REGION.a.run.app
```

Open that URL in the browser — **same app** (UI + API + webhook).

### A6. GitHub Actions (optional)

Set repository secrets:

| Secret | Value |
|--------|--------|
| `GCP_PROJECT_ID` | e.g. `pkspendbook-prod` |
| `GCP_REGION` | e.g. `asia-south1` |
| `GCP_SA_KEY` | JSON key of a service account with Cloud Run + Artifact Registry + Secret Manager access |

Push to `main` → workflow `.github/workflows/pkspendbook-deploy.yml` deploys.

---

## Part B — Google Cloud Console (production OAuth)

Use the **same** GCP project (or the one where OAuth client was created).

1. **APIs & Services** → **Credentials** → your **Web client**  
2. **Authorized JavaScript origins** — add:

   ```
   https://pkspendbook-xxxxxxxxxx-REGION.a.run.app
   ```

   (Your real Cloud Run URL, no trailing slash.)

3. Keep local origins for dev:

   ```
   http://localhost:4200
   http://localhost:8080
   ```

4. Update `frontend/src/environments/environment.prod.ts` → same `googleClientId`  
5. Rebuild and redeploy.

**You do not deploy a separate “Angular hosting” project** — Option A serves UI from Cloud Run.

---

## Part C — Twilio WhatsApp + webhook URL

### C1. Twilio Sandbox (free testing)

1. https://console.twilio.com → **Messaging** → **Try it out** → **Send a WhatsApp message**  
2. Join sandbox from your phone (send the code to Twilio’s number).  
3. **Sandbox settings** → **When a message comes in**:

   **Production (after Cloud Run deploy):**

   ```
   https://YOUR-CLOUD-RUN-URL/api/webhooks/pkspendbook/twilio/whatsapp
   ```

   Method: **POST**

4. Copy **Account SID** and **Auth Token** into GCP secrets (or local env).

### C2. Link your phone in pkspendbook

1. Open app → **Settings**  
2. Enter number exactly as Twilio shows, e.g. `whatsapp:+919876543210`  
3. **Link number**

### C3. Send expenses via WhatsApp

```
Food - 150
Travel - 500
Investment - 10000
```

### C4. Local dev + Twilio (optional — skip if you use Cloud Run)

Twilio **cannot** call `localhost`. You do **not** need ngrok if the webhook points to **Cloud Run** (recommended).

If you must test webhook on your PC before deploy, use one of these on Windows:

**Option A — Cloudflare Tunnel (no ngrok install):**

```powershell
winget install Cloudflare.cloudflared
cloudflared tunnel --url http://localhost:8080
```

Copy the `https://....trycloudflare.com` URL into Twilio:

```
https://YOUR-TUNNEL.trycloudflare.com/api/webhooks/pkspendbook/twilio/whatsapp
```

**Option B — Deploy Cloud Run first** (best): use the Cloud Run URL in Twilio — no tunnel on your PC.

---

## How YOUR WhatsApp and Twilio work together

You do **not** replace your WhatsApp with Twilio. You use **two numbers**:

| Role | Number | What it is |
|------|--------|------------|
| **Your phone** | `+91...` (your SIM) | You send `Food - 150` **to** Twilio |
| **Twilio Sandbox** | e.g. `+1 415 523 8886` | Twilio’s WhatsApp — receives messages, calls your webhook |

**Steps:**

1. In Twilio Console → WhatsApp Sandbox → note the **Twilio WhatsApp number** and **join code**.
2. On your phone, WhatsApp → chat with **Twilio’s number** → send `join <code>` (one time).
3. In pkspendbook → **Settings** → link **your** number: `whatsapp:+91XXXXXXXXXX`.
4. Twilio Sandbox → **When a message comes in** → your **Cloud Run** webhook URL (HTTPS).
5. Send `Food - 150` **to Twilio’s number** (not to yourself). Expense appears in pkspendbook.

**Same WhatsApp app on your phone** — you just message the Twilio contact like any other chat.

---

## Quick reference

| What | URL / value |
|------|-------------|
| Local UI | http://localhost:4200/dashboard |
| Local API | http://localhost:8080/api/... |
| Production app | `https://YOUR-CLOUD-RUN-URL/` |
| Twilio webhook | `https://YOUR-CLOUD-RUN-URL/api/webhooks/pkspendbook/twilio/whatsapp` |
| Google OAuth origins | localhost + Cloud Run URL |

---

## Order of operations (recommended)

1. Run locally → login → add expense on **Dashboard**  
2. Create Neon DB  
3. Deploy Cloud Run  
4. Add Cloud Run URL to Google OAuth  
5. Configure Twilio webhook to Cloud Run URL  
6. Link WhatsApp in **Settings**  
7. Test `Food - 150` from phone  
