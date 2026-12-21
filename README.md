# Gold: a luck-based mini-game platform

Spring Boot (backend) + React (frontend) + MySQL (database).
External systems: **Google OAuth** (login) and **Random.org** (true random numbers).

```
 Browser ──> React (Vite, port 5173) ──/api──> Spring Boot (port 8080) ──> MySQL (port 3306, gold_db)
                                                   │            │
                                                   │            └──> Random.org API  (dice, cases, cards)
                                                   └──> Google OAuth (sign in)
```

---

## 1. Install the tools (one time)

| Tool | Version | What it's for |
|---|---|---|
| **JDK** (e.g. Eclipse Temurin) | 21 | Runs Spring Boot |
| **IntelliJ IDEA Community** (or VS Code + "Extension Pack for Java") | latest | Opens and runs the backend. It downloads Maven for you |
| **Node.js** | 20 or newer (LTS) | Runs React |
| **MySQL Community Server** + **MySQL Workbench** | 8.x | The database |

**MySQL install tips (Windows):** use the MySQL Installer, choose "Server only" or "Developer Default",
keep port **3306**, and set a **root password** you'll remember. You do **not** need to create the
database yourself: the app creates `gold_db` and all tables on the first run.

---

## 2. Set up Google OAuth (external system #1)

1. Go to <https://console.cloud.google.com/> and create a project called **Gold**.
2. Open **APIs & Services → OAuth consent screen** (may be named **Google Auth Platform**).
   - User type: **External**. Fill in app name "Gold" and your email.
   - Under **Test users / Audience**, add your own Gmail (and your groupmates' / prof's if they'll test).
3. Open **Credentials → Create credentials → OAuth client ID** (or **Clients → Create client**).
   - Application type: **Web application**
   - **Authorized redirect URI:** `http://localhost:8080/login/oauth2/code/google`
4. Copy the **Client ID** and **Client secret**.

## 3. Get a Random.org API key (external system #2)

1. Sign up at <https://api.random.org/> and create a free **Developer** API key.
2. Copy the key. (Free keys have a daily limit. If it runs out or the key is missing,
   the backend automatically uses Java's `SecureRandom`, and the game page tells you which source was used.)
3. To save the daily limit (1,000 requests, 250,000 bits), the backend fetches numbers in batches of 100
   (`randomorg.batch-size` in `application.properties`) and keeps them in a cache, so most rolls don't call
   Random.org at all. The backend console logs each fetch with the requests and bits left for the day.
4. The key can also come from a `RANDOM_ORG_API_KEY` environment variable instead of `secrets.properties`.

## 4. Put your keys in `secrets.properties`

In `gold/backend/src/main/resources/`, copy `secrets.properties.example` and name the copy
`secrets.properties`. Fill in your MySQL password, Google Client ID/secret and Random.org key.

Also set `app.admin-emails` to your own Gmail address so you become an **Admin**
(several emails can be separated with commas). Everyone else who logs in is a **Player**.

> `secrets.properties` is in `.gitignore`. Never upload your keys to GitHub.

---

## 5. Run it

**Backend**
1. Open the `gold/backend` folder in VS Code or IntelliJ. Wait for Maven to finish downloading (bottom bar).
2. Make sure MySQL is running.
3. Run `GoldApplication.java` (green ▶ button). Look for `Tomcat started on port 8080`.

**Frontend** (in a second terminal)
```bash
cd gold/frontend
npm install
npm run dev
```
Open **http://localhost:5173** (use `localhost`, not `127.0.0.1`, or the login cookie won't match).

Click **Sign in with Google**. New players start with **1,000 points**.

---

## 6. How it works

### Game rules (all in `GameRules.java`, change them there)
| Game | Cost | Rules |
|---|---|---|
| **Dice Roll** | Free | Choose range 1–N (N = 5 to 100), guess a number. Hit = **N × 20 pts**. 5 rolls, then a 5-minute cooldown. |
| **Case Opening** | 100 pts | Common 65% · Uncommon 22% · Rare 9% · Epic 3% · Legendary 1%. No cooldown. |
| **Pick 5 Cards** | 100 pts | Pick 1 of 5 face-down cards. Uncommon 50, Rare 250 (5×), Epic 2,500–7,500 (10–30× Rare), Legendary 12,500 (50× Rare). |

**Uncommon** drops also give a utility item: a **free spin** for that game (Free Case / Free Card Pick)
or a **Dice Reset** (clears the cooldown and gives back all 5 rolls).

Why the dice reward scales with the range: a 1-in-5 shot paying 100 and a 1-in-100 shot paying 2,000
are worth the same on average, so no range is "the best", it's just safe vs. risky.

All randomness, costs and cooldowns are checked in **Spring Boot**, never in React, so players
can't cheat by editing the frontend.

### User roles

| Role | How you get it | What you can do |
|---|---|---|
| **Player** | Default for every new account (first Google login) | Play Dice Roll, Case Opening and Pick 5 Cards, see Home and the Leaderboard |
| **Admin** | Your email is in `app.admin-emails`, or another admin promotes you | Everything a Player can, plus the **Admin Dashboard**: view all users, change roles and points, delete users |

- After login, admins land on the Admin Dashboard (`/admin`) and players on Home (`/`).
- The "Admin Dashboard" menu link is only shown to admins. A player who opens `/admin` sees "Access denied".
- The backend enforces this too: `/api/admin/**` returns **403** for players and **401** when logged out.
- Admins can't remove their own admin role or delete themselves.
- A failed Google login (cancelled, unverified email, wrong keys, database down) sends you back to the
  login page with a red error message.

### Database tables (created automatically by Hibernate)
| Table | Columns |
|---|---|
| `users` | id, google_id, email, name, picture_url, **role** (PLAYER / ADMIN), points, dice_rolls_used, dice_cooldown_until, created_at |
| `inventory_items` | id, user_id → users, type (DICE_RESET / FREE_CASE / FREE_CARD), quantity |
| `game_logs` | id, user_id → users, game, rarity, points_won, detail, created_at |

Look at them in MySQL Workbench: `USE gold_db; SELECT * FROM users;`

### REST API
| Method | Path | Does |
|---|---|---|
| GET | `/oauth2/authorization/google` | Starts Google login |
| GET | `/api/me` | Points, inventory, dice status |
| GET | `/api/history` | Last 10 plays |
| GET | `/api/leaderboard` | Top 20 (no login needed) |
| GET | `/api/dice/status` | Rolls left + cooldown |
| POST | `/api/dice/roll` | `{ "range": 10, "guess": 7 }` |
| POST | `/api/dice/reset` | Uses a Dice Reset item |
| POST | `/api/case/open` | `{ "useFree": false }` |
| POST | `/api/cards/pick` | `{ "cardIndex": 0, "useFree": false }` |
| POST | `/api/logout` | Logs out |
| GET | `/api/admin/stats` | **Admin.** User, game and point totals |
| GET | `/api/admin/users` | **Admin.** All users |
| PUT | `/api/admin/users/{id}/role` | **Admin.** `{ "role": "ADMIN" }` or `PLAYER` |
| PUT | `/api/admin/users/{id}/points` | **Admin.** `{ "points": 5000 }` |
| DELETE | `/api/admin/users/{id}` | **Admin.** Deletes the user, their items and history |

### Project structure
```
gold/backend/src/main/java/com/gold/
  config/      SecurityConfig (Google login), GameRules (all the numbers)
  model/       User, InventoryItem, GameLog + enums   ← database tables
  repository/  Spring Data interfaces                  ← SQL for free
  service/     RandomService (Random.org), DiceService, LootService, PlayerService
  web/         GameController (REST endpoints), ApiExceptionHandler
gold/frontend/src/
  api.js       every call to the backend
  App.jsx      login check + navigation
  pages/       Login, Home, Dice, CaseOpening, Cards, Leaderboard
```

---

## 7. Troubleshooting

| Problem | Fix |
|---|---|
| `Access denied for user 'root'` | Wrong MySQL password in `secrets.properties` |
| `Communications link failure` | MySQL isn't running. Start it (Windows: Services → MySQL80) |
| Backend won't start, mentions `ClientRegistrationRepository` or `client-id` | `secrets.properties` is missing or the Google values are empty |
| Google says `redirect_uri_mismatch` | The redirect URI in Google Console must be exactly `http://localhost:8080/login/oauth2/code/google` |
| Google says "access blocked / app not verified" | Add your Gmail as a **test user** on the consent screen |
| Login works but React still shows the login page | Open the app at `http://localhost:5173`, not `127.0.0.1` |
| Always says "local SecureRandom" | Random.org key missing/wrong, or daily quota used. Check the backend console for the warning |

> Note: CSRF protection is turned off in `SecurityConfig` to keep the class project simple.
> Mention it as a known limitation if your prof asks about security.
