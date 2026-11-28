package de.fubo.appserver.repository.spieltag;

import de.fubo.appserver.domain.spieltag.AutomatischerAbschluss;
import de.fubo.appserver.domain.spieltag.Erinnerungstermin;
import de.fubo.appserver.domain.spieltag.Hallentermin;
import de.fubo.appserver.domain.spieltag.TerminEintrag;
import de.fubo.appserver.domain.spieltag.TerminStatus;
import de.fubo.appserver.domain.spieltag.Terminverwendung;
import de.fubo.appserver.domain.spieltag.Terminzustand;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * JDBC-Teil des {@link TerminRepository} (S4, Abschnitte 2 bis 4).
 *
 * <p><b>Der Klassenname ist nicht frei waehlbar:</b> Spring Data findet die Implementierung
 * ausschliesslich ueber die Konvention "Name des Repository-Interface + Impl". Eine Klasse
 * mit anderem Namen wird stillschweigend ignoriert - das Repository laesst sich dann zwar
 * erzeugen, der Aufruf scheitert aber zur Laufzeit.
 */
class TerminRepositoryImpl implements TerminRepositoryCustom {

    /**
     * Gemeinsamer Rumpf beider Leseabfragen; die {@code WHERE}-Bedingung kommt je Aufruf dazu.
     *
     * <h2>Warum eine Aggregation und kein zweiter Aufruf je Termin</h2>
     * Die Liste braucht je Termin drei Dinge aus zwei Tabellen: die Stammdaten, die Zahl der
     * Zusagen und die eigene Rueckmeldung. Ein {@code JOIN} ohne Aggregation lieferte je
     * Teilnahme eine Zeile - der Termin erschiene dann so oft, wie er Rueckmeldungen hat.
     * Ein zweiter Aufruf je Termin waere ein N+1-Problem.
     *
     * <h2>{@code count(*) FILTER (WHERE tn.zusage)} statt {@code count(tn.id)}</h2>
     * Sonst zaehlte die Abfrage die Absagen mit. Der {@code FILTER}-Zusatz ist Standard-SQL
     * und hier lesbarer als ein {@code sum(CASE ...)}.
     *
     * <h2>{@code bool_or(...) FILTER (...)} fuer die eigene Rueckmeldung</h2>
     * <b>Abweichung von der Anleitung</b> (Abschnitt 2.3), die {@code max(CASE ... THEN
     * tn.zusage::int END)} vorschlaegt. Die Ueberlegung dahinter ist dieselbe und traegt
     * beides: Je Termin passt hoechstens eine Zeile auf den Aufrufer
     * ({@code uq_teilnahme_spieler} beziehungsweise {@code uq_teilnahme_gast}), die
     * Aggregation waehlt also aus null oder einer Zeile. {@code bool_or} spart dabei die
     * Umwandlung nach {@code int} und zurueck - der Wert kommt als {@code Boolean} an, und
     * {@code null} bedeutet weiterhin "noch nicht gemeldet". Genau diese Unterscheidung ist
     * der Zweck: {@code null} ist nicht {@code false}, das Frontend zeigt drei Zustaende.
     *
     * <h2>Der Vergleich mit {@code null} ist beabsichtigt</h2>
     * {@code :gastName} ist nur bei einer Gastsitzung gesetzt, {@code :spielerId} nur bei
     * einer Spielersitzung. Der jeweils andere Vergleich lautet dann {@code spalte = NULL}
     * und ergibt {@code UNKNOWN} - die Bedingung trifft also nie. Das spart einen zweiten
     * Abfragezweig. <b>Wer {@code NULL} hier fuer "egal" haelt, dreht die Bedingung spaeter
     * versehentlich um</b> und liefert jedem Aufrufer die Rueckmeldung eines Fremden.
     *
     * <h2>Die Absagen zaehlen nur aktive Profile und Gaeste (06.11.2026)</h2>
     * {@code count(*) FILTER (WHERE NOT tn.zusage AND (tn.spieler_id IS NULL OR s.aktiv))}.
     * Beim Sperren eines Profils werden seine kuenftigen Zusagen in Absagen umgewandelt
     * ({@code TeilnahmeRepository#zusagenZuruecknehmen}); ohne den Filter stuende dort eine
     * Absage, die der Spieler nie gegeben hat. <b>Dieselbe Bedingung steht in
     * {@code TeilnahmeRepository#findeAbsagen}</b> - Zahl und Namensliste muessen
     * uebereinstimmen. {@code zusagen} bleibt ungefiltert wie bisher. {@code NOT tn.zusage}
     * ist bei einem Termin ohne Teilnahme {@code NULL} (die Zeile aus dem {@code LEFT JOIN}),
     * der Filter trifft dann nicht - die Zahl ist {@code 0}.
     *
     * <p>Der {@code LEFT JOIN} auf {@code profil.spieler} vervielfacht nichts: Je Teilnahme
     * gibt es hoechstens ein Profil.
     *
     * <h2>{@code GROUP BY t.id}</h2>
     * Genuegt, weil {@code t.id} der Primaerschluessel ist: PostgreSQL leitet die uebrigen
     * Spalten von {@code termin} daraus funktional ab.
     */
    private static final String SQL_RUMPF = """
            SELECT t.id,
                   t.serie_id,
                   t.datum,
                   t.uhrzeit,
                   t.ort,
                   t.status,
                   t.teilnehmer_version,
                   t.version,
                   t.halle_abgesagt_am,
                   count(*) FILTER (WHERE tn.zusage)              AS zusagen,
                   count(*) FILTER (WHERE NOT tn.zusage
                                      AND (tn.spieler_id IS NULL OR s.aktiv))
                                                                  AS absagen,
                   bool_or(tn.zusage) FILTER (WHERE tn.spieler_id = :spielerId
                                                 OR tn.gast_name  = :gastName)
                                                                  AS eigene_rueckmeldung
              FROM spieltag.termin t
              LEFT JOIN spieltag.teilnahme tn ON tn.termin_id = t.id
              LEFT JOIN profil.spieler s     ON s.id = tn.spieler_id
            """;

    /**
     * Die Uebersicht: alles ab dem Stichtag, in zeitlicher Reihenfolge - ohne Stichtag alles.
     *
     * <p><b>Hier bedeutet {@code NULL} ausdruecklich "keine Grenze"</b>, anders als bei
     * {@code :spielerId} und {@code :gastName} im Rumpf, wo {@code NULL} "trifft nie" heisst.
     * Beides steht an der jeweiligen Stelle im SQL, nicht im Dienst.
     *
     * <p><b>Der {@code CAST} ist noetig:</b> Ein {@code NULL}-Parameter hat keinen Typ, und
     * PostgreSQL kann ihn in {@code ? IS NULL} nicht herleiten ("could not determine data
     * type of parameter"). Dasselbe Muster wie in {@code KontingentRepository}. Der Parameter
     * kommt zweimal vor; beide Stellen tragen denselben Wert.
     *
     * <p><b>Abgesagte Termine bleiben enthalten.</b> Der Spieler soll sehen, dass sein
     * Training ausfaellt, statt einen Termin vorzufinden, der spurlos verschwunden ist;
     * {@code status} unterscheidet sie. Eine Filterung waere ausserdem eine Entscheidung
     * ueber die Anzeige, und die gehoert ins Frontend.
     */
    private static final String SQL_UEBERSICHT = SQL_RUMPF + """
             WHERE (CAST(:ab AS date) IS NULL OR t.datum >= CAST(:ab AS date))
             GROUP BY t.id
             ORDER BY t.datum, t.uhrzeit
            """;

    /** Die Einzelansicht: derselbe Rumpf, nur auf eine Id eingegrenzt. */
    private static final String SQL_EINZELN = SQL_RUMPF + """
             WHERE t.id = :terminId
             GROUP BY t.id
            """;

    /**
     * Legt einen Termin an - oder nichts, wenn der Zeitpunkt belegt ist.
     *
     * <p>{@code ON CONFLICT ON CONSTRAINT} und nicht {@code ON CONFLICT (datum, uhrzeit)}:
     * Der benannte Constraint macht sichtbar, welche Bedingung gemeint ist, und bricht
     * auffaellig, falls sie einmal umbenannt wird. Dasselbe Muster wie bei
     * {@code SpielerRepository#nullwerteAnlegen}.
     *
     * <p>{@code status}, {@code teilnehmer_version}, {@code teams_fixiert} und {@code version}
     * bleiben ungenannt und ziehen ihre Vorgabewerte aus {@code V005}. Das ist hier richtig
     * und nicht zufaellig: Ein neuer Termin ist immer {@code GEPLANT}, hat noch keine
     * Teilnehmer und wurde noch nie geschrieben.
     */
    private static final String SQL_EINFUEGEN = """
            INSERT INTO spieltag.termin (serie_id, datum, uhrzeit, ort)
            VALUES (:serieId, :datum, :uhrzeit, :ort)
            ON CONFLICT ON CONSTRAINT uq_termin_zeit DO NOTHING
            RETURNING id
            """;

    /**
     * Erhoeht die Zaehler eines Termins: immer {@code teilnehmer_version}, auf Wunsch auch
     * {@code kontingent_version}.
     *
     * <p><b>Zwei Zaehler, weil zwei Fragen</b> (A15, Ergaenzung vom 22.10.2026):
     * {@code teilnehmer_version} beantwortet "hat sich der Kreis geaendert" und steigt bei
     * jeder Teilnehmeraenderung; {@code kontingent_version} beantwortet "darf wieder
     * generiert werden" und steigt nur, wenn sich die Besetzung aendert. <b>Die Absage einer
     * wartenden Zusage erhoeht nur die erste</b>; eine Absage aus der Besetzung beide (Regel vom
     * 28.11.2026). Welcher Fall vorliegt, weiss der Aufrufer aus der Rueckmeldeanweisung.
     *
     * <p><b>{@code version} wird mit hochgezaehlt</b>, obwohl es die Spalte des Optimistic
     * Locking ist: Die Regel aus {@code AGENT_SERVER.md} verlangt das fuer jede
     * {@code version}-Spalte, die per SQL geaendert wird. Wer den Termin gerade zum
     * Bearbeiten offen hat, laeuft danach in {@code 409 DATEN_VERALTET} - und das ist
     * richtig, denn der Teilnehmerkreis ist ein anderer geworden.
     *
     * <p><b>Deshalb darf im selben Vorgang keine verwaltete {@code Termin}-Entity geladen
     * sein.</b> Ihre Version im Speicher waere danach veraltet, und der naechste Flush
     * scheiterte an einem Sperrkonflikt, den niemand verursacht hat. Die Rueckmeldung liest
     * den Termin deshalb ueber {@link #SQL_EINZELN} und nicht ueber {@code findById}.
     */
    private static final String SQL_TEILNEHMER_VERSION = """
            UPDATE spieltag.termin
               SET teilnehmer_version = teilnehmer_version + 1,
                   kontingent_version = kontingent_version
                                        + CASE WHEN :kontingent THEN 1 ELSE 0 END,
                   version            = version + 1
             WHERE id = :terminId
            """;

    /**
     * Der Nachtrag aus S3: Eine Skillaenderung zaehlt als Teilnehmeraenderung (A15).
     *
     * <p><b>Der Zeitpunkt kommt als Parameter, nicht aus {@code current_date} und
     * {@code current_time}.</b> Die Anleitung schlaegt die beiden Datenbankfunktionen vor;
     * sie richten sich nach der Zeitzone der <i>Datenbanksitzung</i>, und die steht in einem
     * Container auf UTC. Damit haetten Anwendung und Datenbank zwei verschiedene
     * Vorstellungen davon, was "kuenftig" heisst - im Sommer zwei Stunden auseinander. Der
     * Parameter kommt aus derselben {@code Clock}-Bean wie alle uebrigen Zeitvergleiche.
     *
     * <p>{@code datum + uhrzeit} ergibt in PostgreSQL einen {@code timestamp} ohne Zeitzone -
     * genau der Typ, als den der Treiber ein {@code LocalDateTime} bindet. Die Spalten sind
     * Ortszeit, der Parameter ist es auch.
     *
     * <p>{@code EXISTS} statt {@code JOIN}: Ein Join lieferte je Teilnahme eine Zeile und
     * zaehlte den Termin mehrfach hoch, sobald ein Spieler dort mehr als einmal steht - was
     * {@code uq_teilnahme_spieler} zwar ausschliesst, aber ein Join macht die Abfrage von
     * dieser Zusicherung abhaengig, ohne dass es jemand sieht.
     */
    private static final String SQL_TEILNEHMER_VERSION_SPIELER = """
            UPDATE spieltag.termin t
               SET teilnehmer_version = t.teilnehmer_version + 1,
                   kontingent_version = t.kontingent_version + 1,
                   version            = t.version + 1
             WHERE t.status = 'GEPLANT'
               AND (t.datum + t.uhrzeit) > :jetzt
               AND EXISTS (SELECT 1
                             FROM spieltag.teilnahme tn
                            WHERE tn.termin_id  = t.id
                              AND tn.spieler_id = :spielerId
                              AND tn.zusage)
            """;

    /**
     * Die Zaehler beim Sperren eines Profils (Nachtrag aus S4; Regel vom 28.11.2026).
     *
     * <p><b>Dieselbe Auswahl der Termine wie {@link #SQL_TEILNEHMER_VERSION_SPIELER}</b> -
     * kuenftig, geplant, mit Zusage des Profils; die Begruendungen dort gelten hier ebenso.
     * Verschieden ist nur {@code kontingent_version}: Sie steigt <b>je Termin</b> nur dort, wo
     * das Profil in der Besetzung steht.
     *
     * <h2>Die Position wird je Termin abgeleitet</h2>
     * Die Unterabfrage nummeriert die Zusagen des Termins ({@code t.id}) wie die
     * Teilnehmerliste und {@code AufstellungRepository} ({@code ORDER BY gemeldet_am, id}) und
     * nimmt die Zeile des Profils. Nichts davon ist gespeichert - die Reihenfolge wird nie
     * gespeichert, sie wird abgeleitet.
     *
     * <p><b>Gesperrte Profile werden hier bewusst nicht herausgefiltert</b>
     * ({@code profil.spieler.aktiv} fehlt in der Unterabfrage). Die Profilverwaltung schreibt
     * {@code aktiv = false} vor diesem Schritt fest ({@code saveAndFlush}); mit dem Filter fehlte
     * das gesperrte Profil in seiner eigenen Reihe, und das Kontingent oeffnete sich nirgends.
     * Andere gesperrte Profile haben an einem kuenftigen Termin keine Zusage mehr.
     *
     * <p><b>Zwei Anweisungen statt eines Schalters.</b> Bis zum 28.11.2026 teilten sich Sperren und
     * Skillaenderung eine Anweisung mit {@code :kontingent}. Danach haette der Schalter nur noch
     * einen Aufrufer mit {@code true} gehabt - ein Zweig, der nie eintritt, und eine Bedingung,
     * die beim Lesen nach Absicherung aussieht und nichts prueft. Die Terminauswahl steht
     * deshalb in beiden Anweisungen wortgleich; aendert sie sich, aendert sie sich in beiden.
     */
    private static final String SQL_VERSIONEN_SPERRUNG = """
            UPDATE spieltag.termin t
               SET teilnehmer_version = t.teilnehmer_version + 1,
                   kontingent_version = t.kontingent_version
                       + CASE WHEN (SELECT r.position
                                      FROM (SELECT spieler_id,
                                                   row_number() OVER (ORDER BY gemeldet_am, id)
                                                       AS position
                                              FROM spieltag.teilnahme
                                             WHERE termin_id = t.id
                                               AND zusage) r
                                     WHERE r.spieler_id = :spielerId) <= :maxTeilnehmer
                              THEN 1 ELSE 0 END,
                   version            = t.version + 1
             WHERE t.status = 'GEPLANT'
               AND (t.datum + t.uhrzeit) > :jetzt
               AND EXISTS (SELECT 1
                             FROM spieltag.teilnahme tn
                            WHERE tn.termin_id  = t.id
                              AND tn.spieler_id = :spielerId
                              AND tn.zusage)
            """;

    /** Status, Fixierung und beide Zaehler, nativ gelesen (S5, 2.4 und 6.3). */
    private static final String SQL_ZUSTAND_LESEN = """
            SELECT status, teams_fixiert, teilnehmer_version, kontingent_version
              FROM spieltag.termin
             WHERE id = :terminId
            """;

    /**
     * Die Fixierung bei Terminbeginn (A18, S5 Abschnitt 10.2).
     *
     * <p><b>{@code teilnehmer_version} bleibt unberuehrt</b>, aus demselben Grund wie beim
     * Abschluss: Der Teilnehmerkreis aendert sich nicht. Ein Ausschlag des Zaehlers setzte
     * grundlos Generierungskontingente zurueck.
     *
     * <p><b>{@code version} steigt mit</b> - die Regel gilt fuer jede {@code version}-Spalte,
     * die per SQL geaendert wird. {@code NOT teams_fixiert} sorgt dafuer, dass sie nur beim
     * tatsaechlichen Uebergang steigt und nicht alle fuenf Minuten.
     *
     * <p>Der Zeitpunkt kommt als Parameter aus der {@code Clock}-Bean und nicht aus
     * {@code current_date}/{@code current_time}: Die richten sich nach der Zeitzone der
     * Datenbanksitzung, und die steht im Container auf UTC.
     */
    private static final String SQL_FIXIEREN = """
            UPDATE spieltag.termin
               SET teams_fixiert = true,
                   version       = version + 1
             WHERE status = 'GEPLANT'
               AND NOT teams_fixiert
               AND (datum + uhrzeit) <= :jetzt
            """;

    /**
     * Der automatische Abschluss aus A18, seit dem 18.10.2026 mit zwei Zielen.
     *
     * <p><b>Mindestzahl erreicht: {@code ABGESCHLOSSEN}. Nicht erreicht: {@code ABGESAGT}.</b>
     * Ein Termin, zu dem zu wenige gekommen waeren, hat nicht stattgefunden - ein Abschluss
     * behauptete das Gegenteil und liesse ein Ergebnis zu, fuer das es keine Einteilung gibt
     * (den Generator lehnt {@code ZU_WENIG_TEILNEHMER} ab).
     *
     * <p><b>Eine Anweisung mit {@code CASE}, nicht zwei nacheinander.</b> Mit zwei
     * Anweisungen entschiede die Reihenfolge: Liefe der Abschluss zuerst, fiele jeder Termin
     * hindurch und die Absage fande keinen {@code GEPLANT}-Termin mehr - ohne Fehler, nur mit
     * falschem Status. Die Zusagen werden ausserdem im selben Schnappschuss gezaehlt, der
     * auch den Status setzt. Der Zustand kann sich zwischen Zaehlen und Schreiben nicht
     * mehr aendern: Nach Terminbeginn nimmt der Termin keine Rueckmeldung mehr an (A7).
     *
     * <p><b>Gezaehlt wird {@code tn.zusage}, ohne weiteren Filter</b> - dieselbe Zahl wie
     * {@code zusagen} in der Terminliste ({@link #SQL_RUMPF}), die der Spieler sieht. Eine
     * Absage ({@code zusage = false}) zaehlt nicht, ein Gast schon. {@code :minTeilnehmer}
     * kommt als Parameter aus {@code ConfigService}, wie jeder Wert aus der Konfiguration:
     * Dieses Repository kennt die Konfigurationstabelle nicht.
     *
     * <p><b>{@code RETURNING status} liefert den neuen Wert je Zeile</b> - daraus zaehlt der
     * Aufrufer beide Ziele getrennt, ohne eine zweite Abfrage.
     *
     * <p><b>Nur aus {@code GEPLANT} heraus.</b> Ein abgesagter Termin bleibt abgesagt - er
     * hat nicht stattgefunden, und ein Abschluss behauptete das Gegenteil. Ein bereits
     * abgeschlossener wird nicht erneut angefasst; die Abfrage ist damit wiederholbar, und
     * der Zaehler {@code version} steigt nur beim tatsaechlichen Uebergang.
     *
     * <p><b>{@code teilnehmer_version} bleibt unberuehrt.</b> Der Abschluss aendert den
     * Teilnehmerkreis nicht - er stellt nur fest, dass gespielt wurde. Ein Ausschlag des
     * Zaehlers setzte ab S5 grundlos Generierungskontingente zurueck.
     */
    private static final String SQL_ABSCHLIESSEN = """
            UPDATE spieltag.termin t
               SET status  = CASE
                                 WHEN (SELECT count(*)
                                         FROM spieltag.teilnahme tn
                                        WHERE tn.termin_id = t.id
                                          AND tn.zusage) < :minTeilnehmer
                                 THEN 'ABGESAGT'
                                 ELSE 'ABGESCHLOSSEN'
                             END,
                   version = t.version + 1
             WHERE t.status = 'GEPLANT'
               AND (t.datum + t.uhrzeit) <= :grenze
            RETURNING t.status
            """;

    /**
     * Die Verwendungspruefung vor dem Entfernen (A19).
     *
     * <p><b>Vier Unterabfragen statt eines Joins:</b> {@code EXISTS} bricht beim ersten
     * Treffer ab, und {@code OR} wertet nur so weit aus, bis eine Bedingung wahr ist. Die
     * Reihenfolge ist nach Wahrscheinlichkeit sortiert - eine Teilnahme gibt es weit
     * haeufiger als ein Ergebnis.
     *
     * <p>{@code team_zuteilung} fehlt mit Absicht: Sie haengt ueber {@code generierung_id} an
     * {@code team_generierung} und kann ohne diese nicht existieren.
     */
    private static final String SQL_REFERENZIERT = """
            SELECT EXISTS (SELECT 1 FROM spieltag.teilnahme WHERE termin_id = :terminId)
                OR EXISTS (SELECT 1 FROM spieltag.team_generierung WHERE termin_id = :terminId)
                OR EXISTS (SELECT 1 FROM spieltag.generierung_kontingent WHERE termin_id = :terminId)
                OR EXISTS (SELECT 1 FROM spieltag.ergebnis WHERE termin_id = :terminId)
            """;

    /**
     * Die Zahlen fuer den Protokolleintrag beim Entfernen (A19, Ergaenzung vom 31.10.2026).
     *
     * <p>Ein Aufruf mit drei Skalarunterabfragen statt drei Aufrufen: Die Zeilen sind an
     * dieser Stelle noch nicht geloescht, und ein Entfernen ist kein Massenvorgang.
     * {@code FILTER} zaehlt die Zusagen aus derselben Menge wie die Rueckmeldungen.
     */
    private static final String SQL_VERWENDUNG = """
            SELECT (SELECT count(*) FROM spieltag.teilnahme
                     WHERE termin_id = :terminId)                    AS teilnahmen,
                   (SELECT count(*) FROM spieltag.teilnahme
                     WHERE termin_id = :terminId AND zusage)         AS zusagen,
                   (SELECT count(*) FROM spieltag.team_generierung
                     WHERE termin_id = :terminId)                    AS generierungen
            """;


    /**
     * Status, Zeitpunkt, Ort und Absagevermerk fuer den Hallenmodus (A23, S7 Abschnitt 3.2).
     *
     * <p>Eine eigene Abfrage neben {@link #SQL_ZUSTAND_LESEN}, obwohl beide dieselbe Zeile
     * lesen: Die eine bedient den Generierungslauf und braucht Fixierung und
     * Teilnehmerzaehler, die andere die Absage und braucht den Zeitpunkt fuer Betreff und
     * Frist. Eine gemeinsame Abfrage mit sieben Spalten bediente beide halb.
     */
    private static final String SQL_HALLENZUSTAND = """
            SELECT status, datum, uhrzeit, ort, halle_abgesagt_am
              FROM spieltag.termin
             WHERE id = :terminId
            """;

    /**
     * Der Riegel gegen den Doppelversand (A23, S7 Abschnitt 2.3).
     *
     * <p><b>{@code WHERE halle_abgesagt_am IS NULL} ist die ganze Absicherung.</b> Zwei
     * gleichzeitige Klicks laufen beide hier hinein; die Datenbank laesst genau einen von
     * beiden eine Zeile treffen, der andere bekommt {@code 409 HALLE_BEREITS_ABGESAGT}. Eine
     * vorgelagerte Pruefung im Dienst liesse dazwischen ein Fenster offen, und der
     * Hallenbetreiber bekaeme zwei Mails - genau der Fehler, den dieser Meilenstein am
     * teuersten bezahlt.
     *
     * <p><b>{@code version} steigt mit</b>, wie bei jeder per SQL geaenderten Versionsspalte.
     * Folge: Im selben Vorgang darf keine verwaltete {@code Termin}-Entity geladen sein - der
     * Absagepfad liest deshalb ueber {@link #SQL_HALLENZUSTAND}.
     *
     * <p><b>{@code teilnehmer_version} bleibt unberuehrt</b>: Der Teilnehmerkreis aendert sich
     * nicht.
     */
    private static final String SQL_HALLE_VERMERKEN = """
            UPDATE spieltag.termin
               SET halle_abgesagt_am = :jetzt,
                   version           = version + 1
             WHERE id = :terminId
               AND halle_abgesagt_am IS NULL
            """;

    /**
     * Die mitlaufende Terminabsage der Hallenabsage (A23, S7 Abschnitt 3.1).
     *
     * <p>Dieselbe Wirkung wie {@code TerminService#absagen}, nur ohne Entity: Der Vorgang
     * erhoeht {@code version} bereits nativ, und eine geladene Entity braechte danach einen
     * Sperrkonflikt ohne Verursacher.
     *
     * <p><b>{@code status = 'GEPLANT'} macht die Anweisung zur Abfrage.</b> Der Rueckgabewert
     * sagt, ob <i>dieser</i> Aufruf abgesagt hat - ein Termin, den der Admin vorher ueber
     * {@code /admin/termin/absagen} abgesagt hat, wird nur noch gemeldet und bekommt keinen
     * zweiten Protokolleintrag.
     */
    private static final String SQL_ABSAGEN_WENN_GEPLANT = """
            UPDATE spieltag.termin
               SET status  = 'ABGESAGT',
                   version = version + 1
             WHERE id = :terminId
               AND status = 'GEPLANT'
            """;

    /**
     * Die faelligen Termine des Erinnerungsauftrags (A25b, S8 Abschnitt 8.2).
     *
     * <p><b>{@code (datum + uhrzeit) > :jetzt} ist die Bedingung, die leicht fehlt</b> - und
     * sie faellt erst nach einem Stillstand auf: Ohne sie traefe die Abfrage auch Termine, die
     * bereits begonnen haben. Der A18-Auftrag schliesst diese zwar ab, aber die Reihenfolge
     * zweier Auftraege ist nicht zugesichert.
     *
     * <p>{@code datum + uhrzeit} ergibt in PostgreSQL einen {@code timestamp} ohne Zone und
     * passt damit auf den {@code LocalDateTime}-Parameter. <b>Kein {@code current_timestamp}:</b>
     * Die Zeitzone der Datenbanksitzung ist nicht gesetzt, und die Anwendung rechnet in
     * {@code fubo.zeitzone}.
     *
     * <p>Sortiert nach Beginn: Liegen mehrere Termine im Fenster, gehen die Nachrichten in der
     * Reihenfolge hinaus, in der die Termine anstehen.
     */
    private static final String SQL_PUSH_FAELLIG = """
            SELECT id, datum, uhrzeit, ort
              FROM spieltag.termin
             WHERE status = 'GEPLANT'
               AND push_erinnerung_am IS NULL
               AND (datum + uhrzeit) >  :jetzt
               AND (datum + uhrzeit) <= :grenze
             ORDER BY datum, uhrzeit
            """;

    /**
     * Der Riegel gegen den Doppelversand der Erinnerung (A25b, S8 Abschnitt 8.3).
     *
     * <p>Dasselbe Muster wie {@link #SQL_HALLE_VERMERKEN}: {@code WHERE push_erinnerung_am IS
     * NULL} laesst von zwei gleichzeitigen Laeufen genau einen eine Zeile treffen. Hier gibt es
     * nur einen Lauf - der Auftrag laeuft in einer einzigen Serverinstanz -, aber der Riegel
     * traegt auch den Fall "Neustart mitten im Versand": Der Termin ist dann markiert, und der
     * naechste Lauf ueberspringt ihn.
     *
     * <p><b>{@code version} steigt mit</b>, wie bei jeder per SQL geaenderten Versionsspalte.
     * Folge: Im selben Vorgang darf keine verwaltete {@code Termin}-Entity geladen sein - der
     * Erinnerungsauftrag liest deshalb ueber {@link #SQL_PUSH_FAELLIG}.
     *
     * <p><b>{@code teilnehmer_version} bleibt unberuehrt</b>: Der Teilnehmerkreis aendert sich
     * nicht, und ein Ausschlag des Zaehlers setzte grundlos Generierungskontingente zurueck.
     */
    private static final String SQL_PUSH_VERMERKEN = """
            UPDATE spieltag.termin
               SET push_erinnerung_am = :jetzt,
                   version            = version + 1
             WHERE id = :terminId
               AND push_erinnerung_am IS NULL
            """;

    private final JdbcClient jdbc;

    TerminRepositoryImpl(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TerminEintrag> findeUebersicht(LocalDate ab, Long spielerId, String gastName) {
        return jdbc.sql(SQL_UEBERSICHT)
                .param("ab", ab)
                .param("spielerId", spielerId)
                .param("gastName", gastName)
                .query(TerminRepositoryImpl::alsEintrag)
                .list();
    }

    @Override
    public Optional<TerminEintrag> findeEintrag(Long terminId, Long spielerId, String gastName) {
        return jdbc.sql(SQL_EINZELN)
                .param("terminId", terminId)
                .param("spielerId", spielerId)
                .param("gastName", gastName)
                .query(TerminRepositoryImpl::alsEintrag)
                .optional();
    }

    @Override
    public Optional<Long> einfuegenWennFrei(Long serieId, LocalDate datum, LocalTime uhrzeit, String ort) {
        return jdbc.sql(SQL_EINFUEGEN)
                .param("serieId", serieId)
                .param("datum", datum)
                .param("uhrzeit", uhrzeit)
                .param("ort", ort)
                .query(Long.class)
                .optional();
    }

    @Override
    public int teilnehmerVersionErhoehen(Long terminId) {
        return versionErhoehen(terminId, false);
    }

    @Override
    public int teilnehmerUndKontingentVersionErhoehen(Long terminId) {
        return versionErhoehen(terminId, true);
    }

    @Override
    public int versionenErhoehenFuerSperrung(Long spielerId, LocalDateTime jetzt,
                                             int maxTeilnehmer) {
        return jdbc.sql(SQL_VERSIONEN_SPERRUNG)
                .param("spielerId", spielerId)
                .param("jetzt", jetzt)
                .param("maxTeilnehmer", maxTeilnehmer)
                .update();
    }

    @Override
    public int teilnehmerUndKontingentVersionErhoehenFuerSpieler(Long spielerId,
                                                                 LocalDateTime jetzt) {
        return jdbc.sql(SQL_TEILNEHMER_VERSION_SPIELER)
                .param("spielerId", spielerId)
                .param("jetzt", jetzt)
                .update();
    }

    /** Eine Anweisung fuer beide Varianten - der Unterschied ist ein einziger Wahrheitswert. */
    private int versionErhoehen(Long terminId, boolean kontingent) {
        return jdbc.sql(SQL_TEILNEHMER_VERSION)
                .param("terminId", terminId)
                .param("kontingent", kontingent)
                .update();
    }

    @Override
    public Optional<Terminzustand> zustand(Long terminId) {
        return jdbc.sql(SQL_ZUSTAND_LESEN)
                .param("terminId", terminId)
                .query((rs, zeile) -> new Terminzustand(
                        TerminStatus.valueOf(rs.getString("status")),
                        rs.getBoolean("teams_fixiert"),
                        rs.getInt("teilnehmer_version"),
                        rs.getInt("kontingent_version")))
                .optional();
    }

    @Override
    public int teamsFixieren(LocalDateTime jetzt) {
        return jdbc.sql(SQL_FIXIEREN).param("jetzt", jetzt).update();
    }

    @Override
    public AutomatischerAbschluss abgelaufeneAbschliessen(LocalDateTime grenze, int minTeilnehmer) {
        List<String> neueStatus = jdbc.sql(SQL_ABSCHLIESSEN)
                .param("grenze", grenze)
                .param("minTeilnehmer", minTeilnehmer)
                .query(String.class)
                .list();
        int abgesagt = (int) neueStatus.stream()
                .filter(TerminStatus.ABGESAGT.name()::equals)
                .count();
        return new AutomatischerAbschluss(neueStatus.size() - abgesagt, abgesagt);
    }

    @Override
    public boolean istReferenziert(Long terminId) {
        return Boolean.TRUE.equals(jdbc.sql(SQL_REFERENZIERT)
                .param("terminId", terminId)
                .query(Boolean.class)
                .single());
    }

    @Override
    public Terminverwendung verwendung(Long terminId) {
        return jdbc.sql(SQL_VERWENDUNG)
                .param("terminId", terminId)
                .query((rs, zeile) -> new Terminverwendung(
                        rs.getInt("teilnahmen"),
                        rs.getInt("zusagen"),
                        rs.getInt("generierungen")))
                .single();
    }

    @Override
    public Optional<Hallentermin> hallenzustand(Long terminId) {
        return jdbc.sql(SQL_HALLENZUSTAND)
                .param("terminId", terminId)
                .query((rs, zeile) -> new Hallentermin(
                        TerminStatus.valueOf(rs.getString("status")),
                        rs.getObject("datum", LocalDate.class),
                        rs.getObject("uhrzeit", LocalTime.class),
                        rs.getString("ort"),
                        rs.getObject("halle_abgesagt_am", OffsetDateTime.class)))
                .optional();
    }

    @Override
    public boolean halleAbsageVermerken(Long terminId, OffsetDateTime jetzt) {
        return jdbc.sql(SQL_HALLE_VERMERKEN)
                .param("terminId", terminId)
                .param("jetzt", jetzt)
                .update() == 1;
    }

    @Override
    public boolean absagenWennGeplant(Long terminId) {
        return jdbc.sql(SQL_ABSAGEN_WENN_GEPLANT)
                .param("terminId", terminId)
                .update() == 1;
    }

    @Override
    public List<Erinnerungstermin> faelligeFuerPushErinnerung(LocalDateTime jetzt,
                                                              LocalDateTime grenze) {
        return jdbc.sql(SQL_PUSH_FAELLIG)
                .param("jetzt", jetzt)
                .param("grenze", grenze)
                .query((rs, zeile) -> new Erinnerungstermin(
                        rs.getLong("id"),
                        rs.getObject("datum", LocalDate.class),
                        rs.getObject("uhrzeit", LocalTime.class),
                        rs.getString("ort")))
                .list();
    }

    @Override
    public boolean pushErinnerungVermerken(Long terminId, OffsetDateTime jetzt) {
        return jdbc.sql(SQL_PUSH_VERMERKEN)
                .param("terminId", terminId)
                .param("jetzt", jetzt)
                .update() == 1;
    }

    /**
     * Baut eine Ergebniszeile.
     *
     * <p>{@code getObject(spalte, Typ)} und nicht {@code getLong}/{@code getBoolean}:
     * Die Kurzformen liefern fuer {@code NULL} eine {@code 0} beziehungsweise {@code false}
     * und verlangen ein anschliessendes {@code wasNull()}. Genau die drei Spalten, die hier
     * {@code null} sein duerfen - {@code serie_id}, {@code ort} und
     * {@code eigene_rueckmeldung} -, verloeren dabei ihre Bedeutung: Aus "noch nicht
     * gemeldet" wuerde "abgesagt".
     */
    private static TerminEintrag alsEintrag(ResultSet rs, int zeile) throws SQLException {
        return new TerminEintrag(
                rs.getLong("id"),
                rs.getObject("serie_id", Long.class),
                rs.getObject("datum", LocalDate.class),
                rs.getObject("uhrzeit", LocalTime.class),
                rs.getString("ort"),
                TerminStatus.valueOf(rs.getString("status")),
                rs.getInt("teilnehmer_version"),
                rs.getLong("version"),
                rs.getInt("zusagen"),
                rs.getInt("absagen"),
                rs.getObject("eigene_rueckmeldung", Boolean.class),
                rs.getObject("halle_abgesagt_am", OffsetDateTime.class));
    }
}
