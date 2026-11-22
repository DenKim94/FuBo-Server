# FuBo-Server

Backend der FuBo-Anwendung (Team-Balancer für Fussballspieltage).
Das zugehörige Frontend liegt in einem eigenen Repository: `FuBo-Client`.

- Entwickler: Denis Kim
- Techstack: Java 25, Spring Boot 4.1, PostgreSQL 17, Maven
- KI-gestützte Entwicklung mit Claude-Code

### Start der Umgebung mit Testdaten
```
cd ~/PRJ_FuBo/server
// .env anpassen/ergänzen: DB_USER=..., DB_PASSWORD=...

// Docker Container löschen
docker compose -f compose.dev.yml down -v
ODER
docker compose -f compose.dev.yml down

// Docker starten
docker compose -f compose.dev.yml --env-file .env up -d

// Server starten
./mvnw spring-boot:run   // Flyway legt alle Migrationen neu an

// Testdaten laden
./scripts/seed-lokal.sh scripts/data/spielerprofile_anonym.sql
```

## Dokumentation
- Serverseitige Vorgaben und Meilensteine: `harness/`
- **Schnittstellenvertrag zum Frontend: [`fubo-api.json`](fubo-api.json)** (OpenAPI 3.1).
  Massgebliche Quelle fuer den Client-Track. Server und Client liegen in getrennten
  Repositories, ein gemeinsamer Commit ist deshalb nicht moeglich - jede Vertragsaenderung
  wird zuerst hier abgebildet und der Client anschliessend nachgezogen.
  Beschrieben ist ausschliesslich, was tatsaechlich umgesetzt ist (derzeit S2, Auth und
  Session); spekulative Endpunkte waeren ein Vertrag ueber etwas, das es nicht gibt.

### Erste Anmeldung
Beim allerersten Start legt die Anwendung die zentrale PIN und das Admin-Konto an. Dafuer
werden `FUBO_INITIAL_PIN` sowie `ADMIN_NAME`, `ADMIN_EMAIL` und `ADMIN_PASSWORD` aus der
`.env` gelesen (siehe `.env.example`). Fehlt eine der drei Admin-Angaben, bricht der Start
mit einer benennenden Meldung ab - ein willkuerlich gewaehlter Admin waere ein stilles
Sicherheitsproblem.

`ADMIN_NAME` bestimmt das Adminprofil. Existiert ein Profil dieses Namens, erhaelt es die
Rolle `ADMIN`; existiert keines, wird es angelegt. Eine leere Datenbank ist damit kein
Hindernis mehr. Die Startmeldung sagt ausdruecklich, ob ein vorhandenes Profil uebernommen
oder ein neues angelegt wurde; bei einem Tippfehler in `ADMIN_NAME` steht dort also ein
unerwarteter Name.

**Das Adminprofil ist ein technisches Konto.** Es steht nicht in der Namensliste, nimmt an
keinem Termin teil und wird nie in ein Team eingeteilt; seine Skillwerte werden je Kategorie
auf 0 gesetzt. Der Admin meldet sich deshalb nicht ueber die Namenswahl an, sondern ueber
`POST /api/v1/auth/admin/anmelden` mit `ADMIN_NAME` und `ADMIN_PASSWORD` - und auch dafuer
zuerst ueber die zentrale PIN. Wer selbst mitspielt, braucht dafuer ein eigenes, normales
Spielerprofil.

**`ADMIN_NAME` ist zugleich der Anmeldename (seit 29.08.2026).** Der Endpunkt verlangt Name
und Passwort; der Name ist der Profilname des Adminprofils. Er ist ueber keinen Endpunkt
abrufbar, weil das Adminprofil aus der Namensliste ausgeschlossen ist - genau das macht ihn als
zweite Angabe brauchbar, und genau deshalb gehoert er behandelt wie ein Geheimnis. Falscher
Name und falsches Passwort liefern dieselbe Antwort (`401 ADMIN_PASSWORT_FALSCH`); der Server
rechnet den BCrypt-Vergleich auch bei falschem Namen zu Ende, damit die Laufzeit nichts
verraet.

**Die Schreibweise zaehlt.** Der Name wird zeichengenau geprueft, Gross- und Kleinschreibung
eingeschlossen; nur Randleerzeichen entfernt der Server. Damit sich dabei niemand aussperrt,
legt der Bootstrap den Profilnamen genau so ab, wie `ADMIN_NAME` ihn nennt: Er sucht
zeichengenau (`findByName`) und **bricht den Start ab**, wenn ein vorhandenes Profil allein in
der Schreibweise abweicht. Die Meldung nennt beide Formen. Der Abbruch ist das mildere Mittel -
er kostet einen Neustart mit korrigierter `.env`, waehrend ein ausgesperrter Admin keinen
Selbstbedienungsweg hat: Der Passwort-Reset holt das Passwort zurueck, nie den Namen.

Nach dem ersten Start sind die Werte entbehrlich: Beide Bootstraps sind idempotent und
setzen nichts zurueck - insbesondere wird ein geaendertes Passwort nicht ueberschrieben.

> Das Adminprofil entsteht bewusst **nicht** ueber eine Flyway-Migration. Der Name ist eine
> Eigenschaft der Installation, keine des Schemas: Eine Migration mit Platzhalter erzeugte
> bei gleicher Pruefsumme je Installation andere Daten, und der Name bliebe unveraenderlich
> in der Git-Historie stehen.

### Lesen der Audit-Logs

```
docker exec -it fubo_db_dev psql -U <DB_USER> -d <DB_NAME> -P pager=off \
  -c "SELECT zeitpunkt, aktion, details FROM profil.audit_log ORDER BY id DESC LIMIT 40;"

```

## Fehleranalyse im Betrieb

Alle Aufrufe in diesem Abschnitt **lesen nur**. Sie laufen auf dem Pi im Verzeichnis der
Compose-Datei. Container: `fubo_backend` (Anwendung) und `fubo_db` (Datenbank; lokal heisst sie
`fubo_db_dev`). `<DB_USER>` und `<DB_NAME>` sind die Werte `DB_USER` und `DB_NAME` aus der
`.env`.

> **Die Ausgaben enthalten Spielernamen.** Nicht in Issues, Commits oder diese Datei
> kopieren - das Repository ist öffentlich.

Zeitstempel stehen in der Datenbank als `TIMESTAMPTZ`; die Abfragen rechnen sie mit
`AT TIME ZONE 'Europe/Berlin'` in Ortszeit um. `termin.datum`/`.uhrzeit` sind bereits
Ortszeit.

### Anwendungslog

```
# Push: Versandläufe, Antworten der Push-Dienste, An- und Abmeldungen von Geräten
docker logs fubo_backend --since 26h 2>&1 \
  | grep -E "Erinnerung zu Termin|Absage zu Termin|Abonnement|Push-Dienst|Push an|Versandfrist|VAPID"

# Verlauf eines einzelnen Abonnements oder Spielers (Id einsetzen)
docker logs fubo_backend --since 720h 2>&1 | grep -E "Abonnement <ABO_ID> |Spieler <SPIELER_ID> "
```

`--since` akzeptiert relative Angaben (`2h`, `26h`, `720h`). **Das Log reicht nur bis zum
letzten Neustart des Containers zurück**, also höchstens bis zum letzten Deployment.

| Logzeile | Bedeutung |
|---|---|
| `Erinnerung zu Termin … versandt: x Empfaenger, y Geraete, z angenommen` | Der Erinnerungsauftrag lief für diesen Termin. Er läuft **genau einmal je Termin**. `z < y` heisst: Mindestens ein Gerät wurde nicht erreicht, die Zeilen davor nennen es |
| `Abonnement … ist beim Push-Dienst erloschen (410)` / `(404)` | Die Adresse ist beim Browserhersteller **endgültig** ungültig. Das Gerät braucht ein neues Abonnement (in der App abmelden und neu einrichten) |
| `Der Push-Dienst hat Abonnement … nicht bedient (429/5xx)` | Vorübergehender Fehler. Die Nachricht wird nicht wiederholt; ab fünf in Folge wird das Abonnement deaktiviert |
| `Der Push-Dienst hat unsere Berechtigung abgelehnt (401/403)` | Fehler beim VAPID-Schlüssel, nicht beim Gerät. Betrifft alle Empfänger |
| `Push-Abonnement fuer Spieler … angelegt oder aufgefrischt` | Die App hat beim Start ihr Abonnement gemeldet. Ein deaktiviertes wird dabei wieder aktiv |
| Keine `Erinnerung zu Termin`-Zeile, obwohl der Termin im Vorlauf liegt | Entweder gab es keine Empfänger (dann keine Zeile, kein Fehler) oder der Auftrag lief nicht - siehe Abfragen 1 und 5 unten |

### Datenbank

Aufruf jeweils als:

```
docker exec -i fubo_db psql -U <DB_USER> -d <DB_NAME> -P pager=off -c "<Abfrage>"
```

**1. Geräte und ihre Besitzer** - alle Push-Abonnements mit Spielernamen. Für nur die
erreichbaren Geräte vor `ORDER BY` die Zeile `WHERE a.deaktiviert_am IS NULL AND s.push_erwuenscht`
ergänzen.

```sql
SELECT a.id AS abo, a.spieler_id AS spieler, s.name, a.geraet_bezeichnung AS geraet,
       a.erstellt_am        AT TIME ZONE 'Europe/Berlin' AS erstellt,
       a.letzter_versand_am AT TIME ZONE 'Europe/Berlin' AS letzter_versand,
       a.fehlversuche,
       a.deaktiviert_am     AT TIME ZONE 'Europe/Berlin' AS deaktiviert,
       s.push_erwuenscht
  FROM profil.push_abo a
  JOIN profil.spieler  s ON s.id = a.spieler_id
 ORDER BY s.name, a.id;
```

| Spalte | Lesart |
|---|---|
| `deaktiviert` leer | Gerät ist erreichbar, sofern `push_erwuenscht` gesetzt ist |
| `deaktiviert` gesetzt | Nach `404`/`410` oder fünf Fehlversuchen. Mehrere Zeilen je Spieler mit alten, deaktivierten Adressen sind normal |
| `letzter_versand` | Letzte Nachricht, die der Push-Dienst **angenommen** hat - keine Zustellbestätigung |
| `geraet` | Schätzung aus dem `User-Agent` (Browser und Plattform), kein Gerätemodell |

**2. Erinnerung zu einem Termin** - wurde vermerkt, und wann?

```sql
SELECT id, datum, uhrzeit, status,
       push_erinnerung_am AT TIME ZONE 'Europe/Berlin' AS erinnert_am
  FROM spieltag.termin
 WHERE datum = DATE '<JJJJ-MM-TT>';

SELECT push_aktiv, push_erinnerung_stunden FROM configs.app_config;
```

`erinnert_am` leer, obwohl `datum + uhrzeit − push_erinnerung_stunden` mehr als fünf Minuten
zurückliegt, heisst: Der Auftrag lief nicht (Abfrage 5). Gesetzt heisst: Er lief - auch wenn es
keine Empfänger gab.

**3. Empfänger der Erinnerung, jetzt ausgewertet** - dieselbe Bedingung wie im Server
(`PushAboRepository#SQL_EMPFAENGER_ERINNERUNG`). Sie zeigt den heutigen Stand, nicht den zum
Zeitpunkt des Laufs.

```sql
SELECT a.id AS abo, s.name
  FROM profil.push_abo a JOIN profil.spieler s ON s.id = a.spieler_id
 WHERE a.deaktiviert_am IS NULL AND s.aktiv AND s.rolle <> 'ADMIN' AND s.push_erwuenscht
   AND NOT EXISTS (SELECT 1 FROM spieltag.teilnahme t
                    WHERE t.termin_id = <TERMIN_ID> AND t.spieler_id = s.id)
 ORDER BY a.spieler_id, a.id;
```

**4. Push-Läufe im Protokoll** (Aufbewahrung 30 Tage)

```sql
SELECT zeitpunkt AT TIME ZONE 'Europe/Berlin' AS zeitpunkt, aktion, entitaet_id, details
  FROM profil.audit_log
 WHERE aktion IN ('PUSH_ERINNERUNG_VERSANDT', 'PUSH_ABSAGE_VERSANDT',
                  'KONFIG_GEAENDERT', 'TERMIN_GEAENDERT')
 ORDER BY zeitpunkt;
```

**5. Laufen die geplanten Aufträge?** Alle `@Scheduled`-Aufträge teilen sich einen Thread;
hängt einer, stehen alle. Ein Termin, der seit mehr als 35 Minuten läuft und noch `GEPLANT` ist,
ist das sichtbarste Zeichen dafür. Erwartet: keine Zeile.

```sql
SELECT id, datum, uhrzeit, status
  FROM spieltag.termin
 WHERE status = 'GEPLANT'
   AND (datum + uhrzeit) < (now() AT TIME ZONE 'Europe/Berlin') - interval '35 minutes';
```

### Vorgehen bei „Push-Nachricht nicht erhalten“

1. Abfrage 2: Ist der Termin vermerkt? Wenn nicht, Abfrage 5.
2. Log: Zeile `Erinnerung zu Termin …` bzw. `Absage zu Termin …` suchen und die Zeilen direkt
   davor auf `erloschen`, `nicht bedient` oder `Berechtigung abgelehnt` prüfen.
3. Abfrage 1 für den Spieler: Hat er ein aktives Abonnement, und liegt `letzter_versand` beim
   Zeitpunkt des Laufs?
   - **ja** - der Push-Dienst hat angenommen; die Ursache liegt auf dem Gerät
     (Akkuoptimierung, stummgeschaltete Benachrichtigungen, „Nicht stören“).
   - **nein, deaktiviert** - das Gerät muss in der App abgemeldet und neu eingerichtet werden.
   - **kein Abonnement** - das Gerät ist unter einem anderen Spieler angemeldet (Abfrage 1
     ohne Filter) oder nie eingerichtet worden.

Eine verpasste Erinnerung wird nicht nachgeholt: Der Vermerk am Termin verhindert einen
zweiten Lauf, und ihn zurückzusetzen schickte die Nachricht an **alle** Empfänger erneut.
