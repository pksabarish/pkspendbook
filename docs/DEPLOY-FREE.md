# pkspendbook — free hosting (no GCP billing)

Use this path if you **do not** want Google Cloud billing.  
**Render (free)** hosts the app + **Neon (free)** holds the database.

| Service | Cost | Card? |
|---------|------|-------|
| **Render** web service | Free tier | Sometimes asked for verification |
| **Neon** PostgreSQL | Free | Usually no card |
| **Google OAuth** | Free | No |
| **Twilio Sandbox** | Trial / low cost | Twilio account |
| **GitHub** | Free | No |

**Trade-off:** Render free apps **sleep** after ~15 minutes idle. First open or WhatsApp webhook may take **30–60 seconds** to wake up.

---

## Option 1 — Completely free on your PC (no public URL)

- UI: `http://localhost:4200`
- API: `http://localhost:8080`
- WhatsApp webhook: **not** reachable from Twilio (unless you add a tunnel later)

Good for: dashboard, Google login, manual expenses.

```powershell
# Terminal 1
cd backend
$env:PKSPENDBOOK_GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
mvn spring-boot:run

# Terminal 2
cd frontend
npm.cmd start
```

---

## Option 2 — Free public URL (Render + Neon) — recommended

### Step 1 — Neon database (free)

1. https://neon.tech → sign up  
2. Create project `pkspendbook`  
3. Copy connection string → convert to **JDBC**:

   ```text
   jdbc:postgresql://USER:PASSWORD@HOST/neondb?sslmode=require
   ```

Save as `DATABASE_URL`.

---

### Step 2 — Push code to GitHub

```powershell
cd "c:\Users\HP\Sabarish Computer\CursorIDE\pkspendbook"
git init
git add .
git commit -m "pkspendbook initial"
# Create empty repo on GitHub, then:
git remote add origin https://github.com/YOUR_USER/pkspendbook.git
git push -u origin main
```

---

### Step 3 — Deploy on Render (free)

1. https://dashboard.render.com → sign up (GitHub login is easiest)  
2. **New +** → **Blueprint** (or **Web Service** if Blueprint asks for `render.yaml`)  
3. Connect your **pkspendbook** GitHub repo  
4. Render reads `render.yaml` → creates service **pkspendbook**  
5. Set **environment variables** in Render dashboard:

   | Key | Value |
   |-----|--------|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `PKSPENDBOOK_GOOGLE_CLIENT_ID` | your Google client ID |
   | `PKSPENDBOOK_JWT_SECRET` | long random 32+ chars (or use generated) |
   | `DATABASE_URL` | Neon JDBC URL from Step 1 |
   | `PKSPENDBOOK_TWILIO_ACCOUNT_SID` | optional |
   | `PKSPENDBOOK_TWILIO_AUTH_TOKEN` | optional |

6. **Create / Deploy** — wait ~15–20 min first build  

7. Copy your live URL, e.g.:

   ```text
   https://pkspendbook.onrender.com
   ```

That is your **hosting URL** (replaces Cloud Run URL).

---

### Step 4 — Google OAuth

**APIs & Services → Credentials → Web client → Authorized JavaScript origins:**

```text
https://pkspendbook.onrender.com
```

(Use your real Render URL.)

Keep:

```text
http://localhost:4200
```

Update `frontend/src/environments/environment.prod.ts` with the same `googleClientId`, commit, redeploy on Render when you change UI.

---

### Step 5 — Twilio webhook

**Twilio → WhatsApp Sandbox → When a message comes in:**

```text
https://pkspendbook.onrender.com/api/webhooks/pkspendbook/twilio/whatsapp
```

POST.

In app → **Settings** → link `whatsapp:+91XXXXXXXXXX`.

Send to **Twilio’s sandbox number**: `Food - 150`.

---

### Step 6 — Test

Open `https://pkspendbook.onrender.com` → login → **Dashboard** → add expense.

---

## Manual Render setup (without Blueprint)

If Blueprint is not available:

1. **New +** → **Web Service**  
2. Connect GitHub repo  
3. **Runtime:** Docker  
4. **Dockerfile path:** `backend/Dockerfile.cloud`  
5. **Docker context:** `.` (repo root)  
6. **Plan:** Free  
7. **Health check path:** `/api/pkspendbook/health`  
8. Add same env vars as above  

---

## Free stack diagram

```text
GitHub (code)
    ↓
Render FREE (https://pkspendbook.onrender.com)
    ├── Spring Boot API + Angular UI
    └── Twilio webhook
         ↓
Neon FREE (PostgreSQL)
```

---

## vs Google Cloud Run

| | Render free | Cloud Run |
|--|-------------|-----------|
| GCP billing card | **Not required** | Required |
| Sleeps when idle | Yes (~15 min) | No (scale to zero but faster wake) |
| HTTPS URL | Yes | Yes |
| Good for pkspendbook personal use | **Yes** | Yes |

---

## If Render asks for a card

Some accounts still ask for verification on free plan. Alternatives:

- Try **Neon-only local** + no WhatsApp automation  
- **Oracle Cloud Always Free** VM (more setup, card for Oracle)  

---

## Redeploy after code changes

Push to GitHub `main` → Render auto-deploys (if enabled) or **Manual Deploy** in dashboard.
