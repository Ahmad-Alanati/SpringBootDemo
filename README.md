# Spring Boot Demo

A Spring Boot app that runs in Docker and stores its data in a PostgreSQL database.

The app runs at **http://localhost:8080**.

## Requirements

- **Docker**
  - Linux: [Docker Engine](https://docs.docker.com/engine/install/)
  - Windows: [Docker Desktop](https://www.docker.com/products/docker-desktop/) (keep it running while you work)
- **Git**, to get the code

You do **not** need Java or Maven on your computer. The Docker build downloads and uses them inside the container.

## Get the code

```bash
git clone https://github.com/Ahmad-Alanati/SpringBootDemo.git
cd SpringBootDemo
```

## First-time setup: create the database

Do this **once** per computer. The app and the database talk to each other over a Docker network called `demo-net`.

These commands are the same on Linux and Windows. On Windows, run them in PowerShell.

1. Create the network:

   ```bash
   docker network create demo-net
   ```

2. Start the PostgreSQL database:

   ```bash
   docker run -d --name demo-db --network demo-net --restart unless-stopped -e POSTGRES_DB=demo -e POSTGRES_USER=demo -e POSTGRES_PASSWORD=demo -p 5432:5432 -v demo-db-data:/var/lib/postgresql/data postgres:17
   ```

The data is saved in a Docker volume named `demo-db-data`, so it survives restarts and rebuilds.

## Build and run the app

Run the rebuild script for your system. Run it again every time you change the code.

Each run of the script:

1. builds the Docker image `demo-app`
2. removes the old `demo` container, if there is one
3. starts a new `demo` container on port 8080
4. deletes old, unused images
5. shows the app's logs

### Linux (or macOS)

```bash
./rebuild.sh
```

If you get `Permission denied`, make the script executable once, then run it again:

```bash
chmod +x rebuild.sh
```

### Windows (PowerShell)

```powershell
.\rebuild.ps1
```

If PowerShell says that running scripts is disabled on this system, allow local scripts for your user once, then run it again:

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

> On Windows you can also run `./rebuild.sh` from **Git Bash** or **WSL** instead.

### When it's running

The script keeps showing the app's logs. Press **Ctrl+C** to stop watching the logs. **The app keeps running** in the background.

Open http://localhost:8080 in your browser.

## Stop the app

Run the stop script for your system. It stops the app but leaves the database running.

| | Stop the app | Stop the app **and** the database |
|---|---|---|
| **Linux (or macOS)** | `./stop.sh` | `./stop.sh --all` |
| **Windows (PowerShell)** | `.\stop.ps1` | `.\stop.ps1 -All` |

Stopping doesn't delete anything: your data stays in the database, and a stopped container stays stopped after a reboot. To start again, run the rebuild script, or `docker start demo-db` and `docker start demo` if you didn't change the code.

## API (Specs-First)

This branch builds its API **Specs-First**. The contract
[`src/main/resources/static/openapi/tasks-api.yaml`](src/main/resources/static/openapi/tasks-api.yaml)
is written by hand. At build time `openapi-generator-maven-plugin` generates the `HelloApi` and `TasksApi`
interfaces and their models, and the controllers implement those interfaces.

| Method | Path | |
|---|---|---|
| GET | `/hello` | greeting |
| GET | `/api/tasks?status=` | list tasks |
| GET | `/api/tasks/{id}` | one task |
| POST | `/api/tasks` | create |
| PUT | `/api/tasks/{id}` | update |
| DELETE | `/api/tasks/{id}` | delete |

Swagger UI: http://localhost:8080/swagger-ui.html

Full illustrated documentation: open [`html-document/index.html`](html-document/index.html) in a browser.

## Useful commands

| What | Command |
|---|---|
| See running containers | `docker ps` |
| Show the app logs again | `docker logs -f demo` |
| Stop the app | `docker stop demo` (or the stop script) |
| Start the app again | `docker start demo` |
| Stop the database | `docker stop demo-db` |
| Start the database again | `docker start demo-db` |

## Troubleshooting

- **`network demo-net not found`**: you skipped the first-time setup. Run the two commands in [First-time setup](#first-time-setup-create-the-database).
- **App starts, then fails with a database connection error**: check that the database is running with `docker ps`. If `demo-db` isn't in the list, run `docker start demo-db`.
- **`port is already allocated`**: another program is using port 8080 or 5432. Stop that program, or change `PORT` at the top of the rebuild script.
- **Windows: `Cannot connect to the Docker daemon`** or **`error during connect`**: Docker Desktop isn't running. Start it and wait until it says it's running.
