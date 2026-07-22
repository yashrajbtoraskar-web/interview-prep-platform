# CodePair — Live Interview & Coding Prep Platform

A live pair-programming / mock-interview tool built to plug a specific resume gap: a **real-time system**
(WebSockets) and an **algorithmic project you wrote yourself** (hand-coded TF-IDF + cosine similarity —
no external ML API). Stack: **React + Java Spring Boot + WebSockets + MySQL (XAMPP)** — matches what's
already on your resume, so there's no new-tech risk, but it demos completely differently from a CRUD app.

## What's inside

- **Live Interview Room** — Monaco code editor (same editor as VS Code), two people (Interviewer /
  Candidate) connect over WebSockets (STOMP), and every keystroke syncs in real time. Inline comments,
  live "Run Code" against a mock test check.
- **Resume ↔ JD Match Score** — paste a job description, a Java service scores your resume against it
  using TF-IDF + cosine similarity you can explain line-by-line in an interview, and lists missing
  keywords. This is the "extends my Career Guidance project" story piece.
- **Course Library** — topic-based practice tracks (Arrays, Trees & Graphs, DP, System Design,
  Behavioral) with progress tracking, backed by MySQL via Spring Data JPA.

## Project structure

```
interview-prep-platform/
├── backend/                  Spring Boot (Java 17, Maven)
│   ├── pom.xml
│   └── src/main/java/com/interviewprep/
│       ├── InterviewPrepApplication.java
│       ├── config/WebSocketConfig.java        STOMP/WebSocket setup
│       ├── controller/
│       │   ├── InterviewController.java       live code sync + run + comments
│       │   ├── CourseController.java          REST API + demo data seeding
│       │   └── ResumeMatchController.java     REST endpoint for the matcher
│       ├── service/ResumeMatcherService.java  hand-written TF-IDF/cosine similarity
│       ├── model/                             Course, Lesson, CodeMessage entities
│       └── repository/CourseRepository.java
└── frontend/                 React (Vite)
    └── src/
        ├── App.jsx, main.jsx, index.css       routing + editor-styled design system
        ├── components/Sidebar.jsx
        └── pages/
            ├── Interview.jsx                  Monaco editor + STOMP client
            ├── Courses.jsx
            └── ResumeMatch.jsx
```

## Prerequisites

Install in this order:
1. **JDK 17 or 21** — `java -version` to confirm
2. **Node.js 18+** (includes npm) — `node -v`
3. **XAMPP** — you already have this from your other projects
4. **Maven** (or use the wrapper if you generate one via Spring Initializr later; a plain `mvn` install works fine)
5. **VS Code** or **IntelliJ IDEA Community** for editing
6. **Postman** (optional, for testing the REST APIs directly)

## 1. Database setup (XAMPP)

1. Open **XAMPP Control Panel** → start **MySQL only** (Apache is not needed — the backend is Spring Boot, not PHP).
2. Open **phpMyAdmin** (`http://localhost/phpmyadmin`) → create a database:
   ```sql
   CREATE DATABASE interview_prep;
   ```
   (Spring Boot is also configured with `createDatabaseIfNotExist=true`, so this step is a safety net.)
3. Default XAMPP MySQL has **no password** on `root` — that's already set in `application.properties`.
   If you did set a password, update it there.

## 2. Run the backend

```bash
cd backend
mvn spring-boot:run
```

The API starts on `http://localhost:8080`. On first boot it auto-creates the `courses`/`lessons` tables
(via `spring.jpa.hibernate.ddl-auto=update`) and seeds 5 sample courses.

Quick check: open `http://localhost:8080/api/courses` — you should see JSON.

## 3. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. The Vite dev server proxies `/api` and `/ws` to the backend on `:8080`,
so both must be running.

## 4. Try the live-sync demo

1. Go to **Live Interview** in the sidebar.
2. Open the same URL in a **second browser tab** (or incognito window).
3. Set one tab's role to **Interviewer**, the other to **Candidate**.
4. Type in the Candidate tab's editor — watch it appear instantly in the Interviewer tab.
5. Click **Run Code** — the mock result broadcasts to both tabs.
6. Leave a comment from either tab — it appears on both in real time.

This is the moment to lead with in an interview: *"Let me show you — I'll type in one tab, watch the
other update live, no refresh."*

## 5. Try the Resume Match tool

Go to **Resume ↔ JD Match**, paste your resume text in the left box and a job description on the right,
click **Calculate Match Score**. It returns a 0–100% cosine-similarity score plus missing/matched keywords.

## How the algorithm works (for your viva/interview explanation)

`ResumeMatcherService.java` does this with zero external libraries:

1. **Tokenize** both texts — lowercase, strip punctuation, remove stopwords (a/the/and/etc).
2. **Term Frequency (TF)** — how often each word appears in a document, normalized by document length.
3. **Inverse Document Frequency (IDF)** — computed over the 2-document corpus {resume, JD}; rare/specific
   terms (like "Kubernetes") get weighted higher than common terms (like "team").
4. **TF-IDF vector** — multiply TF × IDF per term to get a weighted vector for each document.
5. **Cosine similarity** — the angle between the resume vector and the JD vector; 100% = identical
   direction (perfect topical overlap), 0% = no shared vocabulary.
6. **Missing keywords** — high-IDF terms present in the JD but absent from the resume, sorted by weight.

## Notes on scope / what's simplified for a mini/major-project timeline

- **Code execution** (`InterviewController.evaluate()`) is a lightweight pattern-check, not a real
  sandboxed compiler. If you have time, swap it for `ProcessBuilder` running code in a Docker container
  with a timeout — mention "containerized safe code execution" on your resume if you add this.
- **Auth** is intentionally left out of this scaffold since your other projects already demonstrate
  role-based auth thoroughly — this project is meant to show a *different* skill. Add Spring Security +
  JWT if you want login-gated rooms.
- **Progress tracking** is currently global per course, not per-user — add a `User` entity and a
  join table if you want per-student progress.

## Suggested next steps

1. Get the demo running locally end-to-end (this README's steps 1–4).
2. Add a real sandboxed code runner if time allows (biggest "wow" upgrade).
3. Add basic auth so rooms are private per interview session.
4. Deploy: backend to Render/Railway, frontend to Vercel/Netlify, MySQL to PlanetScale or a small VPS.
