package de.fubo.appserver.repository.spieltag;

import de.fubo.appserver.domain.spieltag.AutomatischerAbschluss;
import de.fubo.appserver.domain.spieltag.Erinnerungstermin;
import de.fubo.appserver.domain.spieltag.Hallentermin;
import de.fubo.appserver.domain.spieltag.TerminEintrag;
import de.fubo.appserver.domain.spieltag.Terminverwendung;
import de.fubo.appserver.domain.spieltag.Terminzustand;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Handgeschriebener Teil des {@link TerminRepository} (S4, Abschnitte 2 bis 4).
 *
 * <p>Die beiden Leseabfragen verbinden {@code spieltag.termin} mit einer Aggregation ueber
 * {@code spieltag.teilnahme}. Ueber abgeleitete Methodennamen laesst sich das nicht
 * ausdruecken, und eine JPQL-Fassung braeuchte eine Assoziation zwischen den Entities - die
 * es hier bewusst nicht gibt.
 *
 * <p>Das Einfuegen laeuft ebenfalls hier, weil es eine {@code ON CONFLICT}-Klausel braucht:
 * Sie entscheidet den Wettlauf um einen Zeitpunkt in einer einzigen Anweisung, waehrend
 * "erst pruefen, dann schreiben" ein Fenster dazwischen liesse.
 */
public interface TerminRepositoryCustom {

    /**
     * Liefert die Termine ab einem Stichtag samt Zusagenzahl und eigener Rueckmeldung;
     * ohne Stichtag alle Termine, beginnend beim aeltesten.
     *
     * <p>Sortiert nach Datum und Uhrzeit - das ist zugleich die Reihenfolge, in der das
     * Dashboard sie anzeigt (A9).
     *
     * @param ab        Stichtag einschliesslich oder {@code null} fuer "keine Untergrenze"
     * @param spielerId Profil-Id des Aufrufers oder {@code null} bei einer Gastsitzung
     * @param gastName  Gastname des Aufrufers oder {@code null} bei einer Spielersitzung
     * @return Termine ab dem Stichtag beziehungsweise alle Termine; leere Liste, wenn keiner
     *         passt
     */
    List<TerminEintrag> findeUebersicht(LocalDate ab, Long spielerId, String gastName);

    /**
     * Liefert einen einzelnen Termin in derselben Form wie die Uebersicht.
     *
     * @param terminId  gesuchter Termin
     * @param spielerId Profil-Id des Aufrufers oder {@code null} bei einer Gastsitzung
     * @param gastName  Gastname des Aufrufers oder {@code null} bei einer Spielersitzung
     * @return der Termin oder {@link Optional#empty()}, wenn es ihn nicht gibt
     */
    Optional<TerminEintrag> findeEintrag(Long terminId, Long spielerId, String gastName);

    /**
     * Legt einen Termin an, sofern der Zeitpunkt noch frei ist.
     *
     * <p><b>Eine Anweisung statt zweier.</b> Die Anleitung schlaegt vor, vorher zu pruefen
     * und den Constraint zusaetzlich zu behalten; das erreicht dasselbe Ziel - eine
     * verstaendliche Meldung statt eines {@code 500} -, laesst zwischen Pruefung und
     * Einfuegen aber ein Fenster offen, in dem eine zweite Anfrage denselben Zeitpunkt
     * belegt. Dann braeche der {@code INSERT} doch am Constraint, und der Aufrufer bekaeme
     * genau den {@code 500}, den die Pruefung verhindern sollte.
     * {@code ON CONFLICT ... DO NOTHING} schliesst das Fenster: Es gibt keinen zweiten
     * Zeitpunkt, an dem sich der Bestand aendern koennte.
     *
     * <p>Fuer die Serie ist derselbe Rueckgabewert die Antwort auf Weggabelung A: Ein leeres
     * {@link Optional} heisst "uebersprungen" und nicht "gescheitert".
     *
     * @param serieId Serie oder {@code null} fuer einen Einzeltermin
     * @param datum   Datum in Ortszeit
     * @param uhrzeit Uhrzeit in Ortszeit
     * @param ort     Spielort oder {@code null}
     * @return Id des angelegten Termins oder {@link Optional#empty()}, wenn der Zeitpunkt
     *         bereits belegt war
     */
    Optional<Long> einfuegenWennFrei(Long serieId, LocalDate datum, LocalTime uhrzeit, String ort);

    /**
     * Erhoeht {@code teilnehmer_version} eines Termins um eins - <b>und nur sie</b> (A15).
     *
     * <p>Der Zaehler steigt bei <b>jeder</b> Teilnehmeraenderung und bestimmt das
     * Veraltet-Kennzeichen einer Teameinteilung. <b>Das Kontingent oeffnet er nicht</b>
     * (Ergaenzung vom 22.10.2026): Dafuer ist {@code kontingent_version} zustaendig, und der
     * Aufrufer waehlt bewusst zwischen dieser Methode und
     * {@link #teilnehmerUndKontingentVersionErhoehen}. Gedacht fuer alles, was die
     * <i>Besetzung</i> nicht aendert: die wiederholte Rueckmeldung und die Absage einer
     * wartenden Zusage (Regel vom 28.11.2026).
     *
     * @param terminId betroffener Termin
     * @return Anzahl geaenderter Zeilen; {@code 0}, wenn es die Id nicht gibt
     */
    int teilnehmerVersionErhoehen(Long terminId);

    /**
     * Erhoeht {@code teilnehmer_version} <b>und</b> {@code kontingent_version} eines Termins
     * um eins (A15, Ergaenzung vom 22.10.2026).
     *
     * <p>Fuer jede Aenderung, die die Besetzung oder ihre Staerke aendert und deshalb eine
     * weitere Einteilung rechtfertigt: eine neue Zusage, die Aenderung einer Gast-Stufe und,
     * seit dem 28.11.2026, die Absage einer Zusage aus der Besetzung.
     *
     * @param terminId betroffener Termin
     * @return Anzahl geaenderter Zeilen; {@code 0}, wenn es die Id nicht gibt
     */
    int teilnehmerUndKontingentVersionErhoehen(Long terminId);

    /**
     * Erhoeht die Zaehler aller <b>kuenftigen</b> Termine, an denen ein Spieler zugesagt hat,
     * bevor seine Zusagen beim Sperren zurueckgenommen werden (A15, Nachtrag aus S4; Regel vom
     * 28.11.2026).
     *
     * <p>Das Sperren verhaelt sich wie eine Absage an jedem dieser Termine. Deshalb gilt die
     * Absage-Regel <b>je Termin</b>: {@code teilnehmer_version} steigt ueberall,
     * {@code kontingent_version} nur dort, wo das Profil <b>in der Besetzung</b> stand (Position
     * bis {@code maxTeilnehmer}); wo es wartete, bleibt das Kontingent, wie es ist. Fuer eine
     * Skillaenderung gilt {@link #teilnehmerUndKontingentVersionErhoehenFuerSpieler}.
     *
     * <p><b>Der Name sagt "Versionen" und nicht "Teilnehmer-Version"</b> (bis zum 28.11.2026
     * {@code teilnehmerVersionErhoehenFuerSpieler}): Die Methoden tragen den Unterschied im
     * Namen, und welcher Zaehler hier steigt, entscheidet erst die Position je Termin.
     *
     * <p><b>Vor dem Zuruecknehmen aufrufen.</b> Danach steht die Zusage auf {@code false}; die
     * Suche fand keinen Termin mehr, und die Position liesse sich nicht mehr bestimmen.
     *
     * <p><b>Nur kuenftige Termine.</b> Ein gespieltes Training bleibt unberuehrt.
     *
     * @param spielerId     Profil, dessen Zusagen zurueckgenommen werden
     * @param jetzt         Vergleichszeitpunkt aus der {@code Clock}-Bean
     * @param maxTeilnehmer Grenze der Besetzung aus {@code ConfigService}, frisch gelesen
     * @return Anzahl betroffener Termine
     */
    int versionenErhoehenFuerSperrung(Long spielerId, LocalDateTime jetzt, int maxTeilnehmer);

    /**
     * Erhoeht {@code teilnehmer_version} <b>und</b> {@code kontingent_version} aller
     * <b>kuenftigen</b> Termine, an denen ein Spieler zugesagt hat (A15, Nachtrag aus S3,
     * Abschnitt 3.5; Ergaenzung vom 22.10.2026).
     *
     * <p>Eine Skillaenderung ist eine Teilnehmeraenderung: Sie aendert nicht, <i>wer</i>
     * mitspielt, wohl aber die Grundlage jeder Teameinteilung - dieselben Namen ergeben eine
     * andere Aufteilung. Deshalb darf danach auch wieder generiert werden. <b>Betroffen sind
     * nur Termine mit Zusage des Spielers</b>: Wer abgesagt hat, steht in keiner Einteilung.
     *
     * <p><b>Nur kuenftige Termine.</b> Eine Skillaenderung macht die Einteilung eines
     * vergangenen Spiels nicht ungueltig - es ist gespielt worden.
     *
     * @param spielerId Profil, dessen Skillwerte sich geaendert haben
     * @param jetzt     Vergleichszeitpunkt aus der {@code Clock}-Bean
     * @return Anzahl betroffener Termine
     */
    int teilnehmerUndKontingentVersionErhoehenFuerSpieler(Long spielerId, LocalDateTime jetzt);

    /**
     * Liest Status, Fixierung und Teilnehmerzaehler eines Termins (S5 Abschnitte 2.4, 6.3, 7.1).
     *
     * <p><b>Nativ und nicht ueber die Entity.</b> Der Generierungslauf merkt sich die Version
     * zu Beginn und prueft sie am Ende gegen; eine zwischenzeitlich geladene {@code Termin}-
     * Entity lieferte den Stand aus dem Persistence-Context und damit genau den Wert, gegen
     * den geprueft werden soll. Unter {@code READ COMMITTED} sieht diese Abfrage dagegen, was
     * eine andere Transaktion inzwischen bestaetigt hat - und das ist der ganze Zweck.
     * Dieselbe Ueberlegung wie beim Rueckmeldepfad aus S4.
     *
     * @param terminId betroffener Termin
     * @return der Zustand oder {@link Optional#empty()}, wenn es die Id nicht gibt
     */
    Optional<Terminzustand> zustand(Long terminId);

    /**
     * Setzt {@code teams_fixiert} bei allen geplanten Terminen, deren Beginn erreicht ist
     * (A18, S5 Abschnitt 10.2).
     *
     * <p><b>Aufraeumung, kein Torwaechter.</b> Der Auftrag laeuft alle fuenf Minuten, die
     * Fixierung greift also bis zu fuenf Minuten nach Anpfiff - hinnehmbar, weil keine
     * fachliche Regel an ihrer Puenktlichkeit haengt: Ob noch gemeldet werden darf, entscheidet
     * nach A7 die Uhrzeit und nicht dieses Flag.
     *
     * <p>{@code NOT teams_fixiert} macht die Anweisung wiederholbar - ohne die Bedingung
     * stiege {@code version} bei jedem Lauf, und jeder offene Bearbeitungsdialog liefe in
     * {@code 409 DATEN_VERALTET}.
     *
     * @param jetzt Vergleichszeitpunkt aus der {@code Clock}-Bean
     * @return Anzahl fixierter Termine
     */
    int teamsFixieren(LocalDateTime jetzt);

    /**
     * Beendet alle geplanten Termine, deren Beginn lange genug zurueckliegt (A18, Ergaenzung
     * vom 30.08.2026; erweitert am 18.10.2026).
     *
     * <p><b>Zwei moegliche Ziele in einer Anweisung:</b> Haben mindestens {@code minTeilnehmer}
     * Teilnehmer zugesagt, wird der Termin {@code ABGESCHLOSSEN}; sonst {@code ABGESAGT}, weil
     * er mangels Teilnehmern nicht stattgefunden hat. Gezaehlt werden Zusagen, nicht
     * Rueckmeldungen - eine Absage zaehlt nicht mit.
     *
     * @param grenze        spaetester Beginn, der noch beendet wird - also
     *                      "jetzt minus 30 Minuten"
     * @param minTeilnehmer Mindestzahl aus {@code configs.app_config.min_teilnehmer}
     * @return Anzahl der Termine je Ziel; beide Zahlen {@code 0}, wenn nichts faellig war
     */
    AutomatischerAbschluss abgelaufeneAbschliessen(LocalDateTime grenze, int minTeilnehmer);

    /**
     * Meldet, ob fachliche Daten auf den Termin verweisen (A19).
     *
     * <p>Geprueft werden {@code teilnahme}, {@code team_generierung},
     * {@code generierung_kontingent} und {@code ergebnis}. {@code team_zuteilung} haengt an
     * der Generierung und ist damit mitgeprueft.
     *
     * @param terminId zu pruefender Termin
     * @return {@code true}, wenn mindestens ein Datensatz auf ihn zeigt
     */
    boolean istReferenziert(Long terminId);

    /**
     * Zaehlt, was beim Entfernen mit dem Termin verschwindet (A19, Ergaenzung vom 31.10.2026).
     *
     * <p>Gebraucht wird die Zahl nur fuer den Protokolleintrag: Ein abgesagter Termin darf
     * auch mit Rueckmeldungen und Generierungslaeufen entfernt werden, und danach gibt es
     * von ihnen keine Zeile mehr. Es werden bewusst nur Zahlen gelesen, keine Namen - das
     * Protokoll ist flach und soll keine Personendaten ansammeln.
     *
     * @param terminId betroffener Termin
     * @return Zahl der Rueckmeldungen, der Zusagen und der Generierungslaeufe; jeweils
     *         {@code 0}, wenn nichts vorliegt
     */
    Terminverwendung verwendung(Long terminId);

    /**
     * Liest Status, Zeitpunkt, Ort und einen vorhandenen Absagevermerk (A23, S7 Abschnitt 3.2).
     *
     * <p><b>Nativ und nicht ueber die Entity</b>, aus demselben Grund wie {@link #zustand}: Der
     * Absagepfad erhoeht {@code version} per SQL, und eine im selben Vorgang geladene
     * {@code Termin}-Entity liefe danach in einen Sperrkonflikt, den niemand verursacht hat.
     *
     * @param terminId betroffener Termin
     * @return der Zustand oder {@link Optional#empty()}, wenn es die Id nicht gibt
     */
    Optional<Hallentermin> hallenzustand(Long terminId);

    /**
     * Vermerkt den Absageversand - <b>und entscheidet damit ueber den Doppelversand</b>
     * (A23, S7 Abschnitt 2.3).
     *
     * <p>Die Bedingung {@code halle_abgesagt_am IS NULL} macht aus zwei gleichzeitigen Klicks
     * einen Gewinner: Eine betroffene Zeile heisst "wir sind die Ersten", null heisst "jemand war
     * schneller". <b>"Erst lesen, dann schreiben, dann versenden" liesse ein Fenster offen</b>, in
     * dem beide durchkommen - und der Hallenbetreiber bekaeme zwei Mails, der teuerste Fehler
     * dieses Meilensteins.
     *
     * <p><b>Der Aufruf steht vor dem Versand</b>, beides in einer Transaktion. Scheitert der
     * Versand, rollt der Vermerk mit zurueck; der umgekehrte Weg haette dieselbe Luecke und
     * zusaetzlich keine Sperre gegen den Doppelklick.
     *
     * <p>{@code version} steigt mit - die Regel fuer jede per SQL geaenderte Versionsspalte.
     *
     * @param terminId betroffener Termin
     * @param jetzt    Zeitpunkt aus der {@code Clock}-Bean, nicht aus {@code now()}: Er wird im
     *                 selben Vorgang mit {@code datum + uhrzeit} verglichen, und zwei Uhren fuer
     *                 denselben Sachverhalt waeren eine Fehlerquelle
     * @return {@code true}, wenn der Vermerk gesetzt wurde; {@code false}, wenn bereits einer stand
     */
    boolean halleAbsageVermerken(Long terminId, OffsetDateTime jetzt);

    /**
     * Setzt einen <b>geplanten</b> Termin auf {@code ABGESAGT} (A23, S7 Abschnitt 3.1).
     *
     * <p>Gebraucht von der Hallenabsage, die den Termin mitabsagt (Entscheidung des
     * Haupt-Entwicklers vom 13.09.2026): Die Nachricht behauptet, der Termin finde nicht statt -
     * ginge sie fuer einen geplanten Termin hinaus, waere die Halle storniert, waehrend alle
     * Beteiligten weiter eine Zusage sehen.
     *
     * <p><b>Nativ und bedingt statt ueber {@code TerminService#absagen}</b>, obwohl es dieselbe
     * Wirkung hat: Jener Weg laedt die Entity, und die darf in diesem Vorgang nicht geladen sein.
     * Die Bedingung {@code status = 'GEPLANT'} macht den Aufruf zugleich zur Abfrage - der
     * Rueckgabewert sagt, ob dieser Aufruf den Termin abgesagt hat, und nur dann entsteht ein
     * Protokolleintrag {@code TERMIN_ABGESAGT}.
     *
     * <p><b>{@code teilnehmer_version} bleibt unberuehrt.</b> Der Teilnehmerkreis aendert sich
     * nicht; ein Ausschlag des Zaehlers setzte grundlos Generierungskontingente zurueck.
     *
     * @param terminId betroffener Termin
     * @return {@code true}, wenn der Termin durch diesen Aufruf abgesagt wurde
     */
    boolean absagenWennGeplant(Long terminId);

    /**
     * Liefert die Termine, deren Erinnerung an offene Rueckmeldungen faellig ist (A25b,
     * Anlass 1; S8 Abschnitt 8.2).
     *
     * <p><b>Das Zeitfenster ist beidseitig begrenzt</b>, und die untere Grenze ist nicht
     * optional: Nach einem laengeren Stillstand traefe eine einseitige Bedingung auch Termine,
     * die bereits begonnen haben. Der A18-Auftrag schliesst sie zwar innerhalb von 30 bis 35
     * Minuten ab, aber die Reihenfolge zweier Auftraege ist nicht zugesichert - und <b>eine
     * Erinnerung an ein laufendes Spiel ist schlechter als keine</b>.
     *
     * <p><b>Beide Zeitpunkte kommen als Parameter</b> und nie aus {@code current_timestamp}:
     * {@code termin.datum} und {@code .uhrzeit} sind {@code DATE} und {@code TIME} <b>ohne</b>
     * Zone, also Ortszeit. Ein Container auf UTC verschoebe die Erinnerung um ein bis zwei
     * Stunden, und der Fehler betraefe nur einen schmalen Zeitstreifen am Tag - er fiele weder
     * im Test noch im Betrieb verlaesslich auf. Dieselbe Falle, die S7 an der
     * 48-Stunden-Frist schon einmal umschifft hat.
     *
     * <p>{@code push_erinnerung_am IS NULL} schliesst aus, was schon erinnert wurde - der
     * Einmalversand haengt daran.
     *
     * @param jetzt  Zeitpunkt aus der {@code Clock}-Bean; Termine davor fallen heraus
     * @param grenze {@code jetzt} plus konfigurierter Vorlauf; Termine danach sind noch nicht
     *               faellig
     * @return faellige Termine, nach Beginn sortiert; leere Liste, wenn keiner passt - der
     *         Normalfall
     */
    List<Erinnerungstermin> faelligeFuerPushErinnerung(LocalDateTime jetzt, LocalDateTime grenze);

    /**
     * Vermerkt den Versand der Erinnerung - <b>und entscheidet damit ueber den
     * Doppelversand</b> (A25b; S8 Abschnitt 8.3).
     *
     * <p>Dasselbe Muster und dieselbe Begruendung wie {@link #halleAbsageVermerken}: Die
     * Bedingung {@code push_erinnerung_am IS NULL} laesst genau einen Lauf durch, eine
     * betroffene Zeile heisst "wir sind die Ersten".
     *
     * <p><b>Der Aufruf steht vor dem Versand</b>, und die Reihenfolge ist bewusst gewaehlt: Ein
     * Absturz mitten im Versand kostet einzelne Nachrichten - markierte man erst danach,
     * bekaemen nach einem Neustart <b>alle</b> Empfaenger die Nachricht ein zweites Mal.
     *
     * <p>{@code version} steigt mit; im selben Vorgang darf deshalb keine {@code Termin}-Entity
     * geladen sein. <b>{@code teilnehmer_version} bleibt unberuehrt</b> - der Teilnehmerkreis
     * aendert sich nicht.
     *
     * @param terminId betroffener Termin
     * @param jetzt    Zeitpunkt aus der {@code Clock}-Bean
     * @return {@code true}, wenn der Vermerk gesetzt wurde; {@code false}, wenn bereits einer
     *         stand
     */
    boolean pushErinnerungVermerken(Long terminId, OffsetDateTime jetzt);
}
