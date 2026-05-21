# Deploy pkspendbook from Google Cloud Console (empty Cloud Run)

Your screenshot shows **Cloud Run → Services** with **no services** yet.  
Follow these steps in order. Use **Cloud Shell** (no `gcloud` on your PC required).

---

## Before you start

| Item | You need |
|------|----------|
| GCP project | `pkspendbook` (you have this) |
| Billing | Enabled on the project |
| Neon DB | Free PostgreSQL → JDBC URL |
| Google OAuth Client ID | Same as local dev |
| JWT secret | Random string, **32+ characters** |
| Twilio (optional) | Account SID + Auth Token |

---

## Step 1 — Open Cloud Shell

1. In [Google Cloud Console](https://console.cloud.google.com/), project **pkspendbook**
2. Top bar → click **`>_` Cloud Shell** (opens terminal in browser)
3. Wait until prompt: `username@cloudshell:~$`

---

## Step 2 — Upload your code to Cloud Shell

**Option A — ZIP upload (easiest if not on GitHub yet)**

1. On your PC, zip the folder `pkspendbook` (without `node_modules` and `backend/target` to keep size small)
2. Cloud Shell → **⋮** menu → **Upload**
3. Upload `pkspendbook.zip`
4. In Cloud Shell:

```bash
unzip -o pkspendbook.zip -d ~
cd ~/pkspendbook
```

**Option B — GitHub**

```bash
git clone https://github.com/YOUR_USER/pkspendbook.git
cd pkspendbook
```

---

## Step 3 — Enable APIs and create Docker repository

```bash
gcloud config set project pkspendbook

gcloud services enable run.googleapis.com artifactregistry.googleapis.com cloudbuild.googleapis.com

gcloud artifacts repositories create pkspendbook \
  --repository-format=docker \
  --location=asia-south1 \
  --description="pkspendbook images" \
  2>/dev/null || echo "Repository may already exist"
```

---

## Step 4 — Build and deploy (creates your URL)

From the **pkspendbook** folder (where `cloudbuild.yaml` is):

```bash
cd ~/pkspendbook   # adjust path if needed
gcloud builds submit --config=cloudbuild.yaml .
```

This takes **10–20 minutes** the first time (downloads Node, Maven, builds UI + API).

When finished, the last lines show something like:

```text
Service [pkspendbook] revision [...] has been deployed...
Service URL: https://pkspendbook-xxxxxxxxxx.asia-south1.run.app
```

**That `Service URL` is your `YOUR-CLOUD-RUN-URL`.**

You can also see it in Console → **Cloud Run** → click **pkspendbook** → copy **URL** at the top.

---

## Step 5 — Set environment variables (required)

Console way:

1. **Cloud Run** → click service **pkspendbook**
2. **Edit & deploy new revision**
3. **Variables & secrets** → add:

| Name | Example |
|------|---------|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `PKSPENDBOOK_GOOGLE_CLIENT_ID` | `342358....apps.googleusercontent.com` |
| `PKSPENDBOOK_JWT_SECRET` | long random secret (32+ chars) |
| `DATABASE_URL` | `jdbc:postgresql://user:pass@host/db?sslmode=require` |
| `PKSPENDBOOK_TWILIO_ACCOUNT_SID` | (optional) |
| `PKSPENDBOOK_TWILIO_AUTH_TOKEN` | (optional) |

4. **Deploy**

Or Cloud Shell:

```bash
gcloud run services update pkspendbook --region=asia-south1 \
  --set-env-vars="SPRING_PROFILES_ACTIVE=prod,PKSPENDBOOK_GOOGLE_CLIENT_ID=YOUR_ID,PKSPENDBOOK_JWT_SECRET=YOUR_SECRET,DATABASE_URL=jdbc:postgresql://..."
```

---

## Step 6 — Google OAuth (production URL)

1. **APIs & Services** → **Credentials** → your Web client
2. **Authorized JavaScript origins** → add:

   ```text
   https://pkspendbook-xxxxxxxxxx.asia-south1.run.app
   ```

   (your real Service URL, no trailing slash)

3. Keep `http://localhost:4200` for local dev

4. Update `frontend/src/environments/environment.prod.ts` with same client ID, commit, rebuild when you redeploy

---

## Step 7 — Twilio webhook

Twilio Console → WhatsApp Sandbox → **When a message comes in**:

```text
https://pkspendbook-xxxxxxxxxx.asia-south1.run.app/api/webhooks/pkspendbook/twilio/whatsapp
```

POST. Save.

In app → **Settings** → link `whatsapp:+91XXXXXXXXXX`.

---

## Step 8 — Test

1. Open Service URL in browser → Google login → **Dashboard**
2. Add `Food` / `150`
3. Send WhatsApp to Twilio number: `Food - 200`

---

## If build fails

| Error | Fix |
|-------|-----|
| Billing not enabled | Link billing to project `pkspendbook` |
| Permission denied | Cloud Shell user needs Cloud Build + Cloud Run Admin |
| `repository not found` | Run Step 3 `artifacts repositories create` again |
| App starts then 500 | Check `DATABASE_URL` and env vars in Cloud Run logs |

**Logs:** Cloud Run → pkspendbook → **Logs**

---

## Redeploy after code changes

```bash
cd ~/pkspendbook
gcloud builds submit --config=cloudbuild.yaml .
```

---

## Region note

Default region in `cloudbuild.yaml` is **asia-south1** (Mumbai). To change, edit `_REGION` in `cloudbuild.yaml` and use the same region in Console.
