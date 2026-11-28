# Context Handoff – FuBo Backend (Server)

> Übergabedokument für den Server-Agenten. Ergänzt `/PRJ_FuBo/harness/CONTEXT_HANDOFF.md`
> (Gesamtstand) um den serverseitigen Anteil. Systemprompt: `AGENT_SERVER.md`.
> Gesamtspezifikation: `/PRJ_FuBo/harness/AGENT.md`.
>
> **Repository:** eigenständig mit Wurzel in `server/` (`FuBo-Server`, GitHub, **öffentlich**).
> **Kein Monorepo** – das Frontend liegt getrennt (`FuBo-Client`). `PRJ_FuBo/` und
> `PRJ_FuBo/harness/` sind bewusst **nicht** versioniert. Gearbeitet wird auf `dev`.
>
> **Dieses Dokument beantwortet drei Fragen:** *Was steht?*, *Was ist entschieden und darf nicht
> versehentlich rückgängig gemacht werden?*, *Was fällt dem Nächsten auf die Füsse?* Alles andere
> ist ausgelagert:
> - **Verbindliche Regeln** → `AGENT_SERVER.md` (Systemprompt, wird ohnehin gelesen)
> - **Herleitung und Schritt für Schritt** → `harness/tmp/S<n>_UMSETZUNG.md`, für den
>   Algorithmusteil von S5 zusätzlich `harness/tmp/S5_ALGORITHMUS.md`
> - **Historie** → Git und `harness/archive/`. Vorfassung:
>   `CONTEXT_HANDOFF_SERVER_2026-11-28_v32_Absagen.md` (Stand vor dem Kontingent nach Absage), davor
>   `CONTEXT_HANDOFF_SERVER_2026-11-06_v31_Punktsummen.md` (Stand vor den Absagen), davor
>   `CONTEXT_HANDOFF_SERVER_2026-11-05_v30_Springer.md` (Stand vor den Punktsummen im manuellen Lauf), davor
>   `CONTEXT_HANDOFF_SERVER_2026-11-03_v29_Entfernen-abgesagter.md` (Stand vor dem Springer), davor
>   `CONTEXT_HANDOFF_SERVER_2026-10-31_v28_Gast-absagen.md` (Stand vor dem Entfernen abgesagter Termine), davor
>   `CONTEXT_HANDOFF_SERVER_2026-10-24_v27_Pi-Dateien.md` (Stand vor „Gast absagen"), davor
>   `…_v26_Teilnahmepruefung.md` (Stand vor den Pi-Dateien
>   aus S9), davor `…_2026-10-18_v25_A18-Automatisch-abgesagt.md` (Stand vor der
>   Teilnahmeprüfung am Team-Generator), davor
>   `…_2026-10-04_v24_S9-Namensbestaetigung.md` (Stand vor dem automatischen
>   Wechsel auf `ABGESAGT`), davor `…_v23_S9-Paket1.md` (Stand vor der Namensbestätigung),
>   davor `…_v22_S8-verdichtet.md` (Stand vor S9); die vollständige
>   Chronik von S8 samt der sieben Abweichungen von der Anleitung und der fünf Weggabelungen trägt
>   `CONTEXT_HANDOFF_SERVER_2026-09-15_v21_S8-Abschnitte1-11.md`;
>   letzte Langfassung mit allen Herleitungen `…_v14_S4-abgeschlossen.md`
>
> **Verdichtet am 31.08.2026 und erneut am 25.09.2026.** Beim zweiten Mal ist die S8-Chronik
> entfallen: Sie beantwortete nach dem grünen Lauf keine der drei Fragen mehr. Was aus ihr
> tragend war, steht jetzt in 6.2 und 6.3.
>
> Was hier steht, steht **nur** hier. Wird eine Festlegung zur Architekturregel, wandert sie
> nach `AGENT_SERVER.md` und **verschwindet hier** – sonst laufen beide auseinander.

## Stand: 28.11.2026

**S0 bis S8 sind abgeschlossen und verifiziert.** Alles bis S8 ist auf `dev` committet (18 Commits
für S8), **nicht gepusht**.

**S9 hat begonnen – Paket 1 ist gebaut, verifiziert und am 03.10.2026 auf `dev` committet (vier
Commits, nicht gepusht):** Abhängigkeiten auf
**Spring Boot 4.1.1** plus zwei Sicherheits-Overrides (`tomcat.version` 11.0.26,
`jackson-bom.version` 3.1.7), dazu `Dockerfile` und `.dockerignore` auf der Repo-Wurzel.
`./mvnw clean verify` lief am 03.10.2026 mit dem neuen Stand grün: **483 Fälle in 34 Klassen**,
ohne Fehlschlag. Der Probebau des Images lief durch; das JAR (`app-server-1.0.0.jar`) trägt die
Zielversionen nachweislich. Denis' Versionsanhebung `0.0.1-SNAPSHOT` → `1.0.0` steht als eigener
Commit davor. **Nächster Schritt liegt bei Denis:** `dev` nach `main` mergen – der Pi baut `main`.

**Neu am 28.11.2026 – Eine Absage aus der Besetzung öffnet das Kontingent (A15, Entscheidung des
Entwicklers).** Gemeldeter Fall: neun Zusagen bei `minTeilnehmer = 8`, Teams eingeteilt, ein Gast fällt
weg (eigene Absage oder `gast-absagen`); der Client zeigt „veraltet", aber `kontingentGenerierung.uebrig`
bleibt `0`. Das war die Regel vom 22.10.2026, kein Defekt. **Jetzt** steigt `kontingent_version` auch
bei der Absage einer Zusage, die unmittelbar davor **in der Besetzung** stand (Position bis
`max_teilnehmer`) – eigene Absage, `gast-absagen` und Sperren (je Termin); die Absage eines Wartenden,
Wiederholungen und eine Absage ohne vorherige Zusage öffnen nicht. Anleitung
`harness/tmp/KONTINGENT_BESETZUNG_UMSETZUNG.md` (gitignoriert). **Vertrag nicht brechend** – nur
Beschreibungen (sechs Stellen laut Anleitung, dazu `kontingentGenerierung`), Client-Kopie
byte-identisch. Gebaut: `Rueckmeldungsergebnis` (domain, `oeffnetKontingent()`),
`GastAbsageErgebnis` mit `ABGESAGT_AUS_BESETZUNG`/`ABGESAGT_WARTEND` statt `ABGESAGT`, CTE `reihe` in
`SQL_RUECKMELDUNG_SPIELER`/`_GAST`/`SQL_GAST_ABSAGEN`, `TerminRepository#versionenErhoehenFuerSperrung`
(umbenannt aus `teilnehmerVersionErhoehenFuerSpieler`, eigene Anweisung `SQL_VERSIONEN_SPERRUNG`; die
Skillwert-Anweisung zählt jetzt ohne Schalter), die Weichen in `TeilnahmeService` und
`TerminService#sperrungNachtragen`; die KONTINGENT_ERSCHOEPFT-Meldung nennt „Besetzung". Entscheidungen
in 6.2, Regeln in `AGENT_SERVER.md`, „Teilnehmer-Version und Kontingent-Version".
**Verifiziert:** alle neuen und geänderten SQL-Anweisungen **wörtlich aus den Quellen** gegen
PostgreSQL 16 mit `V001`–`V017` ausgeführt, die Dienstweichen in Python nachgebaut – 11 von 11 Fällen
grün; **Gegenprobe** ohne die neuen Weichen: die sechs Besetzungsfälle scheitern, die fünf übrigen
bleiben grün. `TeilnahmeRepository` und `TeilnahmeService` gegen Stubs mit JDK 21 kompiliert, alle
geänderten Dateien fehlerfrei geparst, Klammer-/Import-/Kollisionsprüfung über 267 Dateien ohne
Befund. **`./mvnw clean verify` bei Denis am 28.11.2026: grün, 602/37** (aus den Surefire-Berichten
gelesen, 0 Fehlschläge) – Zahlen und Klassen wie vorab gezählt.
**Tests:** +5 in `TeamGeneratorTests` (Besetzung, Warteschlange, Nachrücker, Gast aus Besetzung/
Warteschlange, Restkontingent aus der Besetzung), +1 in `TerminControllerTests` (Absage ohne Zusage);
geändert wurden die bisherigen Gegenfälle (`eineAbsageOeffnetDasKontingentNicht` →
`eineAbsageAusDerBesetzungOeffnetDasKontingent`, `nurEineNeueZusage…` → `dieKontingentVersionFolgtDerBesetzung`,
`sperrenOeffnetDasKontingentNicht` → `…NurInDerBesetzung`, dazu drei Erwartungen). Erwartet:
**602 Fälle in 37 Klassen** (596 + 6, nachgezählt), **grün am 28.11.2026**. Auf `dev` committet, nicht
gepusht.
**Version 1.1.0** (Denis, 28.11.2026): `pom.xml` und `info.version` in `fubo-api.json` (Client-Kopie
byte-identisch nachgezogen). Minor-Stufe, weil neue Funktion ohne brechende Vertragsänderung. **Die Regel
„1.1.0 nie wieder vergeben" vom 05.11.2026 ist damit aufgehoben**; tragfähig, weil das Tag auf dem Pi
entfernt ist – vor dem Bau trotzdem `docker image ls fubo-backend` prüfen (S9, 10, „Release 1.1.0").

**Neu am 06.11.2026 – Absagen an den Client (A10).** Anforderung von Denis: Neben der Zahl der Zusagen
sollen auch die Absagen samt Namen an den Client gehen, äquivalent zu den Zusagen; der Client zeigt sie auf
Admin- und User-Dashboard in der Terminansicht. **Vier Weggabelungen**, alle am 06.11.2026 entlang der
Empfehlung entschieden (6.2): Zahl `absagen` in jedem Termin, Namen nur in der Einzelansicht
(`teilnehmerliste.absagen`); alphabetisch; gesperrte Profile ausgeblendet; Gäste mit Kennzeichen.
**Umsetzung:** Rumpf der Terminabfragen in `TerminRepositoryImpl` mit `LEFT JOIN profil.spieler` und
`count(*) FILTER (WHERE NOT tn.zusage AND (tn.spieler_id IS NULL OR s.aktiv))`; `TerminEintrag`,
`TerminUebersicht` und `TerminDetails` mit `absagen`; `TeilnahmeRepository#findeAbsagen` (gleiche Bedingung,
`ORDER BY anzeige_name, tn.id`); neue Typen `Absageeintrag` (Domäne) und `AbsageEintrag` (DTO);
`Teilnehmeruebersicht` und `Teilnehmerliste` um `absagen` erweitert. **Keine Migration.** **Vertrag:** additiv,
zwei neue Pflichtfelder und das Schema `AbsageEintrag`, weiter 46 Endpunkte (4.1). Regeln: `AGENT_SERVER.md`,
A10 sowie Punkte 8 und 9. Bruno nachgezogen.
**Verifiziert:** Die drei Abfragen (Liste, Einzelansicht, Absagen) liefen mit `V001`–`V017` gegen PGlite: Zahl
gleich Listenlänge, gesperrtes Profil fehlt, alphabetisch, kein Termin doppelt durch den zweiten Join, leerer
Termin `0` und leere Liste. Domänentypen, DTOs und beide Repositorys sind mit JDK 21 gegen Stubs **übersetzt**;
`TeilnahmeService` und die Tests nur bis auf fehlende Bibliotheken geprüft (keine eigenen Symbol- oder
Typfehler). **Ausgeführt ist nichts mit Spring-Kontext.** Fallstrick dabei: zwei Hilfsdateien, die sich nur in
der Gross-/Kleinschreibung unterschieden, überschrieben sich auf dem macOS-Dateisystem – die Übersetzung fand
es. Erwartet: **596 Fälle in 37 Klassen** (591 + 5, nachgezählt); **der Lauf bei Denis am 06.11.2026 war
grün (596/37)**. Auf `dev` committet zusammen mit der Version **1.0.1** (Denis), nicht gepusht.

**Neu am 05.11.2026 – Releasenummer 1.0.0 (Denis, `d9f530d`).** `pom.xml` und `info.version` in `fubo-api.json` stehen auf 1.0.0, auf dem Pi läuft bis zum nächsten Deployment `fubo-backend:1.1.0` – die Nummer sinkt. Für Build, Laufzeit und Flyway ohne Folgen; für die Tags auf dem Pi gelten drei Regeln (vorhandenes altes `1.0.0` entfernen, Klon vor dem Bau prüfen, **1.1.0 nie wieder vergeben**), festgehalten in `harness/tmp/S9_DEPLOYMENT.md`, Abschnitt 10, „Sinkende Versionsnummer". *Die dritte Regel ist am 28.11.2026 aufgehoben – 1.1.0 ist der Release mit der Kontingentregel.*
*Nachtrag 06.11.2026:* Das Deployment vom 05.11. lief mit dem alten Tag in der Compose-Datei und baute den
neuen Stand unter `fubo-backend:1.1.0`; das Image vom 31.10. existiert nicht mehr. Ein Rollback geht damit nur
über einen Neubau eines älteren Commits plus Sicherung. **Nächster Release: 1.0.1** (06.11.2026, mit den
Absagen) – die Nummer 1.1.0 bleibt ausgelassen (*aufgehoben am 28.11.2026*, siehe dort). Ablauf in S9, Abschnitt 10, „Verlauf am 05.11.2026".

**Neu am 05.11.2026 – Punktsummen je Team und Kategorie im manuellen Lauf (A24).** Anforderung von
Denis: `POST /admin/teams/generieren` soll je Kategorie die Gesamtpunkte jedes Teams zeigen,
`differenzTeamstaerke` darf entfallen. **Zwei Weggabelungen**, beide am 05.11.2026 entlang der Empfehlung
entschieden (6.2): Summen **ohne den Springer**; Schlüssel sind die **Kategorieschlüssel** als Map
(`ANGRIFF`, …), ungewichtete Ganzzahlen. **Umsetzung:** `Teamergebnis#gesamtpunkte(team)` summiert
die Skillwerte der Aufstellung je aktiver Kategorie (jede Kategorie mit `0` vorbelegt, Springer
übersprungen); `ManuelleEinteilung` trägt `gesamtpunkteTeamA` und `gesamtpunkteTeamB` statt
`differenzTeamstaerke`. Keine Migration, die Spalte `differenz_teamstaerke` bleibt Gütemaß in der
Datenbank, steht aber in keiner Antwort mehr. **Vertrag:** brechend für den Adminbildschirm (Feld
entfällt, zwei Pflichtfelder neu), neues Schema `Kategoriepunkte`, weiter 46 Endpunkte (4.1). Regeln:
`AGENT_SERVER.md`, A24 und „Datenschutz in DTOs". Bruno nachgezogen.
**Verifiziert:** nur Struktur und Zählung – `ManuelleGenerierungTests` hat Spring-Kontext und ist
**nicht übersetzt und nicht ausgeführt** – vorab nur die kontextfreien Klassen mit JDK 21 übersetzt und
`gesamtpunkte` mit Springer geprüft. Erwartet: **591 Fälle in 37 Klassen** (590 + 1, nachgezählt);
**der Lauf bei Denis am 05.11.2026 war grün (591/37)**. Auf `dev` committet (drei Commits, nicht gepusht).

**Neu am 03.11.2026 – Springer statt Auswechselspieler, Ausgleich je Kategorie (A20a, A20b).**
Anforderung von Denis: (1) Das Balancing soll für jede Kategorie möglichst ausgeglichen sein. (2) Bei
ungerader Zahl ist statt des Schwächsten ein zufälliger Teilnehmer **Springer**, `ZULETZT_ANGEMELDET`
bleibt; der Springer wechselt zum Gegner, sobald sein aktuelles Team trifft. Eine Datenbankänderung
war nach Möglichkeit zu vermeiden. **Fünf Weggabelungen**, alle am 03.11.2026 entlang der Empfehlung
entschieden (6.2): Zielfunktion „Engpass zuerst, dann Summe"; Springer als Spalte in `V017`; er beginnt
beim schwächeren Grundteam; im Vertrag bleiben die Feldnamen, nur der Enumwert wechselt; der Springer
bekommt für seinen Termin keine Bilanz. **Umsetzung:** `Zielfunktion#engpass` und `#bewertung`
(lexikografisch in einer Zahl), Auswahl in beiden Verfahren nach der Bewertung, `HEURISTIK` nimmt weiter
nach der Summe an; `Teamrechner` bestimmt bei ungerader Zahl zuerst den Springer
(`SpringerErmittlung`, ersetzt `AuswechselErmittlung`; `Springerwahl` ersetzt `Bankkandidat` und
`Bankentscheid`), rechnet die übrigen ohne ihn und setzt ihn ins schwächere Team; gespeichert in
`team_zuteilung.springer`, gelesen ohne Modus und ohne Seed (`Generierungskopf` ohne `seed`,
`Zuteilungszeile` ohne Stärke und Meldezeit); `BilanzRepository` mit `NOT tz.springer` auf beiden
Ebenen. **`V017`** schreibt `SCHWAECHSTER_UEBERZAHL` zu `ZUFAELLIG` um (mit `version + 1`), setzt die
neue Vorgabe und Constraint und legt `team_zuteilung.springer` samt `uq_team_zuteilung_springer` an.
**Vertrag:** brechend nur über den Enumwert (4.1); Beschreibungen nachgezogen, weiter 46 Endpunkte.
Bruno nachgezogen. Regeln: `AGENT_SERVER.md`, A20a, A20b, A21 und „Teamgenerator" samt neuem Abschnitt
„Springer"; Datenmodell Punkt 25; Messungen und Herleitung in `harness/tmp/springer/HERLEITUNG.md`
(gitignoriert, wie die übrigen Anleitungen).
**Verifiziert:** `TeamverfahrenTests` und `TeamrechnerTests` (28 Fälle) **mit JDK 21 übersetzt und
ausgeführt** – gegen Stubs für JUnit, AssertJ, Spring-Annotationen und SLF4J –, 28 grün, zwei
Mutationsproben schlagen an. `V001`–`V017` und das neue SQL liefen gegen PGlite. **Nicht übersetzt und
nicht gelaufen:** alles mit Spring-Kontext. Erwartet: **590 Fälle in 37 Klassen** (571 + 19,
nachgezählt). Erster Lauf bei Denis: 589 grün, eine veraltete Testerwartung (Seed-Version nach `V017`),
behoben; **der Wiederholungslauf war grün (590/37)**. Auf `dev` committet (vier Commits), von Denis nach
`main` gemergt und gepusht. *Nachtrag 05.11.2026:* `harness/tmp/springer/` liegt nach dem Umzug des
Projektordners nicht mehr unter `server/harness/tmp/`.

**Neu am 31.10.2026 – abgesagte Termine entfernen, auch mit Rückmeldungen und Teams (A19).**
Anforderung von Denis: Der Admin soll abgesagte Termine entfernen können, unabhängig davon, ob schon
Teilnehmer eingetragen sind oder Teams generiert wurden. **Umsetzung:** `TerminService#entfernen` ruft
`istReferenziert` nur noch auf, wenn der Status **nicht** `ABGESAGT` ist; `GEPLANT` und `ABGESCHLOSSEN`
bleiben bei `409 TERMIN_IN_VERWENDUNG`. **Annahme, die Denis nicht ausdrücklich bestätigt hat:** Die
Lockerung gilt nur für `ABGESAGT` – ein geplanter Termin mit Rückmeldungen wird weiter erst abgesagt und
dann entfernt. Der Grund, warum die Kaskade hier ungefährlich ist: Ein abgesagter Termin hat kein
Ergebnis (`ErgebnisService` verlangt `ABGESCHLOSSEN`, Absagen gibt es nur aus `GEPLANT`), die Bilanz bleibt
also unberührt; deshalb gibt es bewusst keine zweite Prüfung auf `ergebnis`. **Protokoll:** Die
Rückmeldungen verschwinden mit, darum trägt `TERMIN_ENTFERNT` zusätzlich `teilnahmen`, `zusagen` und
`generierungen` (flach, nur Zahlen, vor dem `DELETE` gelesen über das neue
`TerminRepository#verwendung` und den Record `Terminverwendung`). `AuditAktion` bleibt bei **32**,
`Fehlercode` bei **39** (die Meldung von `TERMIN_IN_VERWENDUNG` ist unverändert). Vertrag (nicht brechend:
es entfällt nur eine Ablehnung), Javadoc, `AGENT_SERVER.md` (Regel 5) und Bruno sind nachgezogen; die
Beschreibung des Absagens im Vertrag sagt nicht mehr „ein Termin wird nie gelöscht". **Drei neue Fälle:**
`TerminVerwaltungControllerTests` +2 (abgesagt mit Spieler, Gast und Absage → `204`, Zeilen weg, Zeitpunkt
frei, Protokollzahlen; abgeschlossen mit Teilnahme → weiter `409`), `TeamGeneratorTests` +1 (erst `409` mit
Lauf, nach der Absage `204`; Lauf, Zuteilungen und Kontingent weg, Zuteilungen anderer Termine bleiben).
Erwartet: **571 Fälle in 36 Klassen** (568 + 3). **Nicht kompiliert, nicht gelaufen** – derselbe Grund wie
zuvor (kein JDK 25, Maven Central gesperrt, kein Docker); geprüft wurden nur Klammerbilanz, Vertrag
(JSON lädt, kein `nullable`) und die Testzahl. **Am 01.11.2026 von Denis committet** (`39a64fe`, `39e13a7`,
`09b4784`, nicht gepusht); ein Ergebnis des Laufs ist hier nicht festgehalten. `harness/tmp/S4_UMSETZUNG.md` (Herleitung
vom 30.08.2026) trägt die alte Regel weiter und ist bewusst unverändert. Zu „Gast absagen" (`3425c20`, nicht
gepusht): Denis meldete die Verifikation danach als erfolgreich.

**Neu am 24.10.2026 (zweiter Auftrag) – Gast absagen und Gast-Stufe für den Admin (A7, A12, A17).**
Anlass: Ein Gast ohne Sitzung kann nicht mehr absagen, und der Admin sah in der Teilnehmerliste nicht,
welche Stufe er mit `gast-stufe` korrigiert. Vorlage war `harness/tmp/SERVER_ANFRAGE_GAST_ABSAGEN.md`
(Client-Agent). **Teil 1:** `POST /admin/teilnahme/gast-absagen` (`GastAbsageRequest{terminId, gastName}`,
`204`, idempotent; `404 INHALT_NICHT_GEFUNDEN` bei unbekanntem Termin oder ohne Gast-Teilnahme, `409
TERMIN_GESCHLOSSEN`): setzt `zusage = false`, Stufe und `gemeldet_am` bleiben, **nur
`teilnehmer_version` steigt**, Audit `GAST_ABGESAGT` (`AuditAktion` damit **32**), Gastsitzung und
Gastplatz bleiben unberührt. Nie für Spieler. **Teil 2:** optionales Feld `gastStufe` in
`TeilnehmerEintrag`, nur für `ADMIN` und nur bei Gästen, sonst fehlt der Schlüssel. **Abweichung vom
Anfragetext:** keine; die Anfrage bat um Meldung vor der Umsetzung, Denis hat den Vorschlag
(Feld in der bestehenden Liste, Regel anpassen) am 24.10.2026 bestätigt. Gebaut: `GastAbsageRequest`,
`GastAbsageErgebnis`, `TeilnahmeRepository#gastAbsagen` (eine CTE entscheidet über
Idempotenz), `TeilnahmeService#gastAbsagen`, Controllermethode, `mitGastStufe` durch
`uebersicht`/`findeZusagen`, die Entscheidung allein in `TerminService#einzelnLesen`. Regeln:
`AGENT_SERVER.md`, „Skill-Geheimhaltung" (neue Ausnahme) und „Rückmeldung und Warteschlange" 7, 9, 10.
Vertrag und Bruno (46 Endpunkte, neuer Request „Gast absagen") sind nachgezogen. **Verifiziert:** Das
neue SQL (Absage-CTE in vier Zuständen, erweiterte Übersicht für Admin und Nicht-Admin) lief gegen
PGlite (PostgreSQL-WASM) mit den echten Migrationen `V001`–`V016`; Klammerbilanz der geänderten
Dateien ist geprüft. **Nicht kompiliert, nicht gelaufen** – kein JDK 25, Maven (Maven Central ist
gesperrt) und Docker. **14 neue Fälle:** `TerminVerwaltungControllerTests` +10, `TeilnehmerlisteTests`
+3, `TeamGeneratorTests` +1, dazu zwei Stellen in `SecurityConfigTests`. Erwartet: **568 Fälle in 36
Klassen** (554 + 14, mit `grep -c '^\s*@Test\s*$'` nachgezählt). Inzwischen committet (`3425c20`).

**Neu am 24.10.2026 – S9: die Pi-Dateien liegen vor (nicht auf dem Pi erprobt).** In
`PRJ_FuBo/harness/assets/Deployment/` sind `docker-compose.yml` (Dienste `fubo_db`, `fubo_backend`) und
`nginx.conf` (Server-Block `tunnel-fubo-server.denis-kim.dev`) ergänzt; der Kopfkommentar von
`server/Dockerfile` trägt die Pi-Voraussetzungen, **funktional ist das Dockerfile unverändert**.
Compose-Datei und `nginx.conf` liegen ausserhalb des Repositories und sind nicht versioniert
(Sicherungen der Vorfassungen in `PRJ_FuBo/harness/archive/`); das `Dockerfile` liegt im Repository
und ist auf `dev` geändert, **nicht committet**. Geprüft wurde `docker compose config`, `nginx -t`
samt Gegenprobe und ein nginx-Funktionstest (23/23) – **kein Bau des Images, kein Lauf auf dem Pi,
kein echter Docker-DNS.** Entscheidungen in 6.2; Einzelheiten und Befunde in `S9_DEPLOYMENT.md`
(4.3, 5, 5.1e, 12).

**Nachgetragen am 24.10.2026 nach einer Prüfung – eine Codeänderung, nicht committet, nicht gelaufen.**
`CorsConfig#pruefeOrigin` bricht den Start ab, wenn ein Eintrag von `fubo.cors.allowed-origins` einen
unaufgelösten Platzhalter enthält oder keine Origin ist, und die Allowlist steht im Startlog. Anlass:
Der Kommentar in `application.yml` versprach einen Startabbruch, den es nicht gab – fehlte
`FUBO_CORS_ALLOWED_ORIGINS`, lief die Anwendung mit `${FUBO_CORS_ALLOWED_ORIGINS}` als Origin an, und
nur der Browser scheiterte. Neu ist `CorsConfigTests` (6 Fälle, ohne Spring-Kontext); die Logik ist
mit JDK 21 nachgebaut und gegen 16 Werte geprüft, die Klassen gegen Platzhalter-Typen übersetzt –
**ein echter Lauf steht aus.** Erwartet: **554 Fälle in 36 Klassen** (548 + 6, mit
`grep -c '^\s*@Test\s*$'` nachgezählt). Ausserdem lesen beide FuBo-Dienste die `.env` mit
`env_file … format: raw`: In der Standardform ersetzte Compose ein `$` im Wert still.

**Neu am 04.10.2026 – Bestätigung der Namensänderung (A22, Ergänzung des Haupt-Entwicklers).** Die
Änderung des Admin-Anmeldenamens verlangt eine Bestätigungs-PIN per E-Mail: `POST /admin/name/aendern`
prüft den Namen, speichert ihn am Vorgang und verschickt die PIN (`202`), `POST /admin/name/bestaetigen`
übernimmt ihn (`204`). Neu sind `V015` (`profil.name_aenderung`), ein Endpunkt, drei Fehlercodes, zwei
Audit-Aktionen und die Testklasse `AdminNamensaenderungTests`; die sechs bisherigen Namensfälle sind
aus `ZugangsdatenControllerTests` dorthin umgezogen. **Auf `dev` committet (`52c08e7`, `5caccef`, nicht
gepusht);** ein grüner Lauf ist hier nicht festgehalten – erwartet waren **493 Fälle in 35 Klassen**. **Für den Client
brechend** (4.1); Entscheidungen in 6.2, Regeln in `AGENT_SERVER.md`, „Zugangsdatenpflege" Punkt 5.

**Neu am 18.10.2026 – Automatisch abgesagt statt abgeschlossen (A18, Ergänzung des
Haupt-Entwicklers).** Erreicht ein Termin 30 Minuten nach Beginn die Mindestzahl an Zusagen nicht
und hat der Admin ihn nicht abgesagt, setzt der Auftrag ihn auf `ABGESAGT` statt auf
`ABGESCHLOSSEN`. Betroffen sind `TerminRepositoryImpl#abgelaufeneAbschliessen` (eine einzige
`UPDATE … CASE … RETURNING`-Anweisung), `TerminService#abgelaufeneAbschliessen` (liest die Mindestzahl
bei jedem Lauf) und der neue Record `AutomatischerAbschluss`. **Dazu in demselben Wurf:**
`GET /termine/lesen` hat ohne `ab` jetzt keine Untergrenze und liefert alle Termine ab dem ältesten
– bis dahin galt „ab heute". **Kein neuer Endpunkt, kein neuer Fehlercode, keine Migration;** der
Vertrag ist textlich nachgezogen (`TerminStatus`, `/ergebnis/erfassen`, `/termine/lesen`). **Gebaut und
gegen PostgreSQL 16 von Hand geprüft – der Testlauf steht aus, nichts ist committet.** Erwartet:
**496 Fälle in 35 Klassen**, nachgezählt (+1 in `TerminControllerTests`, +2 in
`TerminVerwaltungControllerTests`). Regeln: `AGENT_SERVER.md`, A18 und „Termine" Punkt 8; für den
Client 4.1.

**Neu am 22.10.2026 – Team-Generator nur für Teilnehmer, Absagen öffnen das Kontingent nicht (A15,
Fehlerbericht aus dem Test).** Zwei Befunde: (1) `POST /teams/generieren` prüfte nur die Anmeldung –
auch Angemeldete ohne Zusage oder nach einer Absage konnten generieren. (2) Eine Absage setzte das
Kontingent der anderen zurück, weil ein einziger Zähler (`teilnehmer_version`) zugleich das
Veraltet-Kennzeichen *und* den Kontingentschlüssel trug. **Jetzt:** Generieren dürfen nur der Admin
und Teilnehmer mit Zusage an diesem Termin (sonst `403 KEINE_ZUSAGE`, neuer Fehlercode); das
Kontingent öffnet sich ausschliesslich über den neuen Zähler `kontingent_version` (`V016`) – bei
**neuer Zusage, Skill-Änderung und Gast-Stufen-Änderung**, nie bei Absage oder Sperren (**seit dem
28.11.2026 geändert:** eine Absage aus der Besetzung öffnet, siehe dort). Betroffen: `TeamGenerierungService` (`pruefeBerechtigung`), `TeilnahmeRepository`
(`hatZugesagt`; `rueckmeldungSpieler/-Gast` liefern jetzt `neue_zusage` aus einer CTE),
`TerminRepository` (vier Methoden statt zwei), `KontingentRepository`, `TeilnahmeService`,
`TerminService#skillaenderungNachtragen` (umbenannt). **Für den Client brechend** (4.1).
**Gebaut, SQL gegen PostgreSQL 16 von Hand geprüft (Migration samt Vorbelegung, beide CTE-Upserts,
`hatZugesagt`); der Testlauf steht aus; auf `dev` committet, nicht gepusht** – in der Umgebung dieser Arbeit liefen
weder JDK 25 noch Maven noch Docker. Erwartet: **513 Fälle in 35 Klassen**, nachgezählt (+15 in
`TeamGeneratorTests`, +1 in `SpielerControllerTests`, +1 in `TerminControllerTests`). Regeln:
`AGENT_SERVER.md`, A15 und „Teilnehmer-Version und Kontingent-Version".

**Neu am 22.10.2026 (zweiter Auftrag) – Restkontingent in der Termin-Einzelansicht (A15).** Der
Client muss die Schaltfläche „Teams generieren" sperren können, bevor der Lauf in
`409 KONTINGENT_ERSCHOEPFT` endet. `GET /termine/{terminId}/lesen` liefert dafür das Feld
`kontingentGenerierung { erlaubt, uebrig }` oder `null` (Pflichtfeld mit nullbarem Wert, **additiv**;
nur in `TerminDetails`, nicht in `TerminUebersicht`). `null` heisst: Die Sitzung darf nicht
generieren (weder Admin noch Zusage) oder der Termin ist nicht `GEPLANT`. Gebaut:
`Restkontingent` (domain), `KontingentGenerierung` (dto), `KontingentRepository#verbraucht`,
`TeamGenerierungService#restkontingentLesen` (teilt sich `darfGenerieren` und `akteur` mit
`generieren()`), `TerminMitTeilnehmern`/`TerminDetails` je ein Feld mehr, `TerminService#einzelnLesen`.
**Nicht gebaut, nicht geprüft:** Testlauf, Build – in der Umgebung dieser Arbeit fehlen JDK 25, Maven
und Docker; die Fälle sind gelesen und gegen die Hilfsmethoden der Klasse abgeglichen, nicht
ausgeführt. Erwartet: **528 Fälle in 35 Klassen** (+15 in `TeamGeneratorTests`). Auf `dev`
committet (`6ba3e3c`, `a834be0`, `1d3d095`), nicht gepusht.
Regeln: `AGENT_SERVER.md`, A15, Unterpunkt „Restkontingent in der Einzelansicht"; für den Client 4.1.

**Neu am 22.10.2026 (dritter Auftrag) – Neue Läufe mischen die Teams durch (A15, Teamgenerator).**
Auftrag: Ein neuer Durchlauf soll die Teams neu durchmischen und die Einteilung trotzdem möglichst
ausgeglichen halten. Vorher wählte der Seed nur unter den *exakt* gleich guten Aufteilungen; bei
einem eindeutigen Optimum lieferte jeder Lauf dieselben Teams. **Jetzt zieht der Seed unter allen
Aufteilungen mit `Kosten ≤ Optimum + 1 Punkt der höchstgewichteten Kategorie`, und die aktuelle
Einteilung des Termins ist ausgeschlossen** (A/B vertauscht zählt als gleich; Fallback beste
Alternative; bei n = 2 entfällt der Ausschluss). Auch der erste Lauf und der manuelle Lauf (A24, dort
ohne Ausschluss) ziehen aus dem Band. **Keine Feldänderung im Vertrag, nur andere Ergebnisse**; der
gespeicherte `differenz_teamstaerke` ist nicht mehr zwingend das Minimum. Gebaut:
`BisherigeAufteilung` (domain), `Teamverfahren#berechne(…, BisherigeAufteilung)` (die alte
Signatur bleibt als `default`), `Zielfunktion#durchmischungsband` (`BAND_PUNKTE = 1`),
zweistufiges `ExhaustivVerfahren` (Optimum, dann Reservoir-Auswahl), `HeuristikVerfahren` mit
Kandidaten aus Restart-Bestwerten und Einzeltausch-Nachbarn, `Teamrechner`-Überladung,
`TeamGenerierungRepository#findeAktuelleTeams`, `TeamGenerierungService#bisherigeAufteilung`.
Regeln: `AGENT_SERVER.md`, „Durchmischung". **Das Band ist klein, und das ist bekannt:** Gemessen
(Python-Nachbau) liegen bei `+1` in zehn Läufen im Mittel nur 2,5 bis 2,9 verschiedene
Einteilungen vor; `+3` brächte 3,7 bis 5,9, aber 1,3 bis 1,6 Punkte Mehrkosten im Mittel. Der
Entwickler hat `+1` gewählt; `BAND_PUNKTE` ist der einzige Regler.
**Verifiziert:** Die reinen Algorithmusfälle (`TeamverfahrenTests`, 16 Fälle) sind **wirklich
ausgeführt** worden – JDK 21 mit Hilfsklassen statt JUnit/AssertJ, 16 von 16 grün; eine
Mutationsprobe (Ausschluss entfernt) liess die Fälle erwartungsgemäss scheitern. **Nicht kompiliert
und nicht ausgeführt:** `TeamGeneratorTests` (+3 Integrationsfälle), `TeamGenerierungService` und
`TeamGenerierungRepository` – es fehlen Spring, Testcontainers und Docker; geprüft sind
Klammerbilanz und Durchsicht. Erwartet: **538 Fälle in 35 Klassen** (528 + 7 in `TeamverfahrenTests`
+ 3 in `TeamGeneratorTests`, nachgezählt). Auf `dev` committet (`903d81b`, `31da302`, `6981a74`), nicht gepusht.

**Neu am 22.10.2026 (vierter Auftrag) – Ergebnis erfassen nur durch Eingeteilte und Admin (A21).**
Anlass: `POST /ergebnis/erfassen` nahm den Eintrag jeder angemeldeten Sitzung an, auch eines Gastes,
der nicht mitgespielt hat. Weil der erste Eintrag gilt, nur der Admin korrigiert und die Bilanz aller
Eingeteilten daraus neu entsteht, setzte ein Aussenstehender das endgültige Ergebnis. **Jetzt dürfen
nur der Admin und die Eingeteilten der aktuellen Einteilung** (Team A, Team B, Auswechselspieler;
`USER` wie `GAST`) eintragen, alle anderen bekommen **`403 NICHT_EINGETEILT`** (neuer Fehlercode,
damit **39**). Reihenfolge: `404` → `409 TERMIN_NICHT_ABGESCHLOSSEN` → `409 KEINE_EINTEILUNG` →
`403 NICHT_EINGETEILT` → `409 ERGEBNIS_VORHANDEN`. **Brechend für den Client**, aber ohne neues Feld:
Der Client leitet die Berechtigung aus `teams.teamA`/`teams.teamB` der Einzelansicht und der Rolle ab
(Eintrag mit eigenem Namen und passendem `gast`-Wert; im Vertrag zugesichert). Gebaut:
`Fehlercode#NICHT_EINGETEILT`, `TeamGenerierungRepository#istEingeteilt`, die Prüfung in
`ErgebnisService#erfassen`. Korrektur, Audit und Bilanz unverändert. Maßgeblich ist die **aktuelle**
Einteilung, auch wenn sie `veraltet` ist; wer nur in einer abgelösten stand, ist nicht eingeteilt.
Regeln: `AGENT_SERVER.md`, A21, „Erfassen dürfen …".
**Nicht gebaut, nicht geprüft:** Testlauf, Build – kein JDK 25, Maven, Docker und keine Spring-Jars in
der Umgebung; geprüft sind Klammerbilanz, JSON und Durchsicht gegen die Hilfsmethoden der Klasse.
**Neue Tests** in `ErgebnisControllerTests` (+10, ein Fall ersetzt: `gastDarfErfassen` erfasste mit
einem nicht eingeteilten Gast und ist jetzt `eingeteilterGastDarfErfassen`). Erwartet: **548 Fälle in
35 Klassen** (538 + 10). Nicht committet.

| Gegenstand | Stand |
|---|---|
| Vertrag `fubo-api.json` | **46 Endpunkte** (S8 brachte sechs, die Namensbestätigung einen, „Gast absagen" einen) |
| Datenmodell | **20 Tabellen**, `V001`–`V017` (`V016`: `termin.kontingent_version`, 22.10.2026; `V017`: `team_zuteilung.springer` und `ZUFAELLIG`, 03.11.2026) |
| Konfiguration | **14 Pflichtfelder** im Voll-Update |
| `Fehlercode` | **39** Werte (neu: `NICHT_EINGETEILT`, davor `KEINE_ZUSAGE`) |
| `AuditAktion` | **32** Werte (neu: `GAST_ABGESAGT`) |
| Tests | **483 Fälle in 34 Klassen** zuletzt grün dokumentiert; nach Namensbestätigung, A18- und A15-Änderung nachgezählt **513 in 35**, mit dem Restkontingent **528 in 35**, mit der Durchmischung **538 in 35**, mit der Erfassungsberechtigung **548 in 35**, mit der CORS-Prüfung **554 in 36**, mit „Gast absagen" **568 in 36** (laut Denis grün), mit dem Entfernen abgesagter Termine **571 in 36**, mit dem Springer **590 in 37, grün am 03.11.2026** – der erste Lauf über alle Zwischenstände seit dem 03.10.2026, sie sind damit verifiziert; mit den Punktsummen **591 in 37, grün am 05.11.2026**; mit den Absagen **596 in 37, grün am 06.11.2026**; mit dem Kontingent nach Absage **602 in 37, grün am 28.11.2026**; **acht Klassen ohne Spring-Kontext** (6.3) |
| Bruno-Collection | alle 46 Endpunkte, acht Ordner (`~/Documents/bruno/fubo_server`, unversioniert; am 24.10.2026 um „Gast absagen" ergänzt – die frühere Angabe „99 Requests" liess sich nicht nachzählen, es liegen 78 Request-Dateien vor) |
| Plattform | **Spring Boot 4.1.1**, Tomcat 11.0.26 und Jackson 3.1.7 per Override (S9, 03.10.2026) |

**Was S8 gebracht hat:** Web Push nach RFC 8030/8291/8292 **ohne Fremdbibliothek**, mit
JDK-Bordmitteln. Sechs Endpunkte (fünf unter `/push/`, `POST /admin/push/test` für den
Probeversand), `V014` mit `profil.push_abo` samt Personenschalter
`spieler.push_erwuenscht`, Einmalvermerk `termin.push_erinnerung_am` und den beiden
Konfigurationsfeldern `push_aktiv`/`push_erinnerung_stunden`. Zwei Versandanlässe: der
Erinnerungsauftrag an offene Rückmeldungen (alle fünf Minuten) und die Terminabsage über
**drei** Auslöserpfade. Die Verschlüsselung ist gegen **RFC 8291, Anhang A** geprüft – byteweise,
als Testfall in `PushVerschluesselungTests`.

**Der einzige Prüfpunkt, den nichts anderes ersetzt.** Ein Push-Dienst nimmt auch eine falsch
verschlüsselte Nachricht mit `201` an; der Browser bekommt sie und kann sie nicht öffnen. Es gibt
keinen Fehlerkanal, kein Protokoll und keinen Statuscode dafür. **Wer an `Nutzlastverschluesselung`,
`P256` oder `VapidJwtErzeuger` etwas ändert, prüft gegen Anhang A** – nicht gegen ein Gerät, und
erst recht nicht gegen die Antwort des Dienstes.

**Offen sind der Testlauf, Handarbeit und S9:**

1. ~~**Testlauf und Commit der A18- und A15-Änderung**~~ – **erledigt am 03.11.2026: 590/37 grün**, alles committet; die Integrationsfälle der Durchmischung sind damit erstmals gelaufen. Ursprünglich erwartet **590/37** (571 davon vor dem Springer, 568 davon vor dem Entfernen abgesagter Termine, 554 davon vor „Gast absagen", 548 davon vor der CORS-Prüfung, 538 vor der Erfassungsberechtigung, 528 vor der Durchmischung, 513 vor dem Restkontingent; **die Integrationsfälle der Durchmischung sind nie gelaufen**)
   (Namensbestätigung, automatische Absage und Teilnahmeprüfung zusammen; die neue Migration
   `V016` läuft dabei gegen PostgreSQL 17 im Testcontainer – dort ist sie noch nicht gelaufen). Danach für die Namensbestätigung
   eine Handprüfung mit echter Mail (Bruno: „Anmeldenamen aendern" → PIN nach `namePin` →
   „Anmeldenamen bestaetigen"), anschliessend `ADMIN_NAME` in der `.env` nachziehen.
2. **Fünf Handprüflisten** – `S4_UMSETZUNG.md` 11.1, `S5_UMSETZUNG.md` 13.1, `S6_UMSETZUNG.md` 8.1,
   `S7_UMSETZUNG.md` 8.1, `S8_PUSH_UMSETZUNG.md` 13.1, dazu die drei Punkte zur Gastverwaltung aus
   6.4. Alle brauchen eine laufende Anwendung und werden in einem Zug abgearbeitet. **Bei S7 mit
   besonderer Vorsicht:** Dort gehen echte Mails raus – vorher `halle_email` auf eine eigene
   Adresse setzen.
3. **S9: Härtung und Deployment** (14 h), Anleitung `harness/tmp/S9_DEPLOYMENT.md`. Paket 1
   (Abhängigkeiten, Dockerfile) steht; seit 24.10.2026 liegen auch Compose-Ergänzung, nginx-Block und
   Dockerfile-Kommentar für den Pi vor (nicht erprobt). Offen sind der **Client-Hostname**
   (`S9_DEPLOYMENT.md` 12, Punkt 11), die Prüfung der Memory-Cgroup auf dem Pi, Erstinbetriebnahme,
   Backup und API-Doku. Gebaut wird auf dem Pi der aktuelle Stand von `main`.
4. **Client-Track informieren.** Der Vertrag steht bei 46 Endpunkten; die Push-Zeilen in 4.1 sind
   seit dem Commit in `fubo-api.json` **verbindlich** und nicht mehr Vorausschau. **Neu (24.10.2026,
   additiv):** `POST /admin/teilnahme/gast-absagen` und das Feld `gastStufe` (nur Adminsitzung) – 4.1. **Dazu die brechende
   Änderung am Namenswechsel** – sie trifft C4 (Admin-Zugang), bevor es begonnen ist.
   **Dazu zwei Verhaltensänderungen ohne Schemaänderung** (4.1): Ein Termin kann ohne Zutun des Admins
   `ABGESAGT` werden, und `/termine/lesen` ohne `ab` liefert auch vergangene Termine.
   **Dazu die brechende Änderung am Team-Generator (22.10.2026):** neuer Fehlercode `KEINE_ZUSAGE`
   (`403`) an `POST /teams/generieren`; die Schaltfläche nur für Teilnehmer mit Zusage und den
   Admin zeigen; nach einer Absage steht kein neuer Lauf offen. Auch `Fehlercode` im Client-Enum
   um `KEINE_ZUSAGE` ergänzen.
   **Dazu die brechende Änderung am Springer (03.11.2026):** `AuswechselModus` kennt
   `ZUFAELLIG` statt `SCHWAECHSTER_UEBERZAHL` (Client-Enum und Konfigurationsformular); in den Teams
   ist `auswechselspieler` jetzt der Springer, das Team mit ihm ist das in Überzahl, und Einteilungen von
   vor dem 03.11.2026 zeigen keinen.
   **Dazu die brechende Änderung am manuellen Lauf (05.11.2026):** `ManuelleEinteilung` trägt
   `gesamtpunkteTeamA` und `gesamtpunkteTeamB` (Schema `Kategoriepunkte`, Map Kategorieschlüssel →
   Punkte) statt `differenzTeamstaerke`. Der Client zeigte das Feld seit dem 24.10.2026 ohnehin nicht an;
   nach dem Kopieren des Vertrags den Typ neu erzeugen. Ob `AdminTeams` die Summen anzeigt, entscheidet
   der Client (beschriften über `GET /admin/skills/lesen`).
   **Dazu die Absagen (06.11.2026, additiv):** `absagen` (Zahl) in `TerminUebersicht`/`TerminDetails` und
   `teilnehmerliste.absagen` (Schema `AbsageEintrag`: `anzeigeName`, `gast`) in der Einzelansicht. Anzeige auf
   Admin- und User-Dashboard in der Terminansicht (Anforderung von Denis). Beide Felder sind Pflicht – Mocks
   und Testdaten im Client brauchen sie.

**Zwei Dinge vor jedem Lauf:** Docker muss laufen (`docker info`), und es ist `./mvnw clean verify`,
nicht nur `verify` – `target/classes` vergisst nichts.

---

## 1. Kontext

Serverseitige Bereitstellung der FuBo-Logik über eine abgesicherte JSON-API: Profile und Skills,
Termine und Teilnahmen, Teamgenerierung, Ergebniserfassung, Auth/Session, Hallenmodus und
Push-Benachrichtigungen. Datenhaltung in PostgreSQL 17 (drei Schemas). Zugang über zentrale PIN,
danach Namensidentität. Rollen ADMIN, USER, GAST.

## 2. Techstack & Architektur (Server)

- Java 25, Spring Boot 4, Maven. PostgreSQL 17 (Schemas `profil`, `spieltag`, `configs`), Flyway.
- Testcontainers + JUnit; `spring-boot-starter-mail` (Bestätigungs-PIN, Hallenabsage).
- Hosting: Raspberry Pi 5, Docker/Compose, Nginx (Reverse-Proxy), Cloudflared-Tunnel
  (`assets/Deployment/`). Ein Zweit-Pi mit anderem Setup muss möglich bleiben.
- **Abhängigkeiten:** `actuator`, `data-jpa`, `flyway` (+ `flyway-database-postgresql`),
  `security`, `validation`, `webmvc`, `mail`, `postgresql`; im Test die `*-test`-Starter,
  `spring-boot-testcontainers`, `testcontainers-postgresql`. **Kein Cache-Starter** – der
  `CacheManager` entsteht von Hand aus `spring-context`. **Keine Push-Bibliothek** – Web Push
  läuft über `java.security`, `javax.crypto` (`KDF`/`HKDFParameterSpec`, final in JDK 25) und
  `java.net.http.HttpClient`.
- **Konfiguration:** `spring.config.import=optional:file:./.env[.properties]`,
  `jpa.hibernate.ddl-auto=validate`, `open-in-view=false`,
  `flyway.schemas=profil, spieltag, configs`, `flyway.validate-migration-naming=true`,
  `server.forward-headers-strategy=NATIVE`, `fubo.zeitzone=Europe/Berlin`, Actuator auf `health`
  beschränkt. Die Demodaten-Location steht **nur** in `src/test/resources/application.yml`.
- Architekturregeln und das vollständige Datenmodell: `AGENT.md` (maßgeblich) und
  `AGENT_SERVER.md`.

## 3. Wichtige Entscheidungen (serverrelevant)

Vollständige Liste in `CONTEXT_HANDOFF.md`, Abschnitt 3. Serverseitig besonders relevant:

- Opaker, serverseitig gespeicherter Session-Token im HttpOnly-Cookie; nur SHA-256-Hash in der
  DB; Zwei-Timer-Modell; zweistufiger Login über `stage` mit Token-Rotation.
- Eine PostgreSQL-Instanz mit drei Schemas; Skills in eigener Tabelle (`spieler_skill`),
  Kategorien data-driven in `skill_kategorie`.
- Skill-Skala 0–6; Torwart mit `gewicht = 0.30` und Wertebereich 0–3. `-1`-Ausreisser der
  Referenzdaten wird beim Import zu `0`.
- Zwei austauschbare Team-Algorithmen (`EXHAUSTIV`, `HEURISTIK`) mit identischer Zielfunktion
  und Datengrundlage; das Kontingent öffnet sich ausschliesslich über `kontingent_version` (neue
  Zusage, Skill-, Gast-Stufen-Änderung und seit dem 28.11.2026 eine Absage aus der Besetzung –
  nie die Absage eines Wartenden), das Veraltet-Kennzeichen hängt an
  `teilnehmer_version`; neuer Seed je Lauf.
- Genau ein Admin (partieller Unique-Index); Gast-Obergrenze über feste `gast_slot`-Datensätze.
- Status ONLINE/OFFLINE wird aus aktiven Sessions abgeleitet.
- **Web Push ohne Fremdbibliothek** (14.09.2026): `nl.martijndwars:web-push` 5.1.2 zieht Bouncy
  Castle und drei weitere Abhängigkeiten nach; die drei RFCs sind mit Bordmitteln in rund 300
  Zeilen umsetzbar und gegen Anhang A prüfbar. **Das VAPID-Schlüsselpaar ist ein
  Betriebsgeheimnis** und steht ausschliesslich in Umgebungsvariablen, nie in
  `configs.app_config` – jene Tabelle wird über einen Admin-Endpunkt gelesen und geschrieben.

## 4. Schnittstelle zum Frontend (Vertrag)

**Maßgeblich ist `server/fubo-api.json`** – OpenAPI 3.1 in JSON auf der Repo-Wurzel und damit
mitversioniert. **Bei Abweichungen gilt die Datei, nicht dieses Dokument.**

**Umfang: 46 Endpunkte** (Landkarte in 6.1). Aufgenommen wird nur, was umgesetzt ist. **S9 bringt
keine** – es ist Härtung und Deployment; der 45. kam am 04.10.2026 mit der Bestätigung der
Namensänderung, der 46. am 24.10.2026 mit „Gast absagen". Kernpunkte: REST/JSON, getrennte Origins mit
CORS-Allowlist (`allowCredentials`), HttpOnly-Session-Cookie, `401`/`403`-Semantik, DTOs ohne
Skillwerte für USER und GAST, Belegtstatus zum Pollen, einheitliches Fehler-JSON nach RFC 9457.

**Nullbarkeit steht als Typunion, nie als `nullable: true`.** Die Datei ist 3.1, dort ist
`nullable` kein Schlüsselwort – ein Generator ignoriert es kommentarlos, und der Client bekäme
einen nicht-nullbaren Typ für ein Feld, das `null` sein kann. Am 12.09.2026 an vier Stellen aus
S5 gefunden und behoben; die Regel steht seither in `AGENT_SERVER.md`. **Wer vor dem 12.09.
generiert hat, generiert neu.**

### 4.1 Was der Client-Track wissen muss

**Eine Tabelle statt einer Meilensteinchronik.** Jede Zeile ist eine Stelle, an der eine
naheliegende Annahme falsch ist. Wann sie dazukam, steht in Git.

**Formulare und Schreibpfade**

| Punkt | Bedeutung für den Client |
|---|---|
| **Acht brechende Änderungen** | `anmeldename` in `AdminLoginRequest`, vollständige `skills` in `SpielerAnlegenRequest`, `auswechselModus`, `hallenModusAktiv` (13.09.), – seit S8 – `pushAktiv` und `pushErinnerungStunden` im Konfigurations-Voll-Update, – seit dem 04.10.2026 – der **zweistufige Namenswechsel** und – seit dem 03.11.2026 – der Enumwert **`ZUFAELLIG` statt `SCHWAECHSTER_UEBERZAHL`** in `auswechselModus` (der alte Wert liefert `400`). Die ersten sechs und der achte liefern sonst `400`. **Der siebte scheitert nicht laut:** `/admin/name/aendern` antwortet weiter mit einem Erfolgscode (`202`), ändert aber nichts mehr – ein Client ohne zweiten Schritt zeigt „gespeichert", und der alte Name bleibt |
| `hallenModusAktiv`, `pushAktiv` | **Pflichtfelder, kein stillschweigendes `false`.** Wer sie weglässt, bekommt `400` mit dem Schlüssel im Block `felder` – sonst schaltete ein Client, der das Feld nicht kennt, die Funktion bei jedem Speichern ab. Beide sind deshalb `Boolean` und nicht `boolean`; bei Zahlenfeldern übernimmt das `@Min` dieselbe Aufgabe |
| `/admin/config/aendern` | **Voll-Update**: vorher `lesen`, dann alle **vierzehn** änderbaren Felder samt `version` zurückschicken. `halleAbsageVorlageEffektiv` gehört **nicht** dazu – nur lesbar |
| `/admin/ergebnis/korrigieren` | ebenfalls **Voll-Update** mit `version` – auch das unveränderte Feld mitschicken. Grund ist `deutlich`: Bei einem `boolean` wäre „weggelassen" nicht von `false` zu unterscheiden |
| `/admin/name/aendern` → `/admin/name/bestaetigen` | **zweistufig seit dem 04.10.2026.** Der erste Aufruf antwortet `202` und schickt eine fünfstellige PIN an die Adresse des Admins; der Name ist danach **noch nicht** geändert. Der zweite nimmt nur `{ bestaetigungsPin }` – **keinen Namen**. Nach `202` also ein PIN-Feld anzeigen (fünf Ziffern, 15 Minuten gültig, fünf Versuche) und auf die Mail hinweisen. Die Sitzung bleibt in beiden Schritten bestehen; der neue Name gilt ab dem nächsten Login |
| `/admin/termin/aendern` | **feldweise**, anders als die beiden darüber. Weglassen heisst „nicht ändern"; `ort: ""` leert den Ort. Ein Körper ohne jedes zu ändernde Feld liefert `400` |
| `DATEN_VERALTET` (`409`) | heisst **„neu laden und erneut speichern", nicht „Eingabe falsch"**. Gilt für Konfiguration, Termine und Ergebnisse. Die `version` kommt aus dem jeweiligen `lesen` – beim Ergebnis auch aus der Antwort des Erfassens |
| `/admin/gast/freigeben` | genau eines von `slotIds` und `alle`. Leerer Körper `400`, nicht „alle". Der Aufruf **meldet aktive Gäste ab**; vorher nachfragen |
| Genannte, aber ungültige Auswahl (A24) | wird **abgelehnt**, nicht still gefiltert: unbekannte oder gesperrte Id `400`, Adminprofil `409 PROFIL_GESCHUETZT` |

**Dreiwertige Felder – ein `if (feld)` ist hier immer falsch**

| Punkt | Bedeutung für den Client |
|---|---|
| `eigeneRueckmeldung` | `true` zugesagt, `false` abgesagt, `null` noch nicht gemeldet |
| `sitzungGueltig` in `GastPlatzInfo` | `true` lebende Sitzung, `false` verwaister Platz, `null` freier Platz. Ein `if` behandelt den freien wie den verwaisten – der Unterschied ist gerade der Punkt |
| `teams` in `TerminDetails` | `null` heisst „noch nicht generiert" und ist kein Fehler. `veraltet: true` heisst „noch anzeigen, aber nicht mehr aktuell" |
| `ergebnis` in `TerminDetails` | `null` heisst „noch nicht erfasst" – der Normalzustand jedes Termins bis zum Abpfiff. **Unabhängig von `teams`:** Eine Einteilung ohne Ergebnis ist der Regelfall, ein Ergebnis ohne Einteilung kann es nicht geben |
| `korrigiertAm` im `Ergebnis` | `null` heisst „nie korrigiert". Es führt **keine Historie** – jede weitere Korrektur überschreibt den Wert |
| `halleAbgesagtAm` in `TerminDetails` | `null` heisst „noch keine Absage an den Hallenbetreiber" – der Normalzustand. Gesetzt heisst: **Knopf ausblenden**, Zeitpunkt anzeigen. Der Wert belegt den Versand, nicht die Zustellung |
| `kontingentGenerierung` in `TerminDetails` | **Neu seit 22.10.2026.** `{ erlaubt, uebrig }` oder `null`; ein Pflichtfeld, der Schlüssel fehlt nie. **`null` ist nicht `uebrig = 0`:** `null` heisst „diese Sitzung darf hier nicht generieren" (weder Admin noch Zusage) oder „Termin nicht `GEPLANT`" – Schaltfläche ausblenden. `uebrig = 0` heisst „Kontingent verbraucht" – **Schaltfläche sperren**; eine neue Zusage, Skill-Änderung, Gast-Stufen-Änderung oder – seit dem 28.11.2026 – eine Absage aus der Besetzung öffnet es wieder, die Absage eines Wartenden nicht. „Noch x von y Generierungen" ist `uebrig` von `erlaubt`. **Eine Anzeige, keine Sicherung:** Der Stand kann sich bis zum Klick ändern, der Server antwortet dann weiter mit `409 KONTINGENT_ERSCHOEPFT`. Nur in der Einzelansicht, **nicht** in der Termin-Liste. **Das Feld heisst im Vertrag `kontingentGenerierung`** – ein Client-Name wie `generierung.uebrig` ist dessen eigene Benennung |
| Ergebnisformular nur für Eingeteilte und Admin | **Seit 22.10.2026, ohne neues Feld.** Eingeteilt ist genau, wer in `teams.teamA` oder `teams.teamB` der Einzelansicht steht; der Springer ist dort Teil einer der beiden Listen (`auswechselspieler: true`). Der Client sucht den Eintrag mit **eigenem Namen und passendem `gast`-Wert** – die Kombination ist je Termin eindeutig. Der Admin braucht keinen Eintrag. Alle anderen sehen statt des Formulars einen Hinweis. Eine Anzeige, keine Sicherung: Durchgesetzt wird beim Eintrag. Fiele die Zusicherung (etwa durch Namenskollisionen), wäre ein boolesches `darfErgebnisErfassen` in `TerminDetails` der vorgesehene Ersatz |
| Wiederholtes Generieren | **Seit 22.10.2026 keine Feldänderung, aber anderes Verhalten:** Ein neuer Lauf mischt die Teams durch und liefert nie die bisherige Einteilung des Termins (A/B vertauscht zählt als gleich), solange der Teilnehmerkreis gleich bleibt. Die Auswahl ist klein – bei wenigen Spielern wechseln sich oft nur zwei bis drei Einteilungen ab. `differenzTeamstaerke` (Admin) ist nicht mehr zwingend das Minimum |

**Sitzung und Fehlerbehandlung**

| Punkt | Bedeutung für den Client |
|---|---|
| `X-FuBo-Kein-Refresh: true` | Anfragheader für Hintergrundaufrufe, die die Sitzung nicht verlängern sollen |
| `Retry-After` und `wartesekunden` | Restwartezeit beim `429` des PIN-Endpunkts; doppelt geführt, weil der Header cross-origin nicht lesbar wäre |
| `absolutGueltigBis` | zweiter Zeitpunkt in der Sitzungsauskunft. Nähert sich der Countdown ihm, hilft „Verlängern" nicht mehr |
| `KONTINGENT_ERSCHOEPFT` (`409`) | **kein `Retry-After`** – kein Zeitproblem, sondern ein Zustand. Er ändert sich, sobald jemand **neu zusagt**, jemand **aus der Besetzung absagt** (seit 28.11.2026) oder sich ein Skillwert oder eine Gast-Stufe ändert; **die Absage eines Wartenden ändert ihn nicht** |
| `NICHT_EINGETEILT` (`403`) | **Neu seit 22.10.2026**, nur bei `POST /ergebnis/erfassen`. Die Sitzung ist weder Admin noch in der aktuellen Einteilung des Termins eingeteilt (nur zugesagt – Warteschlange, Zusage nach dem Lauf –, abgesagt, nie gemeldet oder nur in einer abgelösten Einteilung). **Wiederholen hilft nicht, eine Zusage auch nicht** – Hinweis zeigen („Ein Ergebnis eintragen darf nur, wer in diesem Termin eingeteilt war.") und den Termin neu lesen. Kommt **vor** `ERGEBNIS_VORHANDEN`: Ein Nicht-Eingeteilter erfährt nicht, ob schon ein Ergebnis vorliegt. Kein Sitzungsproblem |
| `KEINE_ZUSAGE` (`403`) | **neu seit 22.10.2026:** Der Aufrufer ist weder Admin noch hat er für diesen Termin zugesagt (nie, wieder abgesagt oder nur an einem anderen Termin). Wiederholen hilft nicht. **Die Schaltfläche „Teams generieren" nur zeigen, wenn `eigeneRueckmeldung === true` oder die Rolle `ADMIN` ist.** Ein `403` ohne `code` kommt weiterhin von der Filterchain (`KEINE_BERECHTIGUNG`) – nicht verwechseln, `KEINE_ZUSAGE` ist **kein Sitzungsproblem** |
| `TEILNEHMER_GEAENDERT` (`409`) | jemand hat während des Laufs zu- oder abgesagt. **Unverändert wiederholbar**; der Lauf ist vollständig zurückgenommen, auch das verbuchte Kontingent |
| `ERGEBNIS_VORHANDEN` (`409`) | **kein Bedienfehler.** Nach dem Abpfiff tippen mehrere gleichzeitig; der Zweite soll „hat schon jemand erfasst" sehen und danach das vorhandene Ergebnis, nicht eine Fehlermeldung |
| `TERMIN_NICHT_ABGESCHLOSSEN` (`409`) | **nicht** `TERMIN_GESCHLOSSEN` – dort ist die Polarität umgekehrt. Warten hilft nur bei `GEPLANT` und nur, wenn der Termin die Mindestzahl erreicht hat: Der Abschluss folgt 30 bis 35 Minuten nach Beginn; darunter wird der Termin stattdessen `ABGESAGT`, und die Erfassung bleibt gesperrt |
| `PUSH_NICHT_KONFIGURIERT` (`503`) | „auf diesem Server nicht eingerichtet", **kein Fehler**. Betrifft `GET /push/schluessel/lesen` und `POST /admin/push/test`; die übrigen vier Push-Endpunkte antworten trotzdem `200`. Wiederholen hilft nie – den Bereich ausblenden |
| `NAME_PIN_FALSCH` (`401`) | **kein Sitzungsende** – eine vertippte PIN beim Namenswechsel, wie `ADMIN_PASSWORT_FALSCH` beim Passwortwechsel. `queryClient.ts` verzweigt bereits über `code`; der neue Wert fällt dort richtig **nicht** unter das Sitzungsende |
| `NAME_AENDERUNG_UNGUELTIG` (`409`) | heisst „neu anfordern": nichts angefordert, abgelaufen, eingelöst, durch eine neuere Anforderung entwertet oder fünf Fehlversuche. Eine neue Anforderung entwertet immer die vorige – es gilt nur die zuletzt versandte PIN |
| `NAME_AENDERUNG_GEDROSSELT` (`429`) | drei Anforderungen je Stunde und Adresse; `Retry-After` und `wartesekunden` wie beim Reset |

**Endgültiges – gehört in die Bestätigungsabfrage**

| Punkt | Bedeutung für den Client |
|---|---|
| `TerminStatus` | `GEPLANT`, `ABGESAGT`, `ABGESCHLOSSEN`. **Eine Absage ist endgültig** – kein Weg zurück nach `GEPLANT`, auch nicht bei der automatischen Absage unter der Mindestzahl |
| `/admin/termin/entfernen` | löscht endgültig; **ein abgesagter Termin immer** (samt Rückmeldungen, Läufen, Kontingenten), alle anderen nur ohne Verweise (`409 TERMIN_IN_VERWENDUNG`). **Der Weg zurück aus einer versehentlichen Absage** – ein abgesagter Termin belegt seinen Zeitpunkt weiter |
| **Ein Ergebnis lässt sich nicht löschen** | A21 sieht nur die Korrektur vor. Es gibt keinen Endpunkt dafür, und es wird keinen geben, ohne dass jemand ihn anfordert |
| **Eine versandte Hallenabsage lässt sich nicht zurücknehmen** | Es gibt keinen Endpunkt und keinen Weg, die Mail ungeschehen zu machen. Die Bestätigungsabfrage muss sagen, dass die Nachricht **sofort** hinausgeht |
| **Eine zugestellte Push-Nachricht ebenso nicht** | Deshalb gibt es für beide Versandanlässe **keinen** Endpunkt: Die Erinnerung läuft als Auftrag, die Absagenachricht hängt am Statuswechsel. Ein „jetzt erinnern"-Knopf wäre ein Knopf, der sich nicht zurücknehmen lässt |

**Wo die Reihenfolge zählt – und wo nicht**

| Punkt | Bedeutung für den Client |
|---|---|
| `teilnehmerliste` | Feld von `TerminDetails`, **kein eigener Endpunkt**. Bereits sortiert – **im Frontend nicht umsortieren**, sonst passt `position` nicht zur Anzeige |
| `absagen` / `teilnehmerliste.absagen` (seit 06.11.2026) | Zahl in jedem Termin, Namen nur in der Einzelansicht, **alphabetisch** (einen Absagezeitpunkt gibt es nicht). Aktive Spieler und Gäste (`gast: true`), **ohne gesperrte Profile**; die Liste ist so lang wie die Zahl. Kein `position`, kein `wartet`, keine `gastStufe` – auch nicht für den Admin. Wer erneut zusagt, steht beim nächsten Abruf in `teilnehmer` und reiht sich hinten ein |
| Warteschlange | **Eine erneute Zusage stellt hinten an.** Eine Absage lässt die Meldezeit unberührt |
| `teamA`/`teamB` | **keine Rangfolge**, darf frei sortiert werden |
| `SerieAngelegt` | nennt die erzeugten **und** die übersprungenen Zeitpunkte. Kollisionen lassen die Serie nicht scheitern; die zweite Liste muss angezeigt werden |
| Termin absagen und Halle absagen | **Ein Aufruf genügt:** `/admin/halle/absagen` sagt einen geplanten Termin mit ab. Zwei Aufrufe sind erlaubt und nach Fristende der einzige Weg – `/admin/termin/absagen` kennt keine Frist |

**Was der Server von selbst tut**

| Punkt | Bedeutung für den Client |
|---|---|
| `ABGESCHLOSSEN` | **setzt der Server 30 Minuten nach Terminbeginn selbst** (A18). Torwächter für Rückmeldungen ist aber die Uhrzeit, nicht der Status |
| `ABGESAGT` unter der Mindestzahl | **setzt der Server statt `ABGESCHLOSSEN`**, wenn 30 Minuten nach Beginn weniger Zusagen als `minTeilnehmer` vorliegen und der Admin nicht abgesagt hat (A18). **Ohne Push-Ereignis**, und der Status unterscheidet sie nicht von einer Admin-Absage. Der Admin kann weiterhin früher auf `ABGESCHLOSSEN` setzen, auch darunter |
| `TEAMS_FIXIERT` (`409`) | ab Terminbeginn, spätestens fünf Minuten nach Anpfiff. Verschiebt der Admin den Termin in die Zukunft, fällt es zurück |
| Sperren eines Profils | **nimmt dessen Zusagen für künftige Termine zurück** – die Teilnehmerliste wird kürzer, ohne dass jemand abgesagt hätte |
| Bilanz nach einer Korrektur | wird **gedreht, nicht addiert**. Die Zähler entstehen bei jeder Änderung neu aus den Ergebnissen; die Bilanzen anderer Termine bleiben unberührt |
| Erinnerung an offene Rückmeldungen | läuft **alle fünf Minuten** von selbst, für Termine innerhalb von `pushErinnerungStunden`. **Je Termin genau einmal** – der Vermerk steht vor dem Versand |
| Verschieben eines Termins | setzt `teams_fixiert` **und** den Erinnerungsvermerk zurück. Der Termin kann also eine zweite Erinnerung bekommen – an dieselben Nichtantworter, und das ist gewollt |
| Erloschene Abonnements | verschwinden nach **30 Tagen** im nächtlichen Aufräumlauf. Bis dahin belebt ein erneutes `abo/anlegen` dieselbe Zeile wieder |

**Zugang und Rollen**

| Punkt | Bedeutung für den Client |
|---|---|
| Termine für Gäste | `/termine/lesen`, `/termine/{terminId}/lesen` und `/termine/rueckmeldung` sind ab `PROFILE_AUTHENTICATED` erreichbar, **auch für `GAST`**. Bewertungen tragen sie nicht |
| `/termine/rueckmeldung` | **ein Endpunkt für beide Richtungen und beide Rollen.** Ein Gast schickt keinen Namen mit. Antwort ist `204` |
| `POST /teams/generieren` | **nicht** unter `/admin/` – die Filterchain lässt jede Sitzung durch, **generieren dürfen aber nur der Admin und Teilnehmer mit Zusage an diesem Termin**, auch ein `GAST` mit Zusage (A15, seit 22.10.2026; sonst `403 KEINE_ZUSAGE`). Wartende zählen mit |
| `POST /ergebnis/erfassen` | ebenso offen. „Der erste Eintrag gilt" ergibt nur einen Sinn, wenn mehrere es versuchen dürfen |
| `GET /bilanz/lesen` | liefert die **eigene** Bilanz, **ohne Id** – mit einer Id wäre es „fremde Bilanz lesen". Ein `GAST` bekommt dreimal `0`, kein Fehler |
| `POST /admin/teams/generieren` | **nur `ADMIN`** (A24), unterscheidet sich vom offenen Endpunkt **nur im Präfix**. Auswahl aus `/admin/user/lesen`; kein neuer Listenendpunkt |
| `bilanz` in `SpielerDetails` | die Bilanz **aller** Spieler, admin-only – aber **kein A12-Fall**: Sie ist Statistik, kein Skillwert |
| `/push/**` ist die **Ausnahme** von „jeder Angemeldete darf" | Ein `GAST` bekommt an allen fünf Pfaden `403` (A25d) – nicht `401` und keine leere Antwort. Die Push-Einstellungen gehören in der Gastansicht **ausgeblendet**, nicht deaktiviert angezeigt |

**Fristen und Vorlagen (S7)**

| Punkt | Bedeutung für den Client |
|---|---|
| `halleAbsageMoeglichBis` | Spätester Zeitpunkt der Absage, **immer gefüllt** – auch für vergangene, abgesagte und nicht konfigurierte Hallen. Ortszeit **ohne Zone**, Format `YYYY-MM-DDTHH:MM:SS`. Liegt er in der Vergangenheit, ist das Fenster zu |
| **Es gibt kein `halleAbsageMoeglich`** | Eine Berechtigungsaussage gehört nicht in ein rollenneutrales Antwortobjekt. Der Adminbildschirm rechnet sie selbst – **das blendet einen Knopf aus, es ist keine Sicherung.** Der Server lehnt unabhängig davon mit `409` ab |
| `halleAbsageVorlageEffektiv` | **Nur lesbar.** Zeigt, welchen Fliesstext der Server verwenden würde – die gepflegte Vorlage oder seinen Ersatz. **Gehört nicht in das Voll-Update**; dort wird er ignoriert |
| `hallenModusAktiv` | Hauptschalter, Vorgabe `false`. Steht er aus, ist der Absageknopf auszublenden – und der Server lehnt mit `409 HALLE_MODUS_INAKTIV` ab. **Bei ausgeschaltetem Modus kommt dieser Code auch für eine unbekannte Termin-Id**, nicht `404` |
| `HALLE_BEREITS_ABGESAGT` (`409`) | **kein Bedienfehler**, sondern die Antwort auf den Doppelklick. Oberfläche: „ist schon raus" plus Zeitpunkt |
| `VERSAND_FEHLGESCHLAGEN` (`503`) | Es bleibt **kein** Zustand zurück: kein Vermerk, ein geplanter Termin bleibt geplant, **und es geht auch keine Push-Nachricht hinaus**. Der Aufruf lässt sich unverändert wiederholen |
| **`TERMIN_NICHT_ABGESAGT` gibt es nicht** | Die Anleitung sah ihn vor; mit der Kopplung von Hallen- und Terminabsage gibt es den Zustand nicht mehr. Wer ihn im Client vorgesehen hat, nimmt ihn heraus |

**Zahlen, die anders heissen, als sie sind**

| Punkt | Bedeutung für den Client |
|---|---|
| Antwort des manuellen Laufs (A24) | **`200`, nicht `201`**, und **ohne `seed`** – es entsteht nichts. Das Ergebnis wird **nirgends gespeichert** und ist nach dem Verlassen der Seite weg. **Das gehört sichtbar auf den Bildschirm** |
| `algorithmType` / `auswechselModus` in der Antwort | können von der Konfiguration **abweichen** (Rückfall bei zu vielen Teilnehmern bzw. fehlender Meldezeit). Anzeigen, nicht ignorieren |
| `gesamtpunkteTeamA` / `gesamtpunkteTeamB` (seit 05.11.2026, ersetzen `differenzTeamstaerke`) | je **aktiver Kategorie** die **ungewichtete** Punktsumme des Teams, **ohne den Springer** – der steht zwar markiert in der Liste seines Startteams, ausgeglichen wurde aber ohne ihn. Schlüssel sind die Kategorieschlüssel (`ANGRIFF`, …), jede aktive Kategorie steht darin, auch mit `0`. Beschriften und sortieren über `GET /admin/skills/lesen`. Nur im Adminbildschirm |
| `maxTeilnehmer` im manuellen Lauf | **begrenzt, schneidet nicht ab** (`409 ZU_VIELE_TEILNEHMER`) |
| `deutlich` im `Ergebnis` | beschreibt die **Höhe, nicht den Ausgang** – ohne jeden Einfluss auf die Bilanz. Bei `sieger: "U"` unzulässig (`400`, Schlüssel `deutlichNurBeiSieg`); der Haken gehört dort ausgeblendet |
| `auswechselModus` ändern | wirkt ab dem **nächsten Lauf**; gespeicherte Einteilungen behalten ihren Springer (seit 03.11.2026; vorher änderte sich der angezeigte Auswechselspieler rückwirkend) |
| `empfaenger` im `Probeversand` | zählt **Geräte, nicht Personen** – es sind ja alle dieselbe. `0` heisst „auf diesem Konto ist kein Gerät angemeldet" |
| `zugestellt` im `Probeversand` | **keine Zustellbestätigung.** Web Push kennt keine; die Zahl sagt nur, wie viele Push-Dienste die Nachricht angenommen haben |

**Push-Benachrichtigungen (S8) – seit dem Commit in `fubo-api.json` verbindlich**

| Punkt | Bedeutung für den Client |
|---|---|
| **Zwei Schalter, nicht einer** | Der Personenschalter (`/push/einstellung/aendern`) gilt für **alle** Geräte des Spielers, der Widerruf (`/push/abo/entfernen`) nur für das aufrufende. Die Oberfläche bietet beide an und benennt den Unterschied – sonst entzieht der Nutzer die Browserberechtigung, und das Wiedereinschalten verlangt einen neuen Dialog |
| `GET /push/status/lesen` | liefert **nur die beiden serverseitigen Ebenen** (`anlageAktiv`, `pushErwuenscht`). Die Geräteebene liest der Client lokal über `pushManager.getSubscription()` – ein `GET` könnte das aufrufende Gerät nicht identifizieren, ohne die Endpoint-Adresse in die URL zu schreiben |
| `POST /push/abo/anlegen` | **bei jedem Anwendungsstart erneut aufrufen.** Der Aufruf ist über `endpoint_hash` idempotent und heilt genau den Fall, in dem der Server das Abonnement nach einem `410` deaktiviert hat, der Browser es aber noch führt. Er **setzt `fehlversuche` zurück** |
| Dieselbe Adresse, anderer Spieler | Die Zeile **wechselt den Eigentümer**. Der Unique-Constraint gilt global: Die Adresse identifiziert eine Browserinstallation, keine Person – auf einem geteilten Gerät bekäme sonst der Vorige weiter Nachrichten |
| Kein Anzeigename fürs Gerät | `geraet_bezeichnung` bestimmt der Server aus dem `User-Agent`, als Heuristik („Firefox auf Android"). Ein Eingabefeld dafür gibt es nicht und wird es nicht geben |
| `abo/entfernen` antwortet **immer** `200` | Eigene Adresse, unbekannte Adresse, fremde Adresse – dreimal `200`, und bei der fremden bleibt die Zeile stehen. Die Antwort beschreibt den erreichten **Zustand** des aufrufenden Geräts, nicht den Ausgang des Vorgangs |
| `vapidPublicKey` **nicht** ins Frontend einbauen | Er kommt aus `GET /push/schluessel/lesen`. Ein Wechsel des Paares entwertet **sämtliche** bestehenden Abonnements; dass der Client den neuen sofort bekommt, ist die Bedingung dafür, dass die Spieler erneut zustimmen können |
| Nichts kommt an, obwohl alles grün aussieht | **Drei Bedingungen gelten gleichzeitig.** Zwei stehen in `/push/status/lesen`, die dritte im Browser. Eine Meldung „keine Benachrichtigungen" ohne Angabe der Ebene schickt den Nutzer an die falsche Stelle |
| Abschalten wirkt auf **beide** Anlässe | Wer abschaltet, erfährt auch eine Terminabsage erst beim Öffnen der Anwendung. Darauf ist beim Abschalten **einmal** hinzuweisen; einen Schalter je Anlass gibt es bewusst nicht |
| Abschalten **löscht keine Abonnements** | Sonst verlangte das Wiedereinschalten einen neuen Browserdialog, auf jedem Gerät einzeln |
| iOS | Web Push erst ab 16.4 und **nur nach „Zum Home-Bildschirm"**. Auf dem iPhone ist A25(a) die technische Voraussetzung für A25(b); die Berechtigung ist aus einer Nutzergeste heraus zu erfragen |

**Gast absagen und Gast-Stufe für den Admin (24.10.2026) – additiv, nichts bricht**

| Punkt | Bedeutung für den Client |
|---|---|
| `POST /admin/teilnahme/gast-absagen` | Der Admin sagt für einen **Gast** ab, `{ terminId, gastName }`, Antwort `204`. Der Name steht **zeichengenau** wie in `teilnehmer[].anzeigeName` (nur Randleerzeichen werden entfernt). **Für Spieler gibt es das nicht** – ihr Anzeigename trifft nie (`404`) |
| Idempotent | Hat der Gast schon abgesagt, kommt ebenfalls `204`. Die Oberfläche darf die Liste unbedenklich neu laden, auch nach einem Doppelklick |
| Fehler | `404 INHALT_NICHT_GEFUNDEN` (Termin unbekannt **oder** keine Zusage dieses Gastes; `detail`: „Für diesen Termin liegt keine Zusage dieses Gastes vor."), `409 TERMIN_GESCHLOSSEN` (abgesagt, abgeschlossen oder begonnen), `400` bei leerem oder über 40 Zeichen langem Namen |
| Wirkung | Der Gast verschwindet aus `teilnehmer`, alle dahinter rücken auf. `teilnehmerVersion` steigt, eine vorhandene Einteilung wird `veraltet`. Stand der Gast **in der Besetzung**, öffnet sich das Kontingent (`kontingentGenerierung.uebrig` wieder `erlaubt`, seit 28.11.2026); wartete er, ändert es sich nicht. Der Gast bleibt angemeldet und kann wieder zusagen. **Keine Push-Nachricht** für Nachrückende |
| `teilnehmer[].gastStufe` | Optional, `STARK`/`MITTEL`/`SCHWACH`. **Nur in der Antwort an eine Adminsitzung und nur bei `gast: true`;** für `USER` und `GAST` fehlt der **Schlüssel**, bei Spielern auch für den Admin. Ein Gast ohne Stufe zeigt `MITTEL` (die Stufe, mit der gerechnet wird). Als optionales Feld behandeln, nie als Pflichtfeld – ein Generator, der es als Pflicht liest, scheitert bei jeder Nicht-Admin-Antwort |
| Anzeige | Ein Admin-Bildschirm kann an der Gast-Zeile Stufe und die Schaltflächen „Stufe ändern" (`gast-stufe`) und „Absagen" (`gast-absagen`) anbieten. **Die Stufe gehört nur dorthin** – Spieler- und Gastansichten bekommen sie nie |

### 4.2 Offene Übergabe: das Admin-Anmeldeformular

Es braucht ein zweites Eingabefeld. Drei Punkte gehören dabei ins Frontend:

1. **Feld „Anmeldename", Pflicht, höchstens 60 Zeichen.** Der Server trimmt Randleerzeichen
   selbst, prüft die Schreibweise aber **zeichengenau** – also kein `toLowerCase()` beim
   Absenden und kein Hinweis, die Schreibweise sei egal.
2. **Keine getrennte Meldung für „Name unbekannt".** Falscher Name und falsches Passwort
   liefern denselben Code; eine Unterscheidung im Frontend unterliefe die Absicht.
3. **Keine Vorbelegung, kein Autovervollständigen.** Der Anmeldename ist über keinen Endpunkt
   abrufbar; ein Auswahlfeld gäbe es nur, wenn ihn jemand ins Frontend schriebe.

## 5. Meilensteine (Server)

Mid-Level-Entwickler, KI-gestützt, ca. 6,5 h/Woche. **Die Summe der Einzelschritte war jedes Mal
verlässlicher als die Top-down-Schätzung** (S2: 18 → 23, S2b: 6 → 10, S4: 16 → 17 plus 3,
S5: 18 → 24, S6: 8 → 13, S7: 6 → 12, S8: 12 → 22,5). **Acht von acht** – die Top-down-Zahl lag bei
S6 um 62 % daneben, die Schrittsumme um 18 %, und deren Abweichung bestand zur Hälfte aus Arbeit,
die es bei der Schätzung noch nicht gab.

| MS | Inhalt | Stand | h |
|---|---|---|---|
| S0 | Setup: Spring Boot, Maven, Modulstruktur, Compose | **abgeschlossen** | 8 |
| S1 | Datenmodell: 3 Schemas, Flyway, Seed, Testcontainers | **abgeschlossen** | 15 |
| S2 | Auth & Session: Filterchain, PIN-Login, Brute-Force, Zwei-Timer, Gast-/Admin-Login, Vertrag | **verifiziert (148/16)** | 23 |
| S2b | Zugangsdatenpflege und Spielerverwaltung, Aufräumjob | **verifiziert (29.08.2026)** | 10 |
| S3 | Profile & Skills API, Rollen, `configs` | **verifiziert (244/22)** | 11 |
| S4 | Termine & Teilnahme: Einzel/Serie, Teilnahme, `teilnehmer_version`, Min/Max + Warteschlange, Gast-Flow; A7, A18, A19 | **verifiziert (331/26)**; Handprüfliste 11.1 offen | 16 (17 + 3) |
| S5 | Teamgenerator: `EXHAUSTIV` + `HEURISTIK`, Zielfunktion inkl. Torwart-Gewicht, Kontingent/Seed/Snapshot, Auswechselspieler; **A24** | **verifiziert (385/29)**; Handprüfliste 13.1 offen | 18 → 24,0 |
| S6 | **Ergebnis und Bilanz**: „erster Eintrag gilt", Admin-Korrektur, Bilanz-Zähler, eigene Bilanz | **verifiziert (411/30)**; Handprüfliste 8.1 offen | 8 → 13,0 |
| S7 | **Hallenmodus**: E-Mail-Absage an den Betreiber, Vorlauffrist, Hauptschalter (A23); `V012`, `V013` | **verifiziert (431/31, nach Nachtrag 434/31)**; Handprüfliste 8.1 offen | 6 → 12,0 |
| S8 | **A25 serverseitig (Push)**: `V014`, sechs Endpunkte, Erinnerungsauftrag, Absage-Ereignis, Versandadapter ohne Fremdbibliothek – `harness/tmp/S8_PUSH_UMSETZUNG.md` | **verifiziert (483/34, 15.09.2026)**; Handprüfliste 13.1 offen | 12 → 22,5 |
| S9 | Härtung, Deployment (Docker/nginx/Cloudflared), API-Doku – `harness/tmp/S9_DEPLOYMENT.md` | **in Arbeit**: Paket 1 (Abhängigkeiten, Dockerfile) verifiziert und committet 03.10.2026 | 14 |

**A25 wurde am 14.09.2026 zu S8**, die Härtung rückte auf S9. Grund: A25 bringt eine Migration,
sechs Endpunkte, einen `@Scheduled`-Auftrag und einen Adapter zu einem fremden Dienst mit – in ein
Härtungspaket geschoben, verwässerte es beide. Und die Härtung gehört ans Ende: Sie soll den Stand
absichern, der ausgeliefert wird, und der enthält Push. `harness/tmp/S8_DEPLOYMENT.md` heisst
seither `S9_DEPLOYMENT.md`.

Anleitungen: `harness/tmp/S<n>_UMSETZUNG.md`. **Ausnahme S5:** Der Algorithmusteil (Zielfunktion,
`EXHAUSTIV`, `HEURISTIK` – Abschnitte 3 bis 5) steht in `harness/tmp/S5_ALGORITHMUS.md`; die
Abschnittsnummern sind beibehalten, ein Verweis „3.1" meint dieselbe Stelle wie zuvor.

## 6. Code-Zustand (15.09.2026, Branch `dev`)

### 6.1 Was steht

Die datei- und klassenweisen Listen je Fachbereich sind am 12.09.2026 entfallen – sie standen
ohnehin in `src/` und veralteten mit jedem Commit. Die Langfassung liegt in
`archive/…_v18_S6-Pakete1-4.md`.

```
server/                        Repo-Wurzel (remote: FuBo-Server, oeffentlich)
  fubo-api.json                Endpunktkontrakt, 46 Endpunkte
  compose.dev.yml              postgres:17
  Dockerfile, .dockerignore    Produktionsimage (S9); .dockerignore ist eine Whitelist
  .env / .env.example          DB-Zugang, FUBO_INITIAL_PIN, ADMIN_*, SMTP_*, FUBO_VAPID_*
  scripts/                     seed-lokal.sh + anonymisierter 30er-Datensatz
  src/main/resources/db/       migration/ V001-V016, demodata/ (nur dev und test)
  src/main/java/de/fubo/appserver/
    common/      config error security
    controller/  auth admin spieltag ergebnis profil push
    service/     auth profil audit mail config spieltag team ergebnis push
    repository/  auth profil audit spieltag push
    domain/      auth profil audit config spieltag team push
    dto/         auth profil admin spieltag push
    utils/
```

**Die sieben Fachbereiche und wofür sie zuständig sind:**

| Bereich | Kern | Kam mit |
|---|---|---|
| `auth` | Filterchain, Zwei-Timer-Sitzung, drei Login-Wege, Passwort-Reset, Gastplätze | S2, S2b |
| `profil` | Spielerprofile, Skillwerte, Stammdaten-Zwischenspeicher, Bilanz | S2b, S3, S6 |
| `config` | die eine Zeile `configs.app_config`, Voll-Update mit `version` | S3 |
| `spieltag` | Termine, Serien, Teilnahmen, Warteschlange, Generierungslauf am Termin | S4, S5 |
| `team` | die Rechnung selbst: Aufstellung, Zielfunktion, beide Verfahren, Bankwahl | S5 |
| `ergebnis` | Ausgang erfassen und korrigieren, Bilanz neu berechnen | S6 |
| `push` | Abonnements, Verschlüsselung, VAPID, Versandlauf, zwei Anlässe | S8 |
| `audit` | Protokoll aller Adminaktionen und Läufe, Aufräumlauf | S2 |

**Vier Schnitte, die man kennen muss, weil sie beim Lesen nicht auffallen:**

- **`spieltag` gegen `team`:** Alles, was Termin, Sitzung, Kontingent und Protokoll kennt, liegt
  in `spieltag`; was mit einer Aufstellung *rechnet*, in `team` und kennt nichts davon. **Das ist
  die Zeile, an der A24 billig wurde.**
- **`admin` ist ein Zugriffs-, kein Datenbereich.** Der Verwaltungscontroller liegt in
  `controller/admin`, seine DTOs aber in `dto/spieltag`, weil Termine keine Bewertungen tragen.
  Nur DTOs *mit* Bewertung (`SpielerDetails`, `ManuelleEinteilung`) gehören nach `dto/admin` –
  dort trennt A12, nicht der Zugriffsweg. **Der Probeversand folgt derselben Regel:**
  `controller/admin/PushVerwaltungController`, DTO in `dto/push`.
- **Der Lesepfad von Ergebnis und Einteilung hat keinen eigenen Controller.** Beide erscheinen
  als Felder von `TerminDetails`. **Ein fünftes Feld wäre ein Anlass, über einen eigenen Endpunkt
  nachzudenken, nicht über ein weiteres.**
- **`push` kennt den Spieltag, aber nicht umgekehrt.** `PushBenachrichtigungService` liest Termine
  und Teilnahmen; `TerminService` und `HallenService` veröffentlichen nur ein Ereignis und wissen
  nichts von Abonnements. **Wer diese Richtung umdreht, koppelt den Absagepfad an einen fremden
  Dienst** – und eine gescheiterte Push-Nachricht liesse dann eine gespeicherte Absage scheitern.

**Datenmodell: 20 Tabellen, `V001`–`V016`.** `V014` war die erste seit S3, die eine *Tabelle*
anlegt (`profil.push_abo`), `V015` legt die zweite an (`profil.name_aenderung`, 04.10.2026);
`V009` bis `V013` und `V016` (`termin.kontingent_version`, Umbenennung der Kontingentspalte,
22.10.2026) ergänzen nur Spalten. **S2b, S3, S5 und S6 kamen
ohne Migration aus** – das hängt an Voraussetzungen, die in `S5_UMSETZUNG.md` 0.4/0.6 und
`S6_UMSETZUNG.md` 0.2/1.3 stehen; fällt eine davon, fällt die Aussage.

**Die 46 Endpunkte, nach Bereichen.** Zweck, Körper und Antworten stehen in `fubo-api.json` –
hier nur die Landkarte, damit eine Änderung nicht an zwei Stellen gepflegt werden muss:

| Bereich | Pfade unter `/api/v1` | Anzahl |
|---|---|---:|
| Anmeldung und Sitzung (S2) | `auth/pin/pruefen`, `auth/users/lesen`, `auth/user/waehlen`, `auth/gast/anmelden`, `auth/admin/anmelden`, `auth/session/{lesen,erneuern,beenden}` | 8 |
| Zugangsdaten (S2b; Namensbestätigung 04.10.) | `auth/passwort/{zuruecksetzen,bestaetigen}`, `admin/{passwort,pin,name}/aendern`, `admin/name/bestaetigen` | 6 |
| Spielerverwaltung (S2b, S3) | `admin/user/{anlegen,bearbeiten,entfernen,blockieren,lesen}`, `admin/skills/lesen` | 6 |
| Konfiguration (S3) | `admin/config/{lesen,aendern}` | 2 |
| Gastverwaltung (30.08.) | `admin/gast/{lesen,freigeben}` | 2 |
| Termine lesen und melden (S4) | `termine/lesen`, `termine/{terminId}/lesen`, `termine/rueckmeldung` | 3 |
| Terminverwaltung (S4; Gast absagen 24.10.) | `admin/termin/{anlegen,aendern,absagen,entfernen}`, `admin/serie/anlegen`, `admin/teilnahme/{gast-stufe,gast-absagen}` | 7 |
| Teamgenerierung (S5) | `teams/generieren`, `admin/teams/generieren` (A24) | 2 |
| Ergebnis und Bilanz (S6) | `ergebnis/erfassen`, `admin/ergebnis/korrigieren`, `bilanz/lesen` | 3 |
| Hallenmodus (S7) | `admin/halle/absagen` | 1 |
| Push (S8) | `push/schluessel/lesen`, `push/abo/{anlegen,entfernen}`, `push/einstellung/aendern`, `push/status/lesen`, `admin/push/test` | 6 |

**Der Ort eines Endpunkts ist die Autorisierungsentscheidung.** Alles unter `/api/*/admin/**`
verlangt `ROLE_ADMIN`; die Reset-Endpunkte und die drei Login-Wege sind ausschliesslich in
`PIN_VERIFIED` erreichbar; `/api/*/push/**` verlangt `USER` **oder** `ADMIN`; alles Übrige fällt
unter `anyRequest().hasAnyRole("USER", "ADMIN", "GAST")`.

**S4, S5 und S6 haben der Filterchain nichts hinzugefügt** – Termine, Generierung, Erfassen und
die eigene Bilanz liegen bewusst *nicht* unter `/admin/`, und genau das lässt Gäste mitmachen.
**S8 hat als Erstes seit S3 eine Regel gebraucht, und dort kehrt sich das Fehlerbild um:** Ein
fehlender Eintrag sperrt bei Push nicht, er **öffnet** – der neue Pfad fiele unter `anyRequest()`
und wäre für Gäste erreichbar, was A25d verbietet. `AGENT.md` schrieb das Gegenteil und ist am
14.09.2026 berichtigt.

**Die Pfade stehen trotzdem namentlich in `SecurityConfigTests`:** Die Platzhalterprüfung bliebe
grün, wenn jemand für einen echten Endpunkt eine offenere Regel **davor** setzte – Spring Security
wertet die Matcher der Reihe nach aus, die erste passende gewinnt. **Drei Paare unterscheiden sich
nur im Präfix** (`teams/generieren`, `ergebnis/erfassen` und, seit S8, `push/` gegen
`admin/push/`); bei ihnen fällt ein Tippfehler besonders schlecht auf.

### 6.2 Festlegungen, die nur hier stehen

Verbindliche Architekturregeln sind in `AGENT_SERVER.md` und werden hier nicht wiederholt. Was
bleibt, sind Weggabelungen: Entscheidungen, die auch anders hätten ausfallen können und die sich
nachträglich nur mit einer Vertragsänderung korrigieren liessen. Die vollständige Liste mit Datum
und Herleitung steht in `…_v14_S4-abgeschlossen.md`.

| Festlegung | Grund |
|---|---|
| Frontend und API auf Subdomains **derselben** registrierbaren Domain | sonst cross-site: `SameSite=None`, CSRF-Pflicht, blockierte Cookies |
| Kontrakt als `server/fubo-api.json` (OpenAPI 3.1, JSON, Repo-Wurzel) | Vorgabe des Haupt-Entwicklers |
| Anmeldename = Profilname, keine eigene Spalte | ein zweiter Name für dasselbe Konto wäre Ballast |
| Konfiguration als **Voll-Update** mit `version`; Termine dagegen **feldweise** | bei der Konfiguration bliebe `null` feldweise ununterscheidbar von „nicht angegeben", und ohne Version überschriebe der zuletzt gespeicherte Tab lautlos. Beim Termin sind es drei Felder, von denen meist eines geändert wird |
| Skillwerte beim **Anlegen** Pflicht und vollständig, beim **Bearbeiten** Teilmenge | eine Vorgabe wäre eine Behauptung über einen Spieler, die niemand aufgestellt hat – sie fiele nicht auf und ginge trotzdem in die Teameinteilung ein |
| Die Gastübersicht hängt an den **Plätzen**, nicht an den Sitzungen | eine Sitzungsliste zeigte den verwaisten Platz nie an – genau den, der den nächsten Gast aussperrt |
| Freigeben **widerruft** die Sitzung, es räumt nicht nur die Zeile | ein Platz ohne Sitzung wäre neu vergeben, während der alte Gast weiterarbeitet |
| Bilanz-Zähler **neu berechnen** statt fortschreiben (A21) | `+1`/`-1` setzt voraus, dass die Teameinteilung zwischen Eintrag und Korrektur unverändert bleibt; tut sie es nicht, trifft die Rücknahme andere Spieler – und keine zweite Quelle, an der das auffiele |
| Gastteilnahmen bekommen **keine** Bilanz | ein Gast hat keine Profilzeile; ein Zähler an `gast_slot` summierte die Ergebnisse verschiedener Personen |
| **Höchstens 52 Termine je Serie**, als Konstante im `SerienService` | fängt den Tippfehler „2036" statt „2026" ab. Nicht in der Konfiguration: dort wäre es ein weiteres Pflichtfeld im Voll-Update und damit brechend |
| **Zeitzone der Anwendung in `fubo.zeitzone`** (`Europe/Berlin`), `Clock`-Bean läuft darin statt in UTC | `termin.datum`/`.uhrzeit` sind `DATE`/`TIME` **ohne** Zone, also Ortszeit. „Liegt das in der Vergangenheit" ist eine Frage nach der Wanduhr; mit UTC wäre die Antwort im Sommer zwei Stunden falsch. Die Rechnerzone genügt nicht – im Container ist sie UTC |
| Beim Anlegen entscheidet **`ON CONFLICT DO NOTHING RETURNING id`**, nicht eine vorgelagerte Abfrage | „prüfen und Constraint behalten" lässt ein Fenster offen, und dann bricht der `INSERT` doch am Constraint – mit genau dem `500`, den die Prüfung verhindern sollte. Beim **Ändern** bleibt es bei der Vorabprüfung: ein `UPDATE` kennt kein `ON CONFLICT` |
| Geprüft wird der **Zeitpunkt**, nicht nur der Tag | ein Termin heute um 8 Uhr, angelegt um 20 Uhr, nähme nie eine Rückmeldung entgegen |
| Beim Ändern greift die Vergangenheitsprüfung nur, wenn Datum oder Uhrzeit sich **wirklich** ändern | sonst liesse sich der Ort eines vergangenen Termins nicht mehr berichtigen. Verschieben *in* die Vergangenheit bleibt gesperrt |
| **Ein abgesagter Termin lässt sich immer entfernen, alle anderen nur ohne Verweise** (`409 TERMIN_IN_VERWENDUNG`), und die **Absage bleibt endgültig** (31.10.2026, Anforderung von Denis) | Fünf Tabellen hängen mit `ON DELETE CASCADE` am Termin, ein ungeprüftes Löschen räumte bei geplanten und abgeschlossenen Terminen den halben Spieltag ab. Bei `ABGESAGT` ist die Kaskade ungefährlich, weil es dort kein Ergebnis gibt; das Entfernen ist der Weg zurück aus einer versehentlichen Absage, weil ein abgesagter Termin seinen Zeitpunkt weiter belegt. Die Zahlen für das Protokoll werden vor dem `DELETE` gelesen |
| Die A18-Frist ist eine **Konstante im Dienst**, der Auftrag läuft alle fünf Minuten | ein weiteres Pflichtfeld wäre brechend; der Takt genügt, weil keine fachliche Regel an der Pünktlichkeit hängt – ob gemeldet werden darf, entscheidet die Uhrzeit, nicht der Status |
| **Das Adminprofil kann nicht zusagen** (`409 PROFIL_GESCHUETZT`) | der Rückmeldeendpunkt liegt ausserhalb von `/admin/`, das Adminprofil trägt aber eine `spielerId` – ohne die Prüfung stünde das technische Konto mit Skillwerten von 0 in der Teameinteilung |
| **Springer statt Auswechselspieler** (03.11.2026, Anforderung von Denis) | Der Springer wechselt nach jedem Tor seines Teams und gehört in keine Balance; deshalb wird er **vor** der Einteilung bestimmt, die übrigen bilden zwei gleich grosse Teams. Vorher wurde nach der Einteilung der Schwächste des grösseren Teams ausgewiesen (nach dem Skill-Snapshot des Laufs) |
| `TERMIN_GESCHLOSSEN` ist **allgemein** formuliert | der Code deckt drei Fälle ab: abgesagt, abgeschlossen, Beginn vorbei. Für den Aufrufer ist die Wirkung dieselbe; Genaueres steht in `detail` und darf sich ohne Vertragsänderung ändern |
| **Der manuelle Lauf (A24) wird nicht gespeichert** | `team_generierung.termin_id` ist `NOT NULL` und `team_zuteilung.teilnahme_id` hängt am Fremdschlüssel auf `spieltag.teilnahme`. Ein Phantom-Termin machte aus einer Adminrechnung einen Spieltag; eine Migration müsste `team_zuteilung` polymorph machen, und von da an kennt **jeder** Lesepfad zwei Formen. Die Historie ersetzt der Audit-Eintrag mit Teilnehmern und Seed |
| **A24 kostet kein Kontingent** | A15 zählt Läufe **je Termin und Kontingentstand**; beides gibt es nicht, und die Kontingentzeile trägt `termin_id NOT NULL`. Schutz sind der Zugang (admin-only) und `MAX_EXHAUSTIV` |
| **A24 bekommt einen eigenen Endpunkt unter `/admin/`**, nicht ein optionales `terminId` am bestehenden | der Ort ist die Autorisierungsentscheidung. Ein Endpunkt mit zwei Zugangsregeln je nach Körperinhalt wäre die Prüfung im Controller, die `AGENT_SERVER.md` verbietet |
| Im manuellen Lauf **begrenzt** `max_teilnehmer`, es schneidet nicht ab | am Termin ergibt sich die Menge und der Rest wartet; hier hat der Admin jeden Einzelnen benannt. Wer eine genannte Id still fallen lässt, liefert Teams, die niemand angefordert hat – und es fällt erst auf, wenn jemand vor Ort ohne Team dasteht |
| **`MAX_EXHAUSTIV = 24` heisst „24 ist erlaubt, 25 nicht"** | Die Anleitung lässt sich in beide Richtungen lesen. Maßgeblich ist die Begründung, und die nennt `C(24,12) ≈ 2,7 Mio.` ausdrücklich als noch tragbar |
| **Der Rückfall auf `HEURISTIK` liegt in `ExhaustivVerfahren`**, nicht im aufrufenden Dienst | Die Grenze ist die Regel von `EXHAUSTIV` selbst – es weiß als Einziges, wann es nicht mehr kann. Im Dienst müsste sie ein zweites Mal geführt werden, und jeder künftige Aufrufer müsste sie kennen |
| **Der Seed vergibt A und B, in *beiden* Verfahren** | Sonst hiesse dieselbe Hälfte Woche für Woche „Team A" (bis 03.11.2026 auch: dieselbe Hälfte in Überzahl). Auf die Kosten wirkt der Tausch nicht – sie sind ein Betrag und damit symmetrisch |
| **`HEURISTIK` wertet den Tie-Break aus, aber nur beim Merken der besten Lösung** | Ohne ihn hätten die beiden Verfahren **nicht** dieselbe Zielfunktion, und genau das verlangt `AGENT_SERVER.md`. Die Annahme eines Tauschs richtet sich weiterhin nach den Primärkosten |
| **`HEURISTIK` setzt acht Mal neu an, und der Abkühlfaktor kommt aus der Schrittzahl** | Mit dem vorgeschlagenen einen Lauf und festem `0.9995` verfehlten **13 von 100 Seeds** das Optimum des Vergleichstests – die Temperatur ist nach einem Drittel der Schritte bei null, die Suche friert im ersten lokalen Minimum ein. Mit Neustarts: 0 von 300, bei gleichem Rechenbudget. **Wer die Konstanten anfasst, misst nach** – sie sind gemessen, nicht gesetzt |
| **Die wirksame Untergrenze der Aufstellung ist `max(min_teilnehmer, 2)`** | `ck_app_config_teilnehmer` verlangt nur `min_teilnehmer > 0`, und das DTO lässt `1` zu. Ohne die zweite Grenze käme eine Aufstellung mit einem Spieler durch und scheiterte erst im Generator mit einem `500` statt einer Meldung |
| **Die Namensvorgabe `Gast 1`, `Gast 2` steht im `AufstellungService`**, nicht im DTO | Einzige Ausnahme von „Vorgabewerte gehören an die API-Grenze", und sie hängt an der Dopplungsprüfung: Nennt der Admin einen Gast ausdrücklich „Gast 2" und lässt einen zweiten unbenannt, entsteht die Dopplung erst durch die Vorgabe – und sie soll abgelehnt werden |
| **Ein Gastname darf nicht mit dem Namen eines ausgewählten Profils zusammenfallen** | Zwei gleiche Namen in der Teamausgabe sind genau die Verwechslung, die der Gastname verhindern soll. Die Prüfung läuft **nach** dem Laden der Profile |
| **Für das Kontingent zählt die Besetzung** (28.11.2026, Entscheidung des Entwicklers) | Vom 22.10. bis 28.11.2026 öffnete keine Absage. Der Schutz war umgehbar (ab- und wieder zusagen gilt als neue Zusage), wer das tut, verliert seinen Platz (`gemeldet_am` neu), und ein Nachrücker ändert die Besetzung, ohne dass jemand generieren konnte. Der Client-Hinweis „veraltet" folgt schon der Besetzung. Verworfen: jede Absage öffnet (Zustand vor dem 22.10.); gar keine öffnet (Zustand bis 28.11.) |
| **`GastAbsageErgebnis` hat zwei `ABGESAGT_*`-Werte statt eines mit Wahrheitswert** (28.11.2026) | Die Wahl liess die Anleitung offen. Ein Record mit `ausBesetzung` trüge bei zwei von drei Ausgängen einen bedeutungslosen Wert; zwei Konstanten halten den `switch` vollständig, und ein weiterer Ausgang erzwingt die Entscheidung über das Kontingent |
| **Sperren und Skillwert in zwei Anweisungen, Methode umbenannt** (28.11.2026) | Der Schalter `:kontingent` hätte nur noch `true` gesehen (unerreichbarer Zweig). `teilnehmerVersionErhoehenFuerSpieler` hiess nach dem Zähler, der allein stieg – das stimmt nicht mehr, deshalb `versionenErhoehenFuerSperrung`. Die Terminauswahl steht in beiden Anweisungen wortgleich |
| **Die Positionsabfrage beim Sperren filtert nicht nach `aktiv`** (28.11.2026) | `SpielerVerwaltungService` schreibt `aktiv = false` per `saveAndFlush`, bevor die Zähler steigen. Mit dem Filter wie in `AufstellungRepository` fehlte das Profil in seiner eigenen Reihe – lauffähig und wirkungslos. `SpielerControllerTests#sperrenOeffnetDasKontingentNurInDerBesetzung` fängt genau das |
| **Zwei Zähler statt einem: `teilnehmer_version` und `kontingent_version`** (22.10.2026) | Ein Zähler für zwei Aufgaben (veraltet, Kontingentschlüssel) ließ jede Absage allen anderen einen weiteren Lauf geben. Alternativen: Absagen beim Verbuchen herausrechnen (Kontingent an einer Abfrage statt am Schlüssel – verliert „kein Löschjob, kein Wettlauf") oder das Kontingent zählen statt schlüsseln. Der zweite Zähler kostet eine Spalte und hält den Schlüsselmechanismus |
| **Die Berechtigung zum Generieren steht im Dienst, nicht im Pfad** (22.10.2026) | Sie hängt an Termindaten (`hatZugesagt`), die die Filterchain nicht kennt; dieselbe Aufteilung wie bei `PROFIL_GESCHUETZT`. Reihenfolge `404` → `403 KEINE_ZUSAGE` → Status → Kontingent: Ein Aussenstehender erfährt nichts über den Terminstatus |
| **Wartende mit Zusage dürfen generieren; der Admin ohne Zusage ebenfalls** (22.10.2026) | Wer zugesagt hat, ist Teilnehmer, ob er nachrückt, ergibt sich erst aus der Aufstellung. Der Admin steht vor Ort und liest die Teams vor (Weggabelung D bleibt: eigenes Kontingent) |
| **Die Teams lesen bleibt für alle möglich** (22.10.2026) | Die Einteilung erscheint weiter in `GET /termine/{terminId}/lesen` für jede angemeldete Sitzung. Die Anforderung betrifft die *Nutzung des Generators*, nicht die Sichtbarkeit – ein Nicht-Teilnehmer sieht nur, was andere erzeugt haben |
| **Restkontingent nur in der Einzelansicht, `null` statt `0`** (22.10.2026) | In der Liste wäre es eine Abfrage je Eintrag; ein eigener Endpunkt wären zwei Aufrufe für eine Ansicht. `null` und `0` sind verschieden zu behandeln: Bei `0` hilft eine neue Zusage, bei `null` (keine Berechtigung, Termin nicht `GEPLANT`) nicht – `0` zeigte einem Nicht-Teilnehmer einen falschen Weg. Alternative „immer eine Zahl": verworfen aus demselben Grund |
| **Das Restkontingent ist eine Anzeige** (22.10.2026) | Durchgesetzt wird allein vom bedingten `UPDATE` in `KontingentRepository#verbrauche`. Wer die Anzeige zur Sicherung machte, öffnete ein Fenster zwischen Lesen und Verbuchen. `teams_fixiert` fliesst bewusst nicht ein – der Lauf meldet `409 TEAMS_FIXIERT` selbst |
| **Der Schreibpfad liest den Termin nativ** (`TerminRepository#zustand`), nie über `findById` | Der Lauf merkt sich `teilnehmer_version` und prüft sie am Ende gegen. Eine geladene Entity lieferte den Zähler aus dem Persistence-Context – also genau den Wert, gegen den geprüft werden soll. **Ohne diese Umstellung fiele der Fall „nach einer Absage erneut generieren" durch** |
| **Der Termin-Lauf liest sein eigenes Ergebnis zurück** | Wer gerade generiert hat, sieht dasselbe wie der, der den Termin danach öffnet; ein Fehler beim Schreiben fällt sofort auf. Bis 03.11.2026 kam hinzu, dass der Auswechselspieler beim Lesen neu bestimmt wurde. Preis: zwei zusätzliche Leseabfragen je Lauf |
| **Der Springer zieht aus einem eigenen Strom** (`new Random(seed · 0x9E3779B97F4A7C15)`, 03.11.2026) | Mit demselben Seed wie das Verfahren liefen zwei Ströme mit derselben Zahlenfolge. Reproduzierbar bleibt beides aus dem gespeicherten Seed; nachgerechnet werden muss der Springer beim Lesen nicht mehr |
| **Auswahl aus einem Band um das Optimum, nicht nur aus den Optima** (22.10.2026) | Bei eindeutigem Optimum wählte der Seed unter *einer* Aufteilung, jeder Lauf gab dieselben Teams – `anz_team_generator > 1` war wirkungslos. Alternativen: festes Band in Prozent (verworfen: ohne Bezug zu den Gewichten), Auswahl nach Rang (verworfen: ein Rang sagt nichts über den Abstand). Das Band ist ein Punkt der höchstgewichteten Kategorie |
| **Ausgeschlossen ist nur die aktuelle Einteilung** (22.10.2026) | Eine Historie über alle Läufe leerte bei kleinen Kreisen die Auswahl. A/B vertauscht zählt als gleich, weil es dieselben Menschen sind. Fehlt eine Alternative im Band, gilt die beste ausserhalb; bei n = 2 entfällt der Ausschluss |
| **Der erste und der manuelle Lauf ziehen ebenfalls aus dem Band** (22.10.2026) | Sonst wäre die erste Einteilung stets das Optimum, und erst der zweite Lauf wiche ab. Der manuelle Lauf (A24) speichert nichts und meidet deshalb nichts |
| **Terminfreie Verfahren, Abbildung im Dienst** (22.10.2026) | `Teamverfahren` kennt nur Indizes der Aufstellung (`BisherigeAufteilung`); der Dienst bildet über `teilnahme_id` aus `team_zuteilung` der aktuellen Generation ab. Ein anderer Kreis (Grösse, unbekannte Id) ergibt `null` – eine fremde Aufteilung ist nicht vergleichbar |
| **Erfassen nur durch Eingeteilte und Admin, nicht durch „hat zugesagt"** (22.10.2026) | Nach dem Termin ist die Einteilung der einzige verlässliche Nachweis, wer gespielt hat, und die Grundlage der Bilanz. Wer zugesagt hat, steht evtl. in der Warteschlange und hat nicht gespielt. Maßgeblich ist die **aktuelle** Einteilung, auch `veraltet` – dieselbe, aus der die Bilanz entsteht |
| **`NICHT_EINGETEILT` ist ein eigener Code, `403`** (22.10.2026) | `KEINE_ZUSAGE` rät zum Zusagen, hier hilft keine Zusage. `409` wäre ein Zustand, der sich ändert; ein abgeschlossener Termin bekommt keine neue Einteilung. `KEINE_BERECHTIGUNG` meint „Rolle fehlt" |
| **Prüfung nach `KEINE_EINTEILUNG`, vor dem Eintrag** (22.10.2026) | Ohne Einteilung gibt es niemanden, der eingeteilt war; der Status ist für alle sichtbar; ein Nicht-Eingeteilter soll über `ERGEBNIS_VORHANDEN` nichts erfahren |
| **Kein Feld `darfErgebnisErfassen`, sondern die Zusicherung an `teams`** (22.10.2026) | Entscheidung des Entwicklers: Der Client kennt `teams` und die Rolle. Die Zusicherung trägt, weil `(anzeigeName, gast)` je Termin eindeutig ist (Profilnamen und Gastnamen je für sich eindeutig, `GastService#pruefeNameFrei` lehnt Profilnamen ab). Das Feld ist der Ausweg, falls das einmal nicht mehr gilt |
| **Der Springer wird gespeichert** (`team_zuteilung.springer`, `V017`, 03.11.2026 – Weggabelung „Speicherung") | Die Einteilung hängt jetzt an ihm; ein beim Lesen nach dem heutigen Modus bestimmter Springer passte nach einem Moduswechsel nicht mehr zu seinen Teams. Verworfen: ihn über die Schreibreihenfolge zu erkennen (keine Spalte, aber eine unsichtbare Bedeutung). Läufe von vor `V017` zeigen keinen Springer |
| **Zielfunktion: Engpass zuerst, dann Summe** (03.11.2026, Weggabelung „Balance") | Die Summe allein liess eine Kategorie die ganze Abweichung tragen; gemessen an den 30 realen Profilen bei zehn Spielern in 10 % der gezogenen Einteilungen drei Punkte in einer Kategorie, seither keine. Verworfen: Band schliessen (keine Durchmischung mehr), quadrierte Abweichungen (bestraft, schliesst nicht aus) |
| **Startteam: das schwächere Grundteam** (03.11.2026) | Die Überzahl gleicht dort mehr aus; bei Gleichstand der Seed. Verworfen: rein per Seed |
| **Vertragsnamen bleiben** (`auswechselspieler`, `auswechselModus`; 03.11.2026) | Ein Umbenennen wäre brechend, ohne dem Client etwas zu sagen; brechend ist nur der Enumwert |
| **Absagen: Zahl im Termin, Namen nur in der Einzelansicht** (06.11.2026, Anforderung von Denis) | Äquivalent zu den Zusagen. Namen in der Liste vergrösserten jede Listenantwort für eine Anzeige, die erst die Terminansicht braucht |
| **Absagen alphabetisch** (06.11.2026) | Es gibt keinen Absagezeitpunkt: `gemeldet_am` bleibt bei einer Absage unberührt und trägt die letzte Zusage. Danach sortiert sähe die Liste chronologisch aus und wäre es nicht; eine eigene Spalte hätte eine Migration gebraucht, und bestehende Absagen hätten keinen Wert |
| **Gesperrte Profile fehlen in den Absagen** (06.11.2026) | Beim Sperren werden ihre künftigen Zusagen zu Absagen; der Spieler hat nie abgesagt. Zahl und Liste filtern gleich, `zusagen` bleibt ungefiltert |
| **Gäste in den Absagen, mit Kennzeichen** (06.11.2026) | Wie bei den Zusagen. Auch die Absage, die der Admin für einen Gast gesetzt hat – die Zeile sagt dasselbe |
| **Punktsummen im manuellen Lauf ohne den Springer** (05.11.2026, Anforderung von Denis) | Ausgeglichen wird ohne ihn. Mitgezählt läge eine Kategorie bis zu sechs Punkte auseinander, obwohl die Einteilung ausgeglichen ist – der Admin hielte eine gute Einteilung für schief. Wer den Springer sehen will, sieht ihn markiert in der Teamliste |
| **Punktsummen als Map mit Kategorieschlüssel, ungewichtet** (05.11.2026) | Feste Felder (`angriff`, …) bräuchten bei jeder neuen Kategorie eine Vertragsänderung; die Skillkarte eines Profils ist bereits so aufgebaut. Gewichtet wären es keine Punkte mehr, sondern Zwischenwerte der Zielfunktion – ein Torwartwert von `0.9` hätte keine anschauliche Bedeutung |
| **`differenzTeamstaerke` entfällt ersatzlos** (05.11.2026) | Die Summe aller Abweichungen sagte nur, *dass* die Teams ausgeglichen sind; aus den beiden Karten liest der Admin ab, *wo* sie auseinanderliegen. Die Spalte `differenz_teamstaerke` bleibt (keine Migration) |
| **Springer ohne Bilanz** (03.11.2026) | Er steht am Ende bei dem Team, das das letzte Tor kassiert hat; Sieg oder Niederlage wären eine Behauptung ohne Grundlage. Erfassen darf er als Eingeteilter trotzdem. Verworfen: mit dem Startteam werten (willkürlich), als Unentschieden werten (verfälscht) |
| **Eine Migration war unvermeidbar** (03.11.2026) | Denis wollte Datenbankänderungen nach Möglichkeit vermeiden. `ck_app_config_auswechsel` lehnt `ZUFAELLIG` ab; die einzige migrationsfreie Alternative wäre der alte Name mit neuer Bedeutung gewesen. Die Spalte kam im selben Zug hinzu |
| **Die eigene Bilanz liest ein Endpunkt ohne Id im Pfad** (`GET /bilanz/lesen`) | Die Identität kommt aus der Sitzung. Mit einer Id wäre es „fremde Bilanz lesen", über das niemand entschieden hat. Ein `GAST` bekommt die leere Bilanz statt eines Fehlers – ununterscheidbar von einem Spieler ohne gewertete Termine, und das ist Absicht |
| **Die Bilanz ist ein geschachteltes Schema, nicht drei flache Zähler** | `SpielerDetails.bilanz` und `GET /bilanz/lesen` liefern dieselbe Form. Zwei Darstellungen derselben drei Zahlen liefen auseinander, sobald eine ein Feld bekommt |
| **`dto.spieltag.Ergebnis` und `domain.spieltag.Ergebnis` heissen gleich** | Der Vertrag führt das Schema als `Ergebnis`, die Entity heisst nach ihrer Tabelle. Sie treffen sich ausschliesslich in `Ergebnis#von` |
| **Audit-Löschfrist 30 statt 90 Tage**, ohne Obergrenze der Zeilenzahl | Speicherplatz auf dem Raspberry Pi. Ein Deckel auf die Zeilenzahl warf in einem Ansturm genau die Einträge weg, die ihn belegen. Preis: Eine Ergebniskorrektur ist nach 30 Tagen nicht mehr belegbar, ein manueller Lauf gar nicht mehr nachvollziehbar |
| **`TeilnahmeRepository`, `BilanzRepository` und `PushAboRepository` haben bewusst keine Entity** | Bei `teilnahme` wäre `@Version` sogar nachteilig: Optimistic Locking meldete den Wettlauf zweier Meldungen erst beim Schreiben, `ON CONFLICT` entscheidet ihn ohne Wiederholung. Bei der Bilanz bildet die `Spieler`-Entity dieselben Spalten bereits ab. Bei `push_abo` wird jede Zeile in *einer* Anweisung geändert, und der Versandlauf läuft ausserhalb jeder Transaktion |
| **`AufstellungRepository` bündelt drei Tabellen in einer Abfrage** | Eine Entity gäbe es für das Ergebnis ohnehin nicht; drei Einzelabfragen wären drei Gelegenheiten, gegen verschiedene Stände zu rechnen |
| **`IN (:spielerIds)` statt `= ANY(:spielerIds)`** | `JdbcClient` setzt eine Liste selbst in Platzhalter um; `= ANY` bräuchte ein `java.sql.Array`. Preis: Eine leere Liste ergäbe `IN ()` und damit einen Syntaxfehler – der Dienst ruft die Abfrage nur mit mindestens einer Id auf |

**Fünf kleinere Schnitte aus S5 und S6 stehen nur noch am Code**, weil sie keinen Vertrag
berühren und ihre Herleitung in `S5_ALGORITHMUS.md` und den Klassenkommentaren steht. Der Grund
ist bei allen fünf derselbe – *eine* Stelle statt zweier: `Teamaufteilung` trägt **Indizes**, nicht
Spieler · die Zuteilungen werden in Laufreihenfolge geschrieben und über `ORDER BY id` gelesen,
damit die Antwort stabil bleibt (bis 03.11.2026 entschied dort bei Gleichstand der Seed über die
*Position* des Auswechselspielers) · `AufstellungService` liefert
`Aufstellung` samt aktiven Kategorien statt einer Spielerliste · die Umrechnung Hundertstel →
`NUMERIC(6,2)` liegt in `Teamergebnis` (`domain`), damit kein DTO auf die Service-Schicht
zugreift · die Reihenfolge beim Sperren (erst `teilnehmer_version`, dann die Zusagen) liegt im
`TerminService`. **Wer einen davon umbaut, liest zuerst den Klassenkommentar** – jeder nennt den
Fall, der ohne ihn durchfällt.

**Die Weggabelungen je Meilenstein, jeweils mit Datum und Herleitung in der Anleitung:** sechs aus
S4 (30.08., `S4_UMSETZUNG.md` 0.4) · vier für S5 und vier zu A24 (31.08. und 05.09.,
`S5_UMSETZUNG.md` 0.4/0.6) · vier weitere A bis D (06.09.) · vier für S7 (13.09.,
`S7_UMSETZUNG.md` 0.5, **drei davon gegen die Empfehlung**) · fünf für S8 (14.09.,
`S8_PUSH_UMSETZUNG.md` 0.5, **durchgängig entlang der Empfehlung**).

**Die fünf Entscheidungen aus S8, weil sie die Form des Datenmodells festlegen:**

| # | Weggabelung | Entschieden |
|---|---|---|
| A | Audit für An- und Abmeldung eines Abonnements | **nein** – der Zustand steht in `push_abo`, die Endpoint-Adresse ist personenbezogen, und „Adminaktionen ja, Nutzerhandlungen nein" gilt weiter. `AuditAktion` wächst von 27 auf **29** |
| B | `push_erinnerung_am` beim Verschieben zurücksetzen | **ja**, bei echter Zeitänderung – dieselbe Bedingung wie `teams_fixiert`. **Folge: Die Spalte ist an der `Termin`-Entity gemappt**, anders als `halle_abgesagt_am` |
| C | Versand nach dem Commit | **synchron, aber parallel** mit Gesamtfrist (10 s), kein `@Async`. Der Listener fängt jede Ausnahme selbst ab; offene Aufrufe werden abgebrochen und als Fehlversuch gebucht |
| D | Probeversand prüft die Schalter | **nein** – nur VAPID und ein eigenes Abonnement. Die Oberfläche zeigt `anlageAktiv` daneben |
| E | Vorgabewert von `push_aktiv` | **`true`**, A25(e) folgend. **Die Analogie zum Hallenmodus (`false`) trägt nicht:** Die Hallenabsage geht an einen Aussenstehenden, der nie zugestimmt hat; eine Push-Nachricht erreicht nur, wer im Browserdialog zugestimmt hat |

**Fünf Stellen, an denen die Umsetzung von S8 von der Anleitung abweicht** – Entscheidungen, keine
Versehen; die Begründung steht jeweils am Code. Zwei weitere (`PushTyp.PROBE`, die
Transaktionsführung des Listeners) sind in `AGENT_SERVER.md` nachgezogen und stehen deshalb nicht
mehr hier.

| Abweichung | Grund in einem Satz |
|---|---|
| `PushVersender#versende` liefert ein `CompletableFuture`, nicht die Antwort selbst | Die Nebenläufigkeit gehört in den Adapter: Eine synchrone Methode bräuchte einen eigenen Thread-Pool, und der naheliegende gemeinsame `ForkJoinPool` hat auf einem Pi die Grösse der Kernzahl – dreissig blockierende Aufrufe liefen darin fast seriell. `HttpClient#sendAsync` bringt seinen Ausführer mit |
| `fubo.push.erinnerung-aktiv` wird als **Feld im Rumpf** geprüft, nicht als `@ConditionalOnProperty` | Die Annotation wirkt auf `@Bean`-Methoden und Klassen, **nicht** auf eine `@Scheduled`-Methode – sie stünde dort wirkungslos und ohne Fehlermeldung, derselbe stille Ausfall wie ein vergessenes `@EnableScheduling` |
| Die Empfängerabfragen liefern **Abonnements**, nicht erst Spieler-Ids | Eine Abfrage statt zweier: Der Fall „keine Empfänger" braucht keine Sonderbehandlung (eine leere Id-Liste ergäbe `IN ()`), die Bedingungen stehen an *einer* Stelle, und die Zahl der Personen bleibt ableitbar |
| Neu: `utils/P256` | Web Push liest an drei Stellen P-256-Schlüssel – VAPID-Paar, `p256dh` eines Abonnements, ephemeres Paar je Nachricht. Dreimal derselbe Handgriff wäre dreimal dieselbe Gelegenheit, das Format falsch zu lesen, **und dieser Fehler bleibt stumm** |
| Die Gerätebezeichnung ist eine **Heuristik mit Markertabelle**, nicht der gekürzte `User-Agent` | Die ersten achtzig Zeichen eines üblichen Kopfes zeigen weder Browser noch Plattform. „Chrome auf Mac" leistet, wofür das Feld da ist; ein Fehlgriff kostet nichts, deshalb der Rohtext als Rückfall |

**Zwei Nachträge aus S8, die beim Weiterbauen zählen:**

- **`erinnerungsAuftrag()` und `erinnerungVersenden()` sind zwei Methoden mit je einer Aufgabe.**
  Die erste trägt `@Scheduled` und den Schalter und entscheidet, *ob* gelaufen wird; die zweite
  enthält die Arbeit. **Der Grund ist der Test:** Stünde die Schalterprüfung in der Arbeitsmethode,
  käme kein Testfall an ihr vorbei – im Testprofil steht der Schalter auf `false`, und zwar zu
  Recht. Ihn fürs Testprofil einzuschalten liesse den **Takt** mitlaufen, und ob er während eines
  Laufs feuert, hinge daran, ob der Lauf eine Fünfminutengrenze kreuzt.
- **`V014` lässt den Primärschlüssel unbenannt** (`id BIGSERIAL PRIMARY KEY`), obwohl
  `AGENT_SERVER.md` unter den Flyway-Konventionen `pk_` aufführt. Kein `CONSTRAINT pk_` steht in
  `V001` bis `V013`; ein einzelnes in `V014` wäre der Ausreisser. **Wer das anders will, ändert die
  Regel und nicht eine Migration** – angewandte Migrationen sind unveränderlich.

**Abweichungen aus S1, die im Datenmodell sichtbar sind:** `min_teilnehmer = 6`,
`anz_team_generator = 1`, `session_maximal_stunden = 1` (statt 8/2/8); `session.stage` heisst in
der zweiten Stufe `PROFILE_AUTHENTICATED`, weil auch Gäste sie erreichen.
`spieltag.termin.fk_termin_serie` hat bewusst kein `ON DELETE`.

**Fünf Entscheidungen vom 03.10.2026 (S9, Paket 1):**

| Festlegung | Grund |
|---|---|
| **Das Image wird auf dem Pi gebaut** (`build:` im Compose-Dienst), nicht auf dem Mac mit `docker save` | wie bei den übrigen Diensten des Stacks. Folge: Der Pi braucht einen Klon des Repositories |
| **Der Pi baut immer den aktuellen Stand von `main`** | `main` ist der freigegebene Stand, Denis merged `dev` dorthin. **Der Merge ist damit die Freigabe fürs Zielsystem** – ohne CI hängt „nichts Ungetestetes auf den Pi" allein daran. Folge: Das Image-Tag folgt der `pom.xml`-Version, sonst überschreibt ein Neubau das Rollback-Image |
| **`mem_limit: 1g`** für `fubo_backend` | rund 700 MB Heap bei `MaxRAMPercentage=70`; ohne Limit sähe die JVM den ganzen Pi |
| **Schwachstellenprüfung vorerst manuell** | Preis: Die Overrides in der `pom.xml` fallen nur auf, wenn jemand nachsieht |
| **Hostnamen vertagt** (Server am 24.10.2026 entschieden, siehe unten) | Eine Subdomain-Ebene unter `denis-kim.dev` ist Pflicht, sonst greift das kostenlose Cloudflare-Zertifikat nicht (S9 §12, Punkt 8) |

**Sechs Entscheidungen vom 04.10.2026 (Bestätigung der Namensänderung).** Die ersten drei hat der
Haupt-Entwickler auf Rückfrage getroffen, jeweils entlang der Empfehlung; die übrigen drei sind
Umsetzungsentscheidungen. Die daraus folgenden Regeln stehen in `AGENT_SERVER.md`.

| Festlegung | Grund |
|---|---|
| **Der Name steht im ersten Schritt**, am Vorgang – nicht wie das Passwort beim Reset im zweiten | Die Nachricht nennt den Namen, die PIN bestätigt genau ihn, und ein vergebener Name fällt **vor** dem Versand auf. Beim Passwort wäre das falsch: Es gehört weder in eine Tabelle noch in eine Mail. Ein Name ist kein Geheimnis |
| **Eigene Tabelle `profil.name_aenderung`** (`V015`), nicht `passwort_reset` mit Zweckspalte | Vier der sechs Reset-Abfragen bräuchten eine Zweckbedingung; eine vergessene machte die PINs austauschbar. Getrennt ist das baulich ausgeschlossen, und der Reset-Pfad bleibt unberührt. `namensaenderungUndPasswortResetBleibenGetrennt` prüft genau diesen Fall |
| **Drei eigene Fehlercodes** statt der `RESET_*`-Codes | Beide Vorgänge können gleichzeitig offen sein; der Client muss wissen, welches Formular betroffen ist, und die `RESET_*`-Texte sprechen vom Zurücksetzen |
| `/admin/name/aendern` antwortet **`202`**, nicht mehr `204` | `204` hiess „erledigt", und genau das stimmt nicht mehr. Ein Client, der nur `response.ok` prüft, merkt den Unterschied trotzdem nicht – deshalb steht die brechende Wirkung in 4.1 |
| **Grenzen aus `fubo.reset.*`**, aber eigene Zähler | Dieselbe Art PIN, also ein Satz Grenzen; zwei liefen auseinander. Eigene Felder in `FuboProperties` hätten drei Testklassen gebrochen, ohne dass jemand die Werte getrennt einstellen will |
| **`NAME_BELEGT` beim Einlösen rollt ganz zurück** – die Anforderung bleibt offen | Der Name kann zwischen beiden Schritten vergeben werden. Danach ist die Anforderung nicht mehr einlösbar, und die nächste entwertet sie. Sie beim Scheitern zu schliessen, bräuchte eine zweite Transaktion für einen Randfall |

**Sieben Entscheidungen vom 24.10.2026 (S9, Pi-Dateien und Nachprüfung).** Die Regeln für den Client
stehen in `S9_DEPLOYMENT.md` 5.1e.

| Festlegung | Grund |
|---|---|
| **Server-Hostname `tunnel-fubo-server.denis-kim.dev`** | Muster der übrigen Hosts (`tunnel-<name>.denis-kim.dev`), eine Subdomain-Ebene, vom Universal-SSL gedeckt. Der **Client-Hostname ist offen** |
| **Der Client muss unter einer Subdomain von `denis-kim.dev` liegen** (etwa `fubo-app.denis-kim.dev`); `fubo-app.dev` und `montags-kicker-app.dev` gehen nicht | Das Session-Cookie ist `SameSite=Lax`, der Server hat keinen CSRF-Schutz. Eine andere Site bekommt das Cookie nicht: PIN-Prüfung `200`, danach überall `401`. Aus dem Code abgeleitet, nicht im Browser erprobt |
| **`proxy_pass` mit Variable und `resolver 127.0.0.11`** | Ein fester Upstream bricht nginx beim Start ab, wenn `fubo_backend` fehlt – und legt alle Dienste des Pi lahm. Zudem folgt nginx einem neuen Container ohne Reload. Ausprobiert, nicht auf dem Pi |
| **Postgres-Datenverzeichnis als Bind-Mount in langer Schreibweise mit `create_host_path: false`** | Die kurze Form legt ein fehlendes Verzeichnis still an: Ohne gemountete SSD läge die Datenbank unbemerkt auf der SD-Karte |
| **`/actuator` in nginx gesperrt** (`location ^~ /actuator { return 404; }`) | `/actuator/health` ist `permitAll`; der Healthcheck läuft im Container und braucht nginx nicht |
| **`env_file` mit `format: raw`** (Compose ab 2.30.0, auf dem Pi v5.6.1) | In der Standardform ersetzt Compose `$name` im Wert still (aus `ab$cd${xy}ef` wurde `abef`), schneidet nach ` #` ab und entfernt Anführungszeichen – Passwörter wären still verändert. `raw` liest wie `java.util.Properties` |
| **Startprüfung der CORS-Allowlist in `CorsConfig`** (Vorbild `MailConfig`) | Der `Binder` reicht `${FUBO_CORS_ALLOWED_ORIGINS}` wörtlich durch, `@NotEmpty`/`@NotBlank` greifen nicht. **Bewusst nicht** abgewiesen: abschliessender Schrägstrich und Grossbuchstaben – `CorsConfiguration` entfernt den Schrägstrich und vergleicht ohne Rücksicht auf die Schreibweise |

### 6.3 Fallstricke, die weiter gelten

Jeder Punkt hat schon mindestens einmal Zeit gekostet.

**Konfiguration und Start**

- **Ein `${...}` in einer Fehlermeldung bedeutet immer fehlende Auflösung, nie einen falschen
  Wert.** Spring Boots `Binder` reicht unauflösbare Platzhalter wörtlich durch – anders als
  `@Value`. Deshalb prüft `PushConfig` die VAPID-Werte zusätzlich auf ein enthaltenes `${`;
  ohne diese Prüfung liefe die Anwendung mit dem Platzhalter als Schlüssel weiter. `--env-file`
  gilt nur für Docker Compose, nicht für die JVM; deshalb `spring.config.import`.
- **Die `.env` ist eine Properties-Datei mit drei Lesern und drei Parsern.** Anführungszeichen
  landen im Wert (kostete einen `550` beim Mailversand); ein `source .env` scheitert am `<` von
  `SMTP_ABSENDER`. Regel in `AGENT_SERVER.md`.
- **`target/classes` vergisst nichts.** Nach dem Umbenennen oder Löschen einer Ressource und
  nach jeder Änderung an `application.yml`: `./mvnw clean`.
- **Spring Boot 4 bringt Jackson 3, und das Wurzelpaket heisst `tools.jackson`** – nicht
  `com.fasterxml.jackson`. Betroffen sind `tools.jackson.databind.ObjectMapper` und
  `tools.jackson.core.type.TypeReference`; **nur die Annotationen**
  (`com.fasterxml.jackson.annotation`) sind geblieben. Ein Import aus der Jackson-2-Welt scheitert
  mit „Package `com.fasterxml.jackson.core` ist nicht vorhanden" – **und das ist der laute Teil.**
  - **Der stille Teil: Jackson 3 wirft ungeprüft.** `JsonProcessingException` gibt es nicht mehr,
    die Wurzel ist `tools.jackson.core.JacksonException` und erbt von `RuntimeException`. Ein
    `try`/`catch` um `writeValueAsString` ist deshalb **nicht mehr erzwungen**. Wer einen Fehler
    dort abfangen *will*, muss es von sich aus tun und daran denken, dass der Übersetzer nicht
    mehr erinnert.
  - **Kostete am 15.09.2026 einen Übersetzungslauf** in `WebPushVersender`. Vier Stellen im
    Bestand machten es längst richtig (`AuthorizationExceptionHandler`, `SpielerRepositoryImpl`,
    `AufstellungRepository`, `TeamGenerierungRepository`); **ein Blick auf eine davon hätte
    gereicht.**
  - **Merkregel für jedes neue Fremdpaket:** Erst nachsehen, ob der Bestand es schon benutzt, und
    wenn ja, wie. `grep -rn "<paket>" src/main` ist billiger als ein Übersetzungslauf.

**Flyway und JPA**

- **Flyway überspringt falsch benannte Migrationen stillschweigend** (doppelter Unterstrich).
  `validate-migration-naming: true` bleibt gesetzt.
- **Beispielcode gehört nicht in Migrationen.** Ein `:name` aus einer Anleitung ist für
  PostgreSQL ein Syntaxfehler (`42601`).
- **`ddl-auto=validate` prüft Spaltenexistenz und JDBC-Typcode, nicht die Zuordnung.**
  `CHAR(n)` braucht `@JdbcTypeCode(SqlTypes.CHAR)`; vertauschte gleichartige Spalten fallen nicht
  auf. Mapping-Fehler äussern sich als Kaskade von `UnsatisfiedDependencyException` – **nur die
  erste Logzeile benennt die Ursache.**
- **Tabellennamen aus den `CREATE TABLE`-Zeilen lesen, nie aus einem Constraint-Namen.**
  `fk_terminserie_spieler` gehört zu `spieltag.terminserie`, `fk_kontingent_spieler` zu
  `spieltag.generierung_kontingent`.
- **Wo JPA schreibt und natives SQL liest, muss geflusht werden** (`saveAndFlush`, nicht `save`).
  **Diese Regel stand hier schon, und S6 ist trotzdem hineingelaufen** – als Einzeiler ohne
  Fehlerbild schützt sie niemanden. Das Bild: `ErgebnisService#korrigieren` ändert das Ergebnis
  über die Entity, die Bilanzrechnung liest `spieltag.ergebnis` danach **per `JdbcClient`**. Ohne
  Flush rechnet sie gegen den *alten* Ausgang – und **die Zahlen bleiben dabei plausibel**, nur
  eben falsch. Zweiter Gewinn des Flushs: Der Sperrkonflikt fällt an der Aufrufstelle an statt als
  `UnexpectedRollbackException` beim Commit.
- **Die Bilanz-Neuberechnung hat zwei Ebenen, und beide sind nötig:** Die *innere* Unterabfrage
  grenzt auf die Beteiligten **dieses einen** Termins ein, die *äussere* zählt für sie über
  **alle** ihre Termine. Wer nur über den einen zählt, schreibt jedem Spieler die Bilanz dieses
  Spiels – und löscht seine Historie. Dazu `version = version + 1`, sonst schreibt eine
  gleichzeitig geladene `Spieler`-Entity die alte Bilanz still zurück. **Beides fällt nur einem
  einzigen Testfall auf**: zwei Termine, dann eine Korrektur am ersten.
- **`@Modifying` mit `clearAutomatically` löst Entities vom Persistence-Context.** Was danach
  gebraucht wird (Id, Name), vorher in lokale Variablen holen.
- **Ein natives `UPDATE` auf eine Versionsspalte verträgt sich nicht mit einer im selben Vorgang
  geladenen Entity.** `TeilnahmeService` liest den Termin deshalb nativ, nicht über `findById`.
  **Umgekehrt gilt dasselbe:** `termin.push_erinnerung_am` ist gemappt, weil `TerminService`
  es beim Verschieben über die Entity zurücksetzt – der Erinnerungsauftrag markiert dagegen
  nativ und lädt dabei keine Entity.

**Kontingent und Teilnehmeränderung (22.10.2026)**

- **Neuer Auslöser, neue Frage: öffnet er das Kontingent?** `teilnehmer_version` und
  `kontingent_version` sind getrennt, und die vier Methoden in `TerminRepositoryCustom` tragen den
  Unterschied im Namen. Wer eine Änderung am Teilnehmerkreis ergänzt, ruft die Variante *mit*
  Kontingent nur auf, wenn sich die **Besetzung** ändert: neue Zusage, Absage aus der Besetzung,
  Skill- oder Gast-Stufen-Änderung (Stand 28.11.2026). Die falsche Variante ist lauffähig und wirkt
  still: entweder bekommt jeder nach der Absage eines Wartenden einen weiteren Lauf, oder eine
  Änderung der Besetzung lässt das Kontingent zu.
- **Die Position zählt vor der Absage, nicht danach** (28.11.2026). Sie kommt aus der CTE `reihe`
  derselben Anweisung; ein Lesen nach dem Schreiben fände die Zeile nicht mehr in der Reihe, ein
  Lesen davor in einem eigenen Aufruf liesse ein Fenster. Beim Sperren gilt dasselbe über die
  Reihenfolge: erst `versionenErhoehenFuerSperrung`, dann die Zusagen zurücknehmen.
- **`neue_zusage` entsteht in derselben Anweisung wie der Upsert** (CTE `vorher` liest, `INSERT …
  ON CONFLICT` schreibt, beides im selben Snapshot). Wer das in „erst lesen, dann schreiben"
  zerlegt, öffnet ein Fenster, in dem zwei gleichzeitige Meldungen beide „neu" sehen.
- **`hatZugesagt` vergleicht Spieler über die Profil-Id und Gäste über den Namen**; ein `NULL`
  steht für „trifft nie". Ein Gast, der an einem Termin unter demselben Namen schon zugesagt hat,
  ist an dieser Stelle derselbe Teilnehmer – `gast_name` ist je Termin eindeutig, mehr
  Identität kennt die Teilnahme nicht.
- **Ein Lauf, der an `TEILNEHMER_GEAENDERT` scheitert, kostet kein Kontingent** – die Ausnahme
  rollt die Transaktion zurück. Vorher stand die Zeile unter dem alten Schlüssel „verbraucht",
  und der Wiederholungsversuch fand sie unter dem neuen Schlüssel frei; jetzt ist sie gar nicht erst
  geschrieben.
- **Migration `V016` ist hier nicht gegen PostgreSQL 17 gelaufen**, nur gegen 16: Vorbelegung
  (`kontingent_version = teilnehmer_version`), Umbenennung (`uq_kontingent` bleibt) und das
  Verhalten bestehender Zeilen sind von Hand geprüft. Der erste Testlauf prüft die Anwendung
  der Migration auf der Testdatenbank.
- **Das Restkontingent liest unter demselben Schlüssel wie das Verbuchen (22.10.2026).**
  `KontingentRepository#verbraucht` vergleicht mit `IS NOT DISTINCT FROM`, nicht mit `=`: Bei
  einem Gast ist `akteur_spieler_id` `NULL`, und `NULL = NULL` trifft nie – er sähe nach jedem Lauf
  die volle Zahl, und kein Spielerfall fiele auf. Akteur und Berechtigung kommen aus
  `TeamGenerierungService#akteur` und `#darfGenerieren`, **dieselben Methoden wie in
  `generieren()`**; wer dort eine Regel ändert, ändert beide Pfade zugleich – eine zweite Kopie
  würde abweichen. Die Fälle „Gast zählt über seinen Platz" und „Lauf und Anzeige stimmen
  überein" in `TeamGeneratorTests` sichern das.
- **Ein Lauf ist aus dem Seed allein nicht mehr nachrechenbar (22.10.2026).** Er hängt an der
  bisherigen Aufteilung, und die steht als abgelöste Generation in der Datenbank. Wer einen Lauf
  nachrechnet, nimmt Seed, Aufstellung *und* die vorherige Generation. Beim Löschen alter
  Generationen geht die Nachrechenbarkeit verloren.
- **Der Tie-Break entscheidet in `EXHAUSTIV` nichts mehr.** Alle Aufteilungen im Band sind
  gleichberechtigt; er wirkt nur noch beim Merken des Bestwerts in `HEURISTIK`. Wer ihn in
  `EXHAUSTIV` vermisst, hat die Auswahl gemeint, nicht die Zielfunktion.
- **Ein Test auf „liefert das Optimum" prüft das Optimum, nicht den Lauf.** Die Verfahren liefern
  jetzt *aus dem Band*; ein Fall, der das exakte Minimum erwartet, scheitert zufällig – je nach
  Seed. Geprüft wird `Bewertung ≤ Optimum + Band` (Vorbild: `TeamverfahrenTests#bewertungVon`). Das
  Optimum selbst liefern `ExhaustivVerfahren#optimum` und `HeuristikVerfahren#suchoptimum`
  (paketsichtbar).
- **`Teamaufteilung#kosten` ist seit dem 03.11.2026 nicht mehr die Zahl, nach der gewählt wird.**
  Sie ist die Summe (gespeichert als `differenz_teamstaerke`); gewählt wird nach
  `Zielfunktion#bewertung` (Engpass, dann Summe), und `optimum`/`suchoptimum` liefern die Bewertung.
  Wer `kosten()` gegen `optimum()` vergleicht, vergleicht zwei Einheiten – der Fall ist dann zufällig grün.
- **Eine Migration, die `configs.app_config` per SQL ändert und `version` fortschreibt, verschiebt den
  Seed-Stand** (03.11.2026). `ConfigServiceTests#seedDefaultsWerdenVollstaendigGelesen` prüft die Version
  einer frischen Datenbank wörtlich (seit `V017`: 1). Wer eine solche Migration schreibt, zieht die
  Erwartung im selben Zug nach; die Strukturprüfung findet das nicht, nur der Lauf.
- **Die Verfahren bekommen am Termin nur noch gerade Zahlen** (03.11.2026). Der `Teamrechner` nimmt den
  Springer vorher heraus. Fälle in `TeamverfahrenTests` mit ungerader Zahl prüfen das Verfahren, nicht
  den Lauf; der Lauf steht in `TeamrechnerTests`.
- **Tests, die ein Ergebnis erfassen, brauchen einen Eingeteilten (22.10.2026).** In
  `ErgebnisControllerTests` sind das bei `terminBereitFuerErgebnis(8)` die Positionen 0 bis 7;
  **Position 8 und 9 sind bewusst nicht eingeteilt**. Wer einen neuen Fall mit einem Gast oder
  einem weiteren Profil schreibt, legt dessen Zusage **vor** dem Lauf an, sonst gibt es ein `403`,
  das der Fall nicht erwartet. `SecurityConfigTests` erfasst mit leerem Körper und bekommt `400`
  vor dem Dienst – die Berechtigung steht dort nicht zur Prüfung.
- **`istEingeteilt` fragt nach `NULL` wie `hatZugesagt`.** Bei einer Spielersitzung ist der
  Gastname `NULL`, bei einer Gastsitzung die Profil-Id; der jeweils andere Vergleich ist
  `UNKNOWN` und trifft nie. Wer das für „egal" hält, gibt jedem Gast die Zuteilung eines Spielers.
- **Neue Felder in `TerminMitTeilnehmern` und `TerminDetails` zählen mit.** `kontingentGenerierung`
  ist das sechste Zusatzfeld; die Einzelansicht liest jetzt bis zu drei Zeilen zusätzlich
  (`zustand`, `hatZugesagt` – beim Admin übersprungen –, `verbraucht`), alle über Indizes
  (`uq_kontingent`). Das Feld gehört **nicht** in `TerminUebersicht`.
- **Tests, die `anz_team_generator` per SQL ändern, tun das vor dem ersten HTTP-Aufruf** – wie bei
  `max_teilnehmer`: `AppConfig` steckt danach im Persistence-Context. Der Fall „Grenze gesenkt"
  schreibt deshalb die Kontingentzeile direkt in die Tabelle, statt Läufe zu fahren.
- **Die Bruno-Collection kennt den neuen Fall noch nicht**, wenn Ordner `teams` nicht
  nachgezogen ist – siehe Bruno-Abschnitt.

**Transaktionen an der Commit-Grenze (S7, S8)**

- **`@TransactionalEventListener(AFTER_COMMIT)` läuft *innerhalb* des Commits**, mit noch
  gebundener Transaktionssynchronisation. Ein `@Transactional` in Voreinstellung (`REQUIRED`)
  schliesst sich dort der **bereits festgeschriebenen** Transaktion an: Die Schreibanweisung läuft
  durch, meldet keinen Fehler – **und steht hinterher nicht in der Tabelle.** Deshalb trägt der
  Absagezuhörer `Propagation.NOT_SUPPORTED`; das setzt die abgeschlossene Transaktion aus, und
  jedes `REQUIRED` darunter öffnet eine frische. **`REQUIRES_NEW` wäre auch falsch** – es hielte
  eine Transaktion über die HTTP-Aufrufe hinweg offen.
- **Kein HTTP innerhalb einer offenen Transaktion.** Der Versandlauf arbeitet in drei Phasen
  (Empfänger lesen, alle Aufrufe anstossen, Ergebnisse je Abonnement buchen) und trägt **nirgends**
  ein `@Transactional`: Jede `JdbcClient`-Anweisung ist ihre eigene Transaktion. Eine offene
  Transaktion während der Frist von 10 s blockierte eine Datenbankverbindung je Lauf.
- **Der Zuhörer fängt jede `RuntimeException` selbst ab.** Der Commit ist durch, die Absage steht,
  und nichts am Versand darf die Antwort an den Admin verändern. Die Nachricht ist dann verloren –
  der hinnehmbare Ausgang; ein `500` für eine gespeicherte Absage wäre es nicht.
- **Ein `401` vom Push-Dienst deaktiviert nichts und zählt nichts.** Er sagt etwas über **unseren**
  Schlüssel, nicht über das Abonnement, und trifft jedes gleichzeitig. Würde er wie ein
  Fehlversuch gebucht, löschte ein falsch gesetzter Schlüssel binnen weniger Läufe den gesamten
  Bestand – und die Wiederherstellung verlangte von jedem Spieler einen neuen Browserdialog.

**Tests**

- **Alles, was den Kontextstart überlebt, überlebt auch die Test-Transaktion.** Betrifft den
  `ApplicationRunner` des Bootstraps (deshalb stehen `ADMIN_*` und `fubo.mail.*` in
  `src/test/resources/application.yml`), den `BruteForceService` und den `ProfilStammdatenCache` –
  alle drei werden in `@BeforeEach` zurückgesetzt. **Und die `@Scheduled`-Aufträge:** deshalb steht
  `fubo.push.erinnerung-aktiv` im Testprofil auf `false`.
- **`REQUIRES_NEW` und `@Transactional` am Test vertragen sich nicht.** Die eigene Transaktion
  sieht die Testdaten unter READ COMMITTED nicht. Betrifft `PasswortResetControllerTests` und seit
  dem 04.10.2026 `AdminNamensaenderungTests`.
- **Eine Testklasse ohne Transaktion, die den Admin-Namen ändert, muss ihn zurückschreiben** – sonst
  scheitert in jeder folgenden Klasse die Admin-Anmeldung mit `401`, und die Ursache steht in einer
  ganz anderen Klasse. `AdminNamensaenderungTests` sichert Name, Passwort-Hash und den Namen des
  fremden Profils in `@BeforeEach`, schreibt sie in `@AfterEach` zurück und verwirft danach den
  `ProfilStammdatenCache`, weil die Rückstellung per SQL an ihm vorbeiläuft. Ihre Client-Adressen
  liegen in `203.0.113.100` bis `.199`.
- **Zwei echte PINs in einem Fall stimmen einmal in 100 000 Läufen überein.** Wo ein Fall zwei
  verschiedene braucht, ersetzt er den gespeicherten Hash durch den einer bekannten PIN – sonst
  fiele er selten und grundlos um.
- **Eine Änderung an `FuboProperties` bricht drei Testklassen**, die den Record von Hand bauen
  (`SessionAuthFilterTests`, `SessionCookieFactoryTests`, `BruteForceServiceTests`).
- **`sitzungsIdZu(token)` nur mit noch gültigem Token aufrufen** – jeder Stufenwechsel rotiert ihn.
- **`SMALLINT` kommt über `queryForMap` als `Integer` zurück**, über
  `queryForObject(..., Short.class)` als `Short`. Nicht miteinander vergleichbar.
- **Antworten über Jackson auswerten, nicht mit `contains` auf dem rohen JSON.**
- **`uq_termin_zeit UNIQUE (datum, uhrzeit)` ist global und trifft auch die Tests.** Jede Klasse
  braucht ihren eigenen Zeitstreifen in **beiden** Achsen. Vergeben: `TerminControllerTests`
  40 Tage/18:15, `TerminVerwaltungControllerTests` 120/19:45, `TeilnehmerlisteTests` 200/17:30,
  `SpielerControllerTests` 300/16:05, `TeamGeneratorTests` 500/20:15, `ErgebnisControllerTests`
  600 **rückwärts**/21:30, `HallenmodusTests` 700 **vorwärts**/19:00, seit S8 `PushVersandTests`
  **20:45** (Tage gemischt: morgen für die Erinnerung, 800 vorwärts für alles andere – **die
  Uhrzeit trägt dort allein**). **`ManuelleGenerierungTests` und `PushControllerTests` brauchen
  keinen** – sobald eine der beiden einen Streifen braucht, hat sich eine Terminabhängigkeit
  eingeschlichen. Das ist die schnellste Gegenprobe, die es dafür gibt.
- **Ein Erinnerungstermin darf nicht „zwei Stunden in der Zukunft" liegen.** Das Fenster ist
  `beginn > jetzt AND beginn <= jetzt + Vorlauf`; ein Termin zwei Stunden voraus hängt an der
  Tageszeit des Laufs und rutscht nach 22 Uhr über Mitternacht in die Vergangenheit.
  **Zuverlässig ist es umgekehrt:** den Vorlauf auf 48 Stunden setzen und den Termin auf **morgen**
  legen – morgen um 20:45 liegt von jeder Tageszeit aus zwischen 21 und 45 Stunden entfernt.
- **`PushVersandTests` rechnet mit `LocalDate.now()`, der Dienst mit der `Clock`-Bean in
  `Europe/Berlin`.** Auf einem Rechner in dieser Zone ist das dasselbe; in einem CI-Container mit
  UTC können die beiden „morgen" um einen Tag auseinanderliegen. **Wer die Klasse anfasst, stellt
  auf `LocalDate.now(uhr)` um** – die `Clock`-Bean ist injizierbar.
- **Eine Testklasse ohne `@Transactional` sieht die geplanten Aufträge.** Ohne Test-Transaktion
  sind angelegte Termine wirklich geschrieben, und der A18-Auftrag setzt geplante Termine nach
  Beginn auf `ABGESCHLOSSEN`, unter der Mindestzahl auf `ABGESAGT` – alle fünf Minuten. **Ein vergangener Termin, der `GEPLANT` bleiben
  soll, wird zur Zeitbombe.** `HallenmodusTests` legt ihn deshalb als `ABGESAGT` an;
  `PushVersandTests` legt seine Termine weit in die Zukunft.
- **Ein Rollback lässt sich in einer `@Transactional`-Testklasse nicht prüfen.** Die
  `@Transactional`-Methode des Dienstes nimmt an der Test-Transaktion teil; beim Scheitern
  markiert sie diese nur als „rollback-only", die Änderung steht aber weiterhin in der Zeile. Ein
  Fall wie „der Versand scheitert, und es bleibt kein Zustand zurück" prüft dort das Gegenteil
  dessen, was er soll – **und wäre grün.** Dasselbe gilt für jede Zusicherung auf einen Eintrag,
  den ein `AFTER_COMMIT`-Zuhörer schreibt. Deshalb tragen `HallenmodusTests` und
  `PushVersandTests` kein `@Transactional` und räumen von Hand auf.
- **Ein eigener `@Import`-Satz oder eigene `properties` kosten einen zweiten Anwendungskontext**
  und damit einen zweiten Datenbankcontainer. Drei Klassen haben einen
  (`PasswortResetControllerTests`, `HallenmodusTests`, `PushVersandTests`) – `AdminNamensaenderungTests`
  übernimmt den Satz von `PasswortResetControllerTests` **wortgleich** und kostet deshalb keinen
  weiteren; bei der letzten ist es
  unvermeidbar, weil sie eingerichtete VAPID-Schlüssel braucht, während das globale Testprofil sie
  leer lässt – genau dieser Zustand ist der `503`-Fall von `PushControllerTests`.
- **Termine für Lesetests entstehen per SQL, nicht über den Adminendpunkt.** Der Lesepfad soll
  unabhängig vom Schreibpfad prüfbar bleiben – und ein Termin in der Vergangenheit lässt sich über
  den Endpunkt gar nicht anlegen.
- **`now()` ist innerhalb einer Transaktion konstant.** Alle über Endpunkte angelegten Zusagen
  eines Testfalls tragen denselben Zeitstempel; die Reihenfolge fällt dann auf die `id` zurück.
  Meldezeiten deshalb per SQL setzen.
- **Wer `configs.app_config` per SQL ändert, muss es vor dem ersten HTTP-Aufruf tun.** Jeder Aufruf
  lädt über den Sitzungsfilter die Konfigurationszeile in den Persistence-Context; eine spätere
  Änderung bliebe für denselben Vorgang unsichtbar. **Der Test wäre grün und prüfte nichts.**
  Reihenfolge: Konfiguration setzen, Daten anlegen, genau einmal lesen.
- **`ck_app_config_teilnehmer` verlangt `max >= min`.** „Mindestzahl nur durch Wartende erreicht"
  braucht deshalb `min = max` und mehr Zusagen als beide.
- **Zeitgrenzen mit Abstand prüfen, nicht am Rand.** `fubo.zeitzone` steht ausdrücklich auch in
  `src/test/resources/application.yml`.
- **Eine Fallunterscheidung, deren einer Zweig unerreichbar ist, prüft nichts** (06.09.2026,
  kostete einen Lauf). `TerminService#aendern` setzte `teams_fixiert` mit `!beginn.isBefore(jetzt)`
  – für jeden künftigen Zeitpunkt wahr, also gesetzt statt gelöscht. Dass `pruefeNichtVergangen`
  oben schon jeden anderen Zeitpunkt ablehnt, machte den zweiten Zweig unerreichbar **und den
  Fehler unsichtbar**; der Kommentar daneben verteidigte die Bedingung sogar ausdrücklich.
  **Erkennungsmerkmal:** Wer eine Bedingung mit „steht hier ausdrücklich, obwohl sie nie anders
  ausgeht" begründet, hat eine geschrieben, die niemand liest – und niemand prüft.
- **Ein Testdaten-Helfer, der auf `aktiv` filtert, ändert sein Ergebnis, sobald der Fall etwas
  sperrt.** Die Auswahl muss **vor** der Sperre entstehen. Sonst prüft der Fall, dass sechs aktive
  Profile durchgehen – und ist grün, ohne den Ablehnungspfad je berührt zu haben.
- **Ein rückwärts zählender Testdaten-Parameter dreht die Erwartung** (31.08.2026, kostete einen
  Lauf): `zusageAnlegen(…, vorMinuten)` setzt `gemeldet_am = now() - vorMinuten`, die **grössere**
  Zahl meldet sich also **früher**. Jede solche Zahl trägt am Aufruf einen Kommentar mit der
  erwarteten *Position*. **Erkennungsmerkmal, wenn mehrere Fälle mit gespiegelter Reihenfolge
  fallen:** Ist der Fall, der die Sortierung unmittelbar prüft, grün, liegt der Fehler im Test.
- **Ein Testdoppel ohne `@Primary` bringt den Kontext gar nicht hoch, eines ohne `@Import`
  gar nichts.** `MailErsatzConfig` und `PushVersenderErsatzConfig` sind ausdrücklich zu
  importieren; **wer den Import vergisst, bekommt keinen Fehler** – die Anwendung nimmt dann den
  echten Versender und versucht, eine Nachricht zu verschicken. Beim Push endet das nicht in einer
  roten Zusicherung, sondern in einem Fehlversuch nach Ablauf der Frist.

**Sicherheit und Betrieb**

- **Ein Container ohne gesetztes Profil läuft mit `dev` – und damit mit einem Cookie ohne
  `Secure`.** `application.yml` setzt `spring.profiles.default: dev`, `application-dev.yml`
  schaltet `cookie-secure` ab. Am 03.10.2026 beim Schreiben des Dockerfiles gefunden; seither
  setzt das Image `SPRING_PROFILES_ACTIVE=prod` als Vorgabe. **Wer die Zeile entfernt, prüft das
  Cookie im Browser**, nicht nur den Healthcheck – der bliebe grün.
- **Der Maven-Wrapper braucht im JDK-Image `unzip`.** Ohne fällt er auf `tar xzf` zurück, und
  GNU tar liest kein ZIP. Steht im Dockerfile, fällt aber jedem auf die Füsse, der eine eigene
  Build-Stufe schreibt.

- **`Using generated security password` ist kein Indikator** – weder dafür noch dagegen, dass die
  Filterchain greift. Am Verhalten prüfen: ohne Cookie `401` mit `application/problem+json`,
  `/actuator/health` ohne Cookie `200`.
- **Der Brute-Force-Zähler ist zwischen PIN- und Admin-Login geteilt.** Fünf Vertipper beim
  Adminpasswort sperren auch den PIN-Login; die Meldung lautet dann `PIN_GESPERRT`.
- **`max-versuche-ip` und `fubo.reset.max-versuche` stehen beide auf 5**, deshalb greift die
  IP-Sperre vor dem Vorgangszähler. Das ist die gewünschte Staffelung.
- **Der `sub`-Anspruch des VAPID-JWT braucht ein Schema.** Eine nackte Adresse ohne `mailto:`
  lehnt Apple mit `BadJwtToken` ab – **und der Fehler fällt nur auf einem iPhone auf.**
  `PushConfig` prüft es beim Start.
- **Beim Auslesen des privaten VAPID-Schlüssels aus der DER-Struktur ist `tail -c 32` der teuerste
  Tippfehler.** Die Struktur endet mit dem **öffentlichen** Punkt; die letzten 32 Byte sind dessen
  Y-Koordinate – 43 Zeichen lang, sieht richtig aus, ist öffentlich bekannt. Der Skalar steht am
  **Anfang** (`tail -c +8 | head -c 32`). Eine Längenprüfung fängt das nicht ab; die Startprüfung
  auf „passt das Paar zusammen" schon.
- **Git über die Ordnerfreigabe hinterlässt Sperrdateien.** Nach jedem schreibenden Befehl
  `find .git \( -name 'tmp_obj_*' -o -name '*.lock' \) -delete`, sonst blockiert `HEAD.lock` den
  nächsten Commit. **Ohne Löschrecht auf dem Ordner geht das nicht** – der Ausweg ist die
  Löschfreigabe für den Projektordner; sie gilt je Sitzung. **Die Git-Identität ist nicht global
  gesetzt**: `git -c user.name=... -c user.email=... commit` verwenden.

**Bruno**

- **Ein `pre-request`-Skript kann den sichtbaren Körper überschreiben.** Bei „Konfiguration
  aendern" tat es das: Ein oben eingetipptes `halleEmail` erreichte den Server nie und kam beim
  Lesen als `null` zurück – das sah nach einem Fehler der Anwendung aus. **Kommt ein Feld
  unverändert zurück, zuerst das Skript lesen.** Seit dem 30.08.2026 gewinnt der Körper.
- **Der Cookie-Speicher gilt je Host.** Vier Gastanmeldungen gegen `localhost` überschreiben
  einander; die übrigen Sitzungstoken sind danach unerreichbar und wegen des gespeicherten
  SHA-256 nicht zu rekonstruieren. Dieselbe Falle in einer curl-Schleife mit `-c` (Jar
  *schreiben*) statt `-b` (Jar *senden*). Ausweg: `/admin/gast/freigeben`.
- **Bei jeder Vertragsänderung nicht nur den neuen Ordner anlegen, sondern die Feldzahlen und
  Meilensteinnummern der bestehenden Requests gegenlesen.** Am 25.09.2026 nannte „Konfiguration
  lesen" noch elf änderbare Felder (es sind 14 – `hallenModusAktiv` aus S7 war nie nachgetragen),
  ihr Skript liess das nur lesbare `halleAbsageVorlageEffektiv` in den Änderungs-Körper laufen, und
  der Ordner `system` nannte das Deployment noch „S8".

### 6.4 Verifikation

```bash
docker info > /dev/null                                    # muss durchlaufen
docker compose -f compose.dev.yml --env-file .env up -d
./mvnw clean verify
```

**Erwartet nach den Absagen (06.11.2026): 596 Fälle in 37 Klassen** – nachgezählt (591 + 5):
`TerminControllerTests` +1 (jetzt 28, neu `listeZaehltAbsagenVonSpielernUndGaesten`; Feldmengen von Liste
und Teilnehmerliste um `absagen` erweitert), `TeilnehmerlisteTests` +4 (jetzt 14, neu
`absagenStehenAlphabetisch`, `spielerUndGaesteStehenMitKennzeichenInDenAbsagen`,
`gesperrteProfileFehlenInDenAbsagen`, `dieAbsagenTragenKeineBewertung`; erweitert
`absagenErscheinenNichtInDerListe` und `eineGastAbsageNimmtDenGastAusDerListe`). Vorab liefen die drei
Abfragen gegen PGlite, und die Klassen ohne Spring-Annotationen sind übersetzt. **Lauf bei Denis am
06.11.2026: grün, 596/37** – Zahlen und Klassen wie vorab gezählt.

**Zuletzt grün am 28.11.2026 – 602 Fälle in 37 Klassen** (Kontingent nach Absage, Version 1.1.0).
Davor grün am 06.11.2026 – 596 Fälle in 37 Klassen (Absagen, Version 1.0.1).

**Erwartet nach den Punktsummen (05.11.2026): 591 Fälle in 37 Klassen** – nachgezählt (590 + 1):
`ManuelleGenerierungTests` +1 (jetzt 21, neu `dieGesamtpunkteZaehlenDenSpringerNicht`; umgeschrieben
`dieAntwortTraegtSiebenFelderUndKeinenSeed` und `gleichStarkeGruppenHabenGleicheGesamtpunkte`). Die Klasse
hat Spring-Kontext und war vorab **nicht übersetzt und nicht ausgeführt**. **Lauf bei Denis am 05.11.2026:
grün, 591/37** – Zahlen und Klassen wie vorab gezählt.

**Davor grün am 05.11.2026 – 591 Fälle in 37 Klassen** (Punktsummen im manuellen Lauf).

**Davor grün am 03.11.2026 – 590 Fälle in 37 Klassen** (Springer; zugleich der erste Lauf über alle
Änderungen seit dem 03.10.2026 – Namensbestätigung, A18, A15, Restkontingent, Durchmischung,
Erfassungsberechtigung, CORS, Gast absagen, Entfernen abgesagter Termine).

**Davor grün am 03.10.2026 – 483 Fälle in 34 Klassen** (S9 Paket 1 mit Spring Boot 4.1.1 und
den beiden Overrides, 0 Fehlschläge, 0 Fehler, nichts übersprungen). Verlauf: 148/16 (22.08.),
184 (23.08.), 244/22 (29.08.), 300/25 und 331/26 (S4, 30./31.08.), 385/29 (S5, 06.09.), 411/30
(S6, 12.09.), 431/31 und 434/31 (S7 samt Nachtrag, 13.09.), 483/34 (S8, 15.09.), **483/34
(S9 Paket 1, 03.10.)**.

**Erwartet nach dem Springer (03.11.2026): 590 Fälle in 37 Klassen** – nachgezählt (571 + 19):
`TeamverfahrenTests` +3 (jetzt 19), neue `TeamrechnerTests` 9, `TeamGeneratorTests` +4 (jetzt 59; zwei
Auswechselfälle durch sechs Springerfälle ersetzt), `MigrationTests` +2, `KonfigurationControllerTests`
+1; umgeschrieben ohne Zahländerung `ErgebnisControllerTests`, `ManuelleGenerierungTests`,
`ConfigServiceTests`. **Teilweise ausgeführt:** Die 28 Fälle der beiden kontextfreien Klassen liefen
mit JDK 21 gegen Stubs, 28 grün; Mutationsproben (Bewertung = Summe: 4 rot; Startteam vertauscht: 1
rot). `V001`–`V017` und das geänderte SQL (Bilanz, Zuteilungen, Springer-Index) liefen gegen PGlite.
Alles mit Spring-Kontext ist **nicht übersetzt und nicht ausgeführt**.
**Erster Lauf bei Denis (03.11.2026): 590 Fälle in 37 Klassen, 589 grün, einer rot** –
`ConfigServiceTests#seedDefaultsWerdenVollstaendigGelesen` erwartete `version = 0`; `V017` zählt die
Seed-Zeile beim Umschreiben auf 1 fort. Die Erwartung ist nachgezogen (siehe 6.3), **der Wiederholungslauf
am 03.11.2026 war grün: 590/37**. Zahlen und Klassen stimmten mit der Vorabzählung exakt überein.

**Erwartet nach der Namensbestätigung (04.10.2026): 493 Fälle in 35 Klassen** – vorab gezählt:
sechs Fälle aus `ZugangsdatenControllerTests` verlegt, 16 in der neuen `AdminNamensaenderungTests`.
`SecurityConfigTests` bleibt bei 26; der neue Pfad steht als Zusicherung im Bündelfall.
Committet; ein grüner Lauf ist nicht festgehalten.

**Erwartet nach der Erfassungsberechtigung (22.10.2026): 548 Fälle in 35 Klassen** – mit
`grep -c '^\s*@Test\s*$'` über `src/test` nachgezählt (538 + 10 in `ErgebnisControllerTests`, jetzt
34): Team A und Team B, Auswechselspieler (steht in `teams`), Admin (samt Bilanz und Audit),
Zusage nach dem Lauf, Wartende, abgesagt/nie gemeldet, nur in abgelöster Einteilung; Reihenfolge
(ohne Einteilung `409`, geplanter Termin `409`, vorhandenes Ergebnis bei Nicht-Eingeteiltem `403`).
`gastDarfErfassen` wurde zu `eingeteilterGastDarfErfassen` (der Gast ist zugesagt und eingeteilt).
**Nicht ausgeführt** – kein JDK 25, Maven, Docker, keine Spring-Jars in der Umgebung. Der Lauf
von `./mvnw clean verify` mit Docker steht aus, und er ist die erste Ausführung dieser Fälle, der
Abfrage `SQL_EINGETEILT` und der Durchmischung zusammen.

**Erwartet nach der Durchmischung (22.10.2026): 538 Fälle in 35 Klassen** – mit
`grep -c '^\s*@Test\s*$'` über `src/test` nachgezählt (528 + 7 in `TeamverfahrenTests`, jetzt 16, +
3 in `TeamGeneratorTests`, jetzt 53). **Teilweise ausgeführt:** `TeamverfahrenTests` lief mit
JDK 21 und Hilfsklassen für JUnit/AssertJ, 16 von 16 grün, plus Mutationsprobe. Die drei
Integrationsfälle (neuer Lauf liefert nie die bisherige Einteilung, auch nach Skill-Änderung nicht;
anderer Kreis hebt den Ausschluss auf; erster Lauf zieht aus dem Band), der Dienst und das
Repository sind **nicht kompiliert und nicht ausgeführt**. Der Lauf von `./mvnw clean verify` mit
Docker steht aus.

**Erwartet nach dem Restkontingent (22.10.2026): 528 Fälle in 35 Klassen** – mit
`grep -c '^\s*@Test\s*$'` über `src/test` nachgezählt (513 + 15 in `TeamGeneratorTests`): Restkontingent
vor dem ersten Lauf (mit `anzTeamGenerator = 2`, damit `erlaubt` und `uebrig` nicht zufällig
zusammenfallen); sinkt je Lauf bis `0` und der nächste Lauf liefert `409 KONTINGENT_ERSCHOEPFT`;
Lesen verbraucht nichts; Absage ändert nichts; neue Zusage, Skill- und Gast-Stufen-Änderung setzen
auf `erlaubt` zurück; Gast zählt über seinen Platz; Admin hat ein eigenes Kontingent; zwei Akteure
unabhängig; `null` ohne Berechtigung (nie zugesagt, Gast ohne Zusage, abgesagt); Wartende haben ein
Kontingent; `null` bei `ABGESAGT`/`ABGESCHLOSSEN`; gesenkte Grenze ergibt `0`, nie negativ; die
Termin-Liste trägt das Feld nicht. **Nicht ausgeführt** (kein JDK 25, Maven, Docker in der
Umgebung).

**Erwartet nach der A15-Änderung (22.10.2026): 513 Fälle in 35 Klassen** – nachgezählt:
`TeamGeneratorTests` ein Fall ersetzt durch 16 (+15: Absage öffnet das Kontingent nicht; neue
Zusage, Zusage nach Absage, Skill- und Gast-Stufen-Änderung öffnen es; wiederholte Zusage nicht;
`KEINE_ZUSAGE` für Nicht-Teilnehmer, Abgesagte, Zusage an anderem Termin, Gast ohne Zusage und Gast
nach Absage; Wartende, Admin und Gast mit Zusage dürfen; `404` vor `403`; `403` vor `409`;
Absage lässt die Einteilung veralten), `SpielerControllerTests` +1 (Sperren öffnet das Kontingent
nicht), `TerminControllerTests` +1 (Übergangslogik der Zusage). Bestehende Fälle erweitert um
`kontingent_version`-Prüfungen. **Der Lauf mit Testcontainers steht aus; die SQL ist von Hand
gegen PostgreSQL 16 gelaufen** (Details unten in 6.3).

**Erwartet nach der A18-Änderung (18.10.2026): 496 Fälle in 35 Klassen** – mit
`grep -c '^\s*@Test\s*$'` über `src/test` nachgezählt. `TerminControllerTests`: zwei Fälle zum
Stichtag ersetzt durch drei (+1); `TerminVerwaltungControllerTests`: ein Fall angepasst, zwei neue
(+2). Die SQL der Anweisung ist zusätzlich von Hand gegen PostgreSQL 16 gelaufen, einschliesslich
Wiederholung; **der Lauf mit Testcontainers steht aus.**

**S8 brachte 49 Fälle in drei neuen Klassen** – `PushVerschluesselungTests` (16),
`PushControllerTests` (15), `PushVersandTests` (17) –, dazu einen in
`KonfigurationControllerTests` (die beiden Push-Felder sind Pflicht) und zwei Pfadmuster als
Zusicherungen *innerhalb* der Bündelfälle von `SecurityConfigTests`, ohne neue Methode.
`ConfigServiceTests` war mit den Paketen 1 bis 4 schon abgedeckt.

**Beide Zahlen immer gleich ermitteln, nach dem Lauf aus den Berichten** – die Klassenzahl war
einmal falsch, weil sie fortgeschrieben statt gezählt wurde:

```bash
awk -F'[:,]' '/^Tests run:/ {t+=$2; k++} END {print k" Klassen, "t" Faelle"}' \
    target/surefire-reports/*.txt
```

**Der vorab gezählte Erwartungswert traf jedes Mal exakt** (`grep -c '^\s*@Test\s*$'` je Klasse) –
die *geschätzten* Zahlen dagegen nie: 377 statt 385 in S5, und für S8 nannte die Anleitung 471
statt der tatsächlichen 483. **Deshalb wird unmittelbar vor dem Lauf gezählt, nicht
fortgeschrieben.**

**Acht Klassen laufen ohne Spring-Kontext** – `SessionAuthFilterTests`,
`SessionCookieFactoryTests`, `BruteForceServiceTests`, `TeamverfahrenTests`, seit S8
`PushVerschluesselungTests`, dazu `MailConfigTests` (seit 29.08.2026, bis zum 24.10.2026 hier nicht
genannt), seit dem 24.10.2026 `CorsConfigTests` und seit dem 03.11.2026 `TeamrechnerTests`. Sie
brauchen zusammen wenige Sekunden und machen die Gegenprobe belastbar: **Sind alle acht grün und der
Rest rot, liegt ein Kontextfehler vor und kein Anwendungsfehler.**

**`SecurityConfigTests` bleibt bei 26 Fällen**, obwohl mit jedem Meilenstein Pfade dazukommen: Sie
stehen als Zusicherungen *innerhalb* der bestehenden Bündelfälle. **Wer die Fallzahl als Mass für
die Abdeckung liest, unterschätzt diese Klasse systematisch.** Namentlich eingetragen sind
inzwischen fünf Pfade, die sich nur im `/admin/`-Präfix unterscheiden.

**Scheitert ein Lauf, zuerst die Surefire-Berichte lesen, nicht die Maven-Zusammenfassung.** Bei
einem Kontextfehler meldet Spring Test jeden betroffenen Fall einzeln, aber nur der *erste* Bericht
je Kontextkonfiguration nennt die Ursache – alle anderen tragen
`ApplicationContext failure threshold (1) exceeded`. 115 Fehler bedeuten dann **eine** Ursache.
Kürzester Weg: `grep -h 'Caused by' target/surefire-reports/*.txt | tail -1`.

**Was der Testlauf nicht abdecken kann, decken die manuellen Prüflisten ab** – jeder Fall läuft in
einer zurückgerollten Transaktion und kann keine Sitzung wirklich ablaufen lassen, keine Mail
zustellen und kein Gerät erreichen. Die Listen stehen in `S2b_UMSETZUNG.md` (12.1),
`S3_UMSETZUNG.md` (10.1), `S4_UMSETZUNG.md` (11.1), `S5_UMSETZUNG.md` (13.1), `S6_UMSETZUNG.md`
(8.1), `S7_UMSETZUNG.md` (8.1) und `S8_PUSH_UMSETZUNG.md` (13.1); die zu S2b und S3 sind
abgearbeitet. Sie bleiben stehen – nicht als offene Aufgabe, sondern als Vorlage nach jeder
Änderung am jeweiligen Bereich.

Drei Punkte zur Gastverwaltung stehen in keiner Anleitung, die Bruno-Requests unter `admin/gast/`:

| Prüfpunkt | Erwartung |
|---|---|
| Als Gast anmelden, `sessionLeerlaufMinuten` auf 1, warten, `/admin/gast/lesen` | `belegt: true` mit `sitzungGueltig: false` – der Zustand, der den nächsten Gast aussperrt |
| Zweiten Gast über `baseUrlOhneCookie` anmelden, Platz freigeben, mit seinem Cookie `/auth/session/lesen` | `401`, nicht `200` – die Freigabe widerruft die Sitzung |
| `anzGuests` von 4 auf 2 senken bei vier belegten Plätzen | Plätze 3 und 4 mit `wirksam: false` und weiter `belegt: true`; gelöscht wird nichts |

**Die Bruno-Collection ist die zweite Hälfte der Verifikation.** Sie liegt unversioniert in
`~/Documents/bruno/fubo_server` und deckt alle 46 Endpunkte in acht Ordnern ab (`auth`, `admin`,
`termine`, `teams`, `ergebnis`, `halle`, `push`, `system`). Stand 24.10.2026; Format, Konventionen
und die Prüfschritte beim Nachziehen stehen in ihrer `README.md`.

## 7. Nächste Schritte

0. **Testlauf der Kontingentänderung (28.11.2026, Version 1.1.0)** – **erledigt: 602/37 grün, auf `dev`
   committet** (Vertrag, Code samt Tests, Anleitungen, Version; nicht gepusht). Für das Deployment: Tag `fubo-backend:1.1.0` in der Compose-Datei auf dem Pi **vor** dem
   Bau, vorher sicherstellen, dass kein altes `1.1.0` existiert (S9, Abschnitt 10, „Release 1.1.0").
   Der Client zieht danach nach (Anleitung, Abschnitt 6: Vertragskopie liegt schon byte-identisch in
   `client/harness/assets/`, `npm run api:typen`, Sperrgrund in `TeamsLeiste`, Nachbildungen in
   `src/test/mocks/termine.ts` und `e2e/hilfen/teams.ts`, Test in `TeamsSeite.test.tsx` aufteilen).
   *Davor:* **Testlauf der Absagen (06.11.2026)** – **erledigt: 596/37 grün, auf `dev` committet** (Vertrag, Code,
   Anleitungen, Version 1.0.1; nicht gepusht). Für das Deployment: Tag in der Compose-Datei auf dem Pi **vor**
   dem Bau auf `fubo-backend:1.0.1` (S9, Abschnitt 10).
   *Davor:* **Testlauf der Punktsummen (05.11.2026)** – **erledigt: 591/37 grün, auf `dev` committet** (Vertrag,
   Code, Anleitungen; nicht gepusht).
   *Vorheriger Punkt 0:* **Testlauf abschliessen** – **erledigt am 03.11.2026 (590/37 grün, `V017` gegen PostgreSQL 17)**. Offen bleibt daraus nur die Handprüfung: Ursprünglich (22.10.2026) hiess der Punkt: `./mvnw clean verify`, die A18- und
   A15-Änderung committen (**Reihenfolge nach `AGENT_SERVER.md`: Vertrag, Code, Anleitungen – alles
   ungepusht; `V016` läuft erstmals gegen PostgreSQL 17**) und für die Namensbestätigung eine Handprüfung mit echter Mail über Bruno – Umlaute und Name in der Nachricht,
   `202`/`204`, danach `ADMIN_NAME` in der `.env` und `adminName` in den Bruno-Umgebungen nachziehen.
1. **Die fünf Handprüflisten in einem Zug abarbeiten** – `S4_UMSETZUNG.md` 11.1,
   `S5_UMSETZUNG.md` 13.1, `S6_UMSETZUNG.md` 8.1, `S7_UMSETZUNG.md` 8.1,
   `S8_PUSH_UMSETZUNG.md` 13.1, dazu die drei Punkte aus 6.4. Die wertvollsten Punkte:
   - **S7: Hier gehen echte Mails raus.** Vorher `halle_email` auf eine eigene Adresse setzen. Die
     beiden nicht automatisierbaren Punkte sind die **Mail im Posteingang** (Umlaute, Datenblock,
     Betreff) und die **Sommer-/Winterzeitgrenze** – die Stelle, die am ehesten **still** falsch
     ist.
   - **S8: Hier geht wirklich eine Nachricht auf ein Gerät.** Das ist der einzige Beleg dafür, dass
     der Browser die Nutzlast **öffnen** kann – der Push-Dienst nimmt auch eine falsch
     verschlüsselte Nachricht mit `201` an. Ohne Client-Track braucht es dafür ein Abonnement aus
     einem echten Browser; die Beispieladresse der Bruno-Collection zeigt bewusst auf
     `push.example.invalid` und ist unzustellbar.
   - **A24:** Fünfmal derselbe Aufruf muss fünfmal `200` liefern, und `spieltag.team_generierung`
     muss danach **unverändert** sein.
   - **S6:** Die SQL-Gegenprobe, die die Bilanz gegen die Ergebnisse zählt – sie steht wiederholbar
     im Bruno-Ordnerkommentar `ergebnis/`, **mit `LEFT JOIN`**: Ohne ihn findet sie genau den
     Fehler nicht, bei dem eine Bilanz stehen bleibt, obwohl sie auf null gehörte.
2. **Client-Track informieren.** Der Vertrag steht bei 46 Endpunkten; die Push-Zeilen in 4.1 sind
   **verbindlich**. **Neu und brechend:** der zweistufige Namenswechsel (4.1, „Sieben brechende
   Änderungen") – er gehört in C4. Weiter gilt: **`TERMIN_NICHT_ABGESAGT` gibt es nicht**, und wer vor dem
   12.09.2026 generiert hat, generiert wegen der vier `nullable`-Korrekturen neu.
3. **S9: Härtung und Deployment** (14 h), Anleitung `harness/tmp/S9_DEPLOYMENT.md`. **Paket 1
   (Abhängigkeiten, Dockerfile) ist verifiziert und auf `dev` committet.** Fünf Punkte aus S5 bis S8
   gehören in die weiteren Pakete:
   - die **Messung von `MAX_EXHAUSTIV` auf der Zielhardware**,
   - die Frage, ob 30 Tage Audit-Aufbewahrung für den Speicher des Pi reichen,
   - **ein Satz zum Absender in der Betriebsdokumentation** – mit S7 erscheint `SMTP_ABSENDER` zum
     ersten Mal ausserhalb des Projekts, nämlich beim Hallenbetreiber,
   - die **Sicherung des VAPID-Schlüsselpaars**: Geht es verloren, muss jeder Spieler erneut
     zustimmen,
   - ~~`TZ=Europe/Berlin` im Compose-Dienst und ausgehendes HTTPS zu den Push-Diensten~~ – **erledigt
     am 24.10.2026:** `TZ` steht in beiden FuBo-Diensten; ausgehendes HTTPS braucht keine Freigabe,
     weil `my_server_network` ein gewöhnliches Bridge-Netz ohne `internal: true` ist.

**Offene Punkte, die keine Aufgabe für heute sind:**

- **Die Mindestzahl der automatischen Absage wird beim Lauf gelesen, nicht am Termin festgehalten.**
  Eine Änderung nach Terminbeginn wirkt noch bis zu 35 Minuten auf unentschiedene Termine. Die
  Alternative – die Mindestzahl am Termin speichern (neue Spalte, Migration, Regel für den Zeitpunkt) –
  ist nicht gebaut; nachrüsten nur auf Anforderung.
- **Handprüfung der automatischen Absage:** Ein Termin in der Vergangenheit lässt sich nicht anlegen
  (Punkt 4 unter „Termine"). Also: Termin anlegen, `datum`/`uhrzeit` per SQL zurückdatieren,
  `minTeilnehmer` über der Zusagenzahl lassen, bis zu fünf Minuten warten, Status und Anwendungslog
  prüfen.
- **`MAX_EXHAUSTIV = 24` ist gesetzt, nicht gemessen.** `C(24,12) ≈ 2,7 Mio.` ist auf einem
  Entwicklungsrechner tragbar; ob auch auf dem Raspberry Pi 5, zeigt erst eine Messung auf der
  Zielhardware – sie gehört zu S9. **Mit A24 ist die Grenze zugleich der einzige Schutz vor
  Dauerläufen**, weil der manuelle Lauf kein Kontingent kostet.
- **Alte Generierungsläufe werden nie aufgeräumt.** Belanglos, solange Termine bestehen;
  `ON DELETE CASCADE` nimmt sie mit dem Termin.
- **Der manuelle Lauf hinterlässt nur den Audit-Eintrag**, und der wird nach 30 Tagen gelöscht.
  Bewusst so entschieden; wird es zum Problem, ist die Antwort die Migration aus
  `S5_UMSETZUNG.md` 0.6 – **nicht** eine längere Löschfrist, denn die Frist gilt dem Personenbezug
  und nicht der Nachvollziehbarkeit von Rechnungen.
- **`configs.app_config.anz_guests` gilt im manuellen Lauf nicht.** Der Wert begrenzt gleichzeitige
  Gastsitzungen, nicht Mitspieler auf dem Platz; die Summe begrenzt `max_teilnehmer`.
- **Läufe von vor `V017` zeigen keinen Springer** (03.11.2026), auch bei ungerader Zahl; ihr damaliger
  Auswechselspieler zählt in der Bilanz weiter mit. Ein Wechsel von `auswechsel_modus` wirkt nur auf
  künftige Läufe.
- **Die Handprüfung des Springers** gehört zu den Handprüflisten: ungerade Zahl zusagen lassen, Bruno
  „Teams generieren" (Springer genannt, im grösseren Team markiert), die SQL-Gegenprobe aus der
  Beschreibung (Startteam ohne Springer nicht stärker), Ergebnis erfassen und die Bilanz des Springers
  prüfen (unverändert).
- **Die Zeitzone der Datenbanksitzung ist nicht gesetzt.** Ohne Folge, solange alle Zeitvergleiche
  über die `Clock`-Bean laufen und jeden Zeitpunkt als Parameter übergeben – S5, S7 und S8 halten
  das durchgängig ein. Sobald eine Abfrage `current_date` oder `current_time` benutzt, gehört
  `TimeZone` in die Datenbankkonfiguration.
- **Ein Wechsel des VAPID-Paares entwertet alle bestehenden Abonnements.** Die Zeilen bleiben
  stehen und der Push-Dienst antwortet `401`; deaktiviert wird dabei nichts – zu Recht, der Fehler
  liegt beim Server. **Heilung ist nur ein neuer Browserdialog je Gerät.** Deshalb gehört das
  Schlüsselpaar in die Sicherung.
- **Betriebsaufgabe ohne Code:** Custom Domain `app.<domain>` in Cloudflare Pages einrichten. Ohne
  sie funktioniert die Anmeldung produktiv nicht – `pages.dev` steht auf der Public Suffix List und
  wäre gegenüber `api.<domain>` cross-site, mit `SameSite=None; Secure`, zwingendem CSRF-Schutz und
  einem Cookie, das Safari und der Chrome-Inkognito-Modus blockieren. Ebenfalls offen:
  Pages-Preview-Deployments, in denen der Login bauartbedingt nicht funktioniert.

**Profildaten** (Vorgehen steht): Reale Daten liegen ausserhalb des Server-Repositories – derzeit
in `PRJ_FuBo/db_prod_data/`. Pfad in `FUBO_LOCAL_SEED`, Einspielen über `scripts/seed-lokal.sh`.
Der anonymisierte 30er-Satz liegt in `scripts/data/`, der 12er-Demosatz läuft automatisch in Dev
und Test.

## 8. Weitere Anweisungen

- **Repository:** Wurzel `server/`, gearbeitet wird auf **`dev`**, `main` bleibt der freigegebene
  Stand. Commit-Nachrichten nach Conventional Commits **ohne** Scope, Umlaute transliteriert.
  **Ohne ausdrückliche Anweisung nichts nach `main` mergen und nichts pushen.**
- **Nicht committen, solange ein Testlauf aussteht.** Ein Commit ist Denis' Abschluss eines
  verifizierten Pakets.
- **Getrennte Repositories:** Server und Client lassen sich nicht gemeinsam committen.
  Vertragsänderungen deshalb **immer zuerst** in `server/fubo-api.json`; der Client-Track zieht
  danach nach.
- **`.env` nie einchecken.** Dokumentation in deutscher Sprache, **keine realen Personennamen** in
  Code, Testdaten oder Dokumentation – besonders nicht in Migrationen, die unveränderlich sind und
  dauerhaft in der Git-Historie stehen. **Das VAPID-Schlüsselpaar gehört ebenfalls nie in eine
  Datei des Repositories**, auch nicht als Beispiel; die Testvektoren aus RFC 8291, Anhang A sind
  die Ausnahme, weil sie veröffentlicht sind und zu keinem Server gehören.
- **Nach Abschluss eines Arbeitspakets:** verifizieren, diesen Handoff fortschreiben, die
  Vorfassung unter `harness/archive/` ablegen, `/PRJ_FuBo/harness/CONTEXT_HANDOFF.md` nachziehen
  und die Bruno-Collection um die neuen Endpunkte ergänzen. Verbindliche Regeln aus der Umsetzung
  gehören in `AGENT_SERVER.md` – **nicht** zusätzlich hierher, sonst laufen beide auseinander.
