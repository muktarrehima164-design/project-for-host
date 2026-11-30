# EthioCareer – Project for Host

Job and Internship Management System.

## Structure

```
project-for-host/
├── backend/          # Spring Boot (Java 17) API
├── frontend/
│   └── demo/         # Vite + React frontend (scaffold)
├── README.md
└── .gitignore
```

## Backend

- Spring Boot / Java 17
- PostgreSQL
- JWT authentication
- Static HTML pages are also served from `backend/src/main/resources/static/`

### Run backend

```bash
cd backend
mvn spring-boot:run
```

Or with Docker:

```bash
cd backend
docker build -t ethiocareer-backend .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:postgresql://host.docker.internal:5432/ethiocareer \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=yourpassword \
  ethiocareer-backend
```

## Frontend (Vite + React)

```bash
cd frontend/demo
npm install
npm run dev
```

The existing static HTML pages continue to work from the backend at `http://localhost:8080`.
