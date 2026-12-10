# AGENTS.md – Werkstatt

Werkzeugneutrale Anweisungen für KI-Coding-Agenten (Claude Code, OpenCode, Codex, Copilot …).

Lern- und Portfolio-Projekt: Die Anwendung in `/app` wird per KI generiert,
die Playwright-Tests in `/e2e` schreibt der Mensch von Hand.

## Fachlichkeit: Terminbuchung für eine Kfz-Werkstatt

- **Kunden** mit ihren **Fahrzeugen** (Kennzeichen, Marke, Modell, Baujahr).
- **Leistungskatalog:** Name, Dauer in Minuten, Preis.
  Beispiele: Ölwechsel 30 min, Inspektion 120 min, Reifenwechsel 45 min.
- **Terminbuchung** für ein Fahrzeug und eine Leistung, mit folgenden Regeln:
  - nur innerhalb der Öffnungszeiten: Mo–Fr 08:00–17:00, Sa 08:00–12:00
    (der Termin muss vollständig in die Öffnungszeit fallen)
  - höchstens 2 parallele Termine (2 Hebebühnen)
  - keine Termine in der Vergangenheit
- **Terminübersicht** als Tages- und Wochenansicht.
- **Status eines Termins:** `GEPLANT` → `IN_ARBEIT` → `FERTIG`, alternativ `STORNIERT`.

## Technik

- Java 25, aktuelle Spring-Boot-Version, Maven
- Spring MVC + Thymeleaf (serverseitig gerendert, **keine SPA**)
- Spring Data JPA, PostgreSQL, Flyway für Migrationen
- REST-API unter `/api/**`, dokumentiert mit springdoc OpenAPI
- Start der gesamten Anwendung per `docker compose up`

## Struktur

```
/app                  Spring-Boot-Anwendung (Maven)
/e2e                  Playwright-Tests in TypeScript (handgeschrieben)
docker-compose.yml    App + PostgreSQL
.github/workflows     CI
AGENTS.md, CLAUDE.md
```

## Befehle

- Build und Tests: `cd app && mvn verify`
- Anwendung starten: `docker compose up --build`
- E2E-Tests: `cd e2e && npx playwright test`

## Regeln für Agenten

1. **`/e2e` nie anfassen.** Keine Playwright-Tests anlegen, ändern oder löschen.
   Fragen dazu beantworten ist erlaubt.
2. Jedes interaktive Element (Felder, Buttons, Links, Tabellenzeilen, Meldungen)
   bekommt ein stabiles `data-testid`.
3. Validierungsfehler werden sichtbar angezeigt, mit `data-testid="error-<feld>"`
   (z. B. `error-kennzeichen`).
4. JUnit-5-Tests in `/app` sind erwünscht, besonders für die Buchungsregeln.
5. Kleine Commits auf Feature-Branches, **nie direkt auf `main`**.
   Commit-Nachrichten im Stil Conventional Commits (`feat:`, `fix:`, `test:`, `docs:` …).
6. Vor jedem Commit muss `cd app && mvn verify` grün sein.
7. Schemaänderungen nur über neue Flyway-Migrationen; bestehende Migrationen nie ändern.
8. Keine Secrets im Repository; Zugangsdaten über Umgebungsvariablen bzw. `.env`
   (steht in `.gitignore`).
