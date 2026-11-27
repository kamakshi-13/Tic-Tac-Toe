# Tic Tac Toe — Java + HTML/CSS/JavaScript

A mini full-stack Tic Tac Toe game. A dependency-free Java HTTP server (`com.sun.net.httpserver`) holds the game state and rules; a vanilla HTML/CSS/JS frontend talks to it through a small JSON API.

## Features
- Two-player mode or **play vs Computer** (unbeatable minimax AI)
- Winning line highlight
- Separate game per browser (session ID sent in `X-Game-Id` header)
- JUnit 5 tests for the game logic, including a test that the AI never loses

## Requirements
- JDK 17+ and Maven 3.8+

## Run
```bash
mvn compile exec:java
```
Open **http://localhost:8080** (set the `PORT` environment variable to change the port).

## Test
```bash
mvn test
```

## API
| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/state` | Current game state |
| POST | `/api/move` | Body `{"index": 0-8}` — make a move |
| POST | `/api/reset?mode=ai` | New game (`mode=ai` for vs computer, otherwise 2 players) |

## Project structure
- `Game.java` — board, rules, win/draw detection, minimax computer player
- `Main.java` — HTTP server, routing, static file serving
- `GameTest.java` — unit tests
- `src/main/resources/public/` — `index.html`, `style.css`, `script.js`

## Ideas for next steps
Score history in a database (SQLite/H2), online two-player mode, deployment with Docker.
