# MemeVerse

A **meme-only** social platform for college students, built with **Java Servlets**, **JDBC**, **HTTP sessions/cookies**, and **MVC architecture**.

Users can only post content created from **templates** (existing library or newly uploaded). No raw Instagram-style photo posts.

## Tech stack (course requirements)

| Requirement | Implementation |
|-------------|----------------|
| Servlets | `@WebServlet` controllers for all routes |
| JDBC | DAO layer with `PreparedStatement` (no ORM) |
| Sessions / Cookies | `HttpSession` + `AuthFilter`, cookie-based tracking in `web.xml` |
| Authentication | BCrypt password hashing (`jbcrypt`) |
| SQL relationships | Users, friendships, templates, memes, reactions, comments, battles |
| CRUD | Full create/read/update flows across entities |
| MVC | **Model** (entities) → **DAO** (data) → **Service** (logic) → **Servlet** (controller) → **JSP** (view) |

## Standout features (vs. a basic meme app)

1. **Campus Meme Battles** — Themed weekly contests scoped to your `.edu` domain; one vote per student per battle; live leaderboard.
2. **Remix chains** — Remix a friend’s meme; `parent_meme_id` links posts into a visible lineage.
3. **`.edu` campus verification** — Registration requires a college email; feeds and battles are isolated by `campus_domain`.
4. **Campus trending** — Explore page ranks memes by reactions within your school.

## Project structure

```
MemeVerse/
├── sql/schema.sql          # MySQL schema
├── src/main/java/com/memeverse/
│   ├── model/              # Entities
│   ├── dao/                # JDBC data access
│   ├── service/            # Business logic
│   ├── servlet/            # HTTP controllers
│   ├── filter/             # AuthFilter (session guard)
│   └── util/               # DB, passwords, uploads
└── src/main/webapp/
    ├── WEB-INF/jsp/        # Views
    ├── css/ js/            # Front-end
    └── uploads/            # Template & meme images
```

## Prerequisites

- **JDK 17+**
- **Maven 3.8+**
- **MySQL 8+**

## Setup

### 1. Database

```bash
mysql -u root -p < sql/schema.sql
```

Edit `src/main/resources/db.properties` with your MySQL username/password.

### 2. Build & run

```bash
cd MemeVerse
mvn clean package
mvn jetty:run
```

Open: **http://localhost:8080/memeverse/**

Deploy the `target/memeverse.war` to Tomcat 10+ if preferred.

### 3. First use

1. **Register** with a `.edu` email (e.g. `you@school.edu` for local testing).
2. **Upload templates** at Templates → contributes to the global library.
3. **Create a meme** — pick a template, add top/bottom text, post.
4. **Add friends** (same campus) and view the **Friends Feed**.
5. **Start a Campus Battle** — others enter memes and vote.

## Demo accounts (local testing)

Use any email ending in `.edu`, for example:

- `alex@demo.edu` / username `alex` / password `password123`

## Architecture diagram

```mermaid
flowchart LR
    Browser --> Servlet
    Servlet --> Service
    Service --> DAO
    DAO --> MySQL
    Servlet --> JSP
    AuthFilter --> Session
```

## API routes (summary)

| Route | Description |
|-------|-------------|
| `/register`, `/login`, `/logout` | Auth |
| `/app/feed` | Friends-only meme feed |
| `/app/explore` | Campus trending |
| `/app/templates` | Browse/upload templates |
| `/app/memes/create` | Meme editor |
| `/app/memes/{id}` | Meme detail + comments |
| `/app/friends` | Friend requests |
| `/app/battles` | Campus battles |

## Presentation tips for your cohort

- Emphasize **template-only posting** (product constraint enforced in UI + flow).
- Demo **Campus Meme Battles** end-to-end: create battle → enter meme → vote → leaderboard.
- Show **remix chain** on a meme that was remixed from another post.
- Walk through **MVC**: open a Servlet → Service → DAO to show separation.

## License

Educational project — use freely for coursework.
