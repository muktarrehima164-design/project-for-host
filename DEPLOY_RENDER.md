# Deploying EthioCareer on Render

This guide takes the project from your computer to a public website on [Render](https://render.com).
Follow the parts in order. Total time: about 20 minutes (most of it is waiting for the first build).

> Prices and free-plan limits change. The limits below were checked in November 2026 —
> confirm them on Render's pricing page before you rely on them.

---

## 1. What is in this package

| File | What it does |
|---|---|
| `Dockerfile` | Tells Render how to build the app (Maven) and run it (Java 17). |
| `render.yaml` | A "Blueprint": creates the web service **and** the PostgreSQL database in one click. |
| `.dockerignore` | Keeps junk (target/, uploads/, logs) out of the Docker build. |
| `.gitignore` / `.gitattributes` | Keeps secrets, build output and uploaded files out of GitHub. |
| `src/main/resources/application.properties` | Now reads the port and database from environment variables. |
| `DataInitializer.java` | The first admin password now comes from `ADMIN_PASSWORD` (no longer hard-coded or printed in the logs). |

The code changes are small: the app listens on Render's `PORT`, builds its database address from
`DB_HOST / DB_PORT / DB_NAME`, and takes the admin password from the environment.
Running locally still works exactly as before (all values have local defaults).

---

## 2. Before you start

You need:

- a **GitHub** account and this project in a GitHub repository,
- a **Render** account (sign up at render.com, you can sign in with GitHub).

### Put the project on GitHub

In PowerShell, from the project folder (the one that contains `pom.xml` and `render.yaml`):

```powershell
git status                      # shows whether this folder is already a Git repository
git add .
git commit -m "Add Render deployment files"
git push
```

If the folder is not a repository yet:

```powershell
git init
git add .
git commit -m "Initial commit with Render deployment files"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

> **For the course:** follow your group workflow (your own branch → Pull Request → review → merge).
> Render deploys the branch you choose (normally `main`), so deploy **after** the Pull Request is merged.

Check that `render.yaml` and `Dockerfile` are at the **root** of the repository (next to `pom.xml`).

---

## 3. Deploy with the Blueprint (recommended)

1. Open the Render dashboard → **New +** → **Blueprint**.
2. Connect your GitHub account and choose the EthioCareer repository.
3. Render reads `render.yaml` and shows two things it will create:
   - a web service called **ethiocareer**
   - a PostgreSQL database called **ethiocareer-db**
4. Render asks for the value of **ADMIN_PASSWORD**. Type a strong password of your own.
   This will be the password of the admin account `admin@ethiocareer.com`. Write it down.
5. Click **Apply** (or **Deploy Blueprint**).
6. Open the web service → **Logs**. The first build takes roughly 5–10 minutes
   (Maven downloads the libraries). It worked when you see a line like
   `Started EthioCareerApplication in ... seconds`, and the service status turns **Live**.

> If Render asks for a payment method at any point, that is Render's account requirement —
> check their current rules. The Blueprint itself only uses free resources.

---

## 4. Check that it works

Your address is shown at the top of the service page, like `https://ethiocareer.onrender.com`
(Render adds letters if the name is taken).

| Test | Expected result |
|---|---|
| `https://<your-address>/api/auth/health` | the text `OK` |
| `https://<your-address>/` | the EthioCareer home page |
| `https://<your-address>/pages/public/opportunities.html` | the job list page ("No vacancies" is fine on a new database) |
| Log in as `admin@ethiocareer.com` with your `ADMIN_PASSWORD` | the admin dashboard |

Then register a test employer, post a vacancy, register a test job seeker and apply — the whole flow should work.

From now on, **every push to `main` redeploys the site automatically**.

---

## 5. Free plan: what to expect (read before your demo)

| Limit | What it means for you | What to do |
|---|---|---|
| The service **sleeps after 15 minutes** without visitors | The first visit afterwards takes about a minute. | Open the site 1–2 minutes before your presentation. |
| **Files are not kept** (temporary disk) | Uploaded CVs disappear whenever the service restarts, redeploys or wakes from sleep. | Fine for a demo. To keep CVs, see section 7. |
| The free **database expires 30 days** after it is created | After that it is not reachable unless you upgrade it. | Plan your demo inside the 30 days, or recreate the database (section 8). |

The tables are created automatically on the first start (`ddl-auto=update`) and the admin account is
created automatically, so a fresh database is never a problem — only the old data is lost.

---

## 6. Settings reference (environment variables)

The Blueprint sets all of these for you. Use this table if you ever create the service by hand
(**New + → Web Service → Docker**) or want to change a value (service → **Environment**).

| Variable | Value | Notes |
|---|---|---|
| `PORT` | *(set by Render)* | Do not add it yourself. |
| `DB_HOST` | host of `ethiocareer-db` | Use the **internal** host, same region as the web service. |
| `DB_PORT` | `5432` | |
| `DB_NAME` | `ethiocareer` | |
| `DB_USERNAME` | `ethiocareer` | |
| `DB_PASSWORD` | password of `ethiocareer-db` | |
| `JWT_SECRET` | long random text | Generated by the Blueprint. Changing it logs everyone out. |
| `ADMIN_PASSWORD` | your own strong password | Used **only when the admin account is first created**. |
| `UPLOAD_DIR` | `/app/uploads/cvs` | Where CVs are saved. |
| `JAVA_OPTS` | *(optional)* | Memory options. The default is tuned for a 512 MB instance. |

Manual service settings: **Language/Runtime** Docker · **Region** the same as the database ·
**Health Check Path** `/api/auth/health` · **Instance type** Free.

---

## 7. Optional: keep uploaded CVs (paid plan)

On a paid instance you can attach a disk. In `render.yaml` change `plan: free` to `plan: starter`
for the web service and add the disk:

```yaml
    plan: starter
    disk:
      name: cv-uploads
      mountPath: /app/uploads
      sizeGB: 1
```

Commit and push; Render applies the change. CVs saved in `/app/uploads/cvs` now survive restarts.
(Check Render's pricing page for the current price of the Starter plan.)

---

## 8. When the free database expires

1. In the Render dashboard create a new free database (or upgrade the old one to a paid plan).
2. Open your web service → **Environment** and update `DB_HOST`, `DB_PASSWORD` (and `DB_USERNAME`, `DB_NAME` if they changed).
3. Click **Manual Deploy → Deploy latest commit**. The app creates the tables and the admin account again.

---

## 9. Troubleshooting

Always start with **service → Logs**: the real error is printed there.

| What you see | Likely cause | Fix |
|---|---|---|
| Build fails while downloading Maven libraries | Temporary network problem | Click **Manual Deploy → Clear build cache & deploy**. |
| "No open ports detected" / deploy times out | The app crashed while starting | Read the first `Caused by:` line in the logs (usually the database settings). |
| `password authentication failed` or `Connection refused` | Wrong `DB_*` values, or the database and web service are in different regions | Compare the `DB_*` variables with the database's info page; keep both in the same region. |
| The page loads very slowly, then works | The free service was asleep | Normal; wait about a minute. |
| Pages show "An unexpected error occurred" | A server error | Open the Logs tab; the full error is printed there. Share the first lines of the error with your teammates or instructor. |
| Admin login fails | `ADMIN_PASSWORD` is only used the first time the admin is created | Recreate the database (section 8), or log in with the password you had at that time. |
| An uploaded CV is gone | Free plan has a temporary disk | Expected; see section 7. |
| Deploy "succeeded" but the old version shows | Browser cache | Hard-refresh with `Ctrl + F5`. |

---

## 10. Optional: test the Docker image on your own computer first

Needs [Docker Desktop](https://www.docker.com/products/docker-desktop/) and your local PostgreSQL running.

```powershell
docker build -t ethiocareer .
docker run --rm -p 8080:8080 `
  -e DB_HOST=host.docker.internal -e DB_PASSWORD=<your-local-postgres-password> `
  -e JWT_SECRET=local-test-secret-key-change-me-123456 -e ADMIN_PASSWORD=ChangeMe123 `
  ethiocareer
```

Then open http://localhost:8080. If this works, Render will work too.

---

## 11. Security checklist before sharing the link

- [ ] You set your own `ADMIN_PASSWORD` (never leave the default `Admin@1234`).
- [ ] No passwords or secrets are committed in GitHub (`.env` files are ignored).
- [ ] Remember: the database is private (`ipAllowList: []`) — only your web service can connect to it.
