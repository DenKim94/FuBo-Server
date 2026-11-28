package de.fubo.appserver.common.error;

import org.springframework.http.HttpStatus;

public enum Fehlercode {
    PIN_FALSCH(HttpStatus.UNAUTHORIZED, "Die PIN ist nicht korrekt."),
    PIN_GESPERRT(HttpStatus.TOO_MANY_REQUESTS, "Zu viele Fehlversuche. Bitte später erneut versuchen."),
    /**
     * Die Adminanmeldung wurde abgelehnt.
     *
     * <p><b>Der Code deckt zwei Endpunkte mit unterschiedlichem Anzeigetext ab.</b> Bei
     * {@code /admin/passwort/aendern} ist nur das alte Passwort im Spiel, dort gilt die
     * Standardmeldung. Bei {@code /auth/admin/anmelden} gehoert seit dem 29.08.2026 auch der
     * Anmeldename dazu; der Controller setzt deshalb eine eigene Meldung, die beide Angaben
     * nennt. Der Code bleibt derselbe - er soll nicht verraten, welche der beiden Angaben
     * nicht stimmte, sonst waere der Anmeldename ueber die Fehlermeldung erratbar.
     */
    ADMIN_PASSWORT_FALSCH(HttpStatus.UNAUTHORIZED, "Das Admin-Passwort ist nicht korrekt."),

    /**
     * Die eingegebene Bestaetigungs-PIN stimmt nicht (S2b). Der Versuch ist verbraucht;
     * nach der letzten Wiederholung antwortet der Endpunkt mit {@link #RESET_UNGUELTIG}.
     */
    RESET_PIN_FALSCH(HttpStatus.UNAUTHORIZED, "Die Bestätigungs-PIN ist nicht korrekt."),

    /**
     * Es gibt keinen brauchbaren Reset-Vorgang: nie angefordert, abgelaufen, bereits
     * verbraucht oder die Versuche sind erschoepft.
     *
     * <p><b>Warum {@code 409} und nicht {@code 401}:</b> Fuer das Frontend ist das der
     * Unterschied zwischen "nochmal versuchen" und "neu anfordern". Beides mit {@code 401}
     * zu beantworten zwaenge es zum Raten oder zum Auswerten des Meldungstexts - und der
     * ist Anzeigetext.
     *
     * <p>Die vier Faelle werden bewusst nicht unterschieden: Fuer den Aufrufer ist die
     * Folge dieselbe, und eine feinere Auskunft verriete den Zustand des Vorgangs.
     */
    RESET_UNGUELTIG(HttpStatus.CONFLICT,
            "Es liegt kein gültiger Vorgang zum Zurücksetzen vor. Bitte neu anfordern."),

    /**
     * Zu viele Reset-Anforderungen von derselben Adresse (S2b).
     *
     * <p>Ein eigener Code neben {@link #PIN_GESPERRT}, weil dahinter ein anderer Mechanismus
     * steht: Der Brute-Force-Zaehler zaehlt <i>Fehlversuche</i>, hier wird eine
     * <i>erfolgreiche</i> Handlung begrenzt.
     */
    RESET_GEDROSSELT(HttpStatus.TOO_MANY_REQUESTS,
            "Zu viele Anforderungen. Bitte später erneut versuchen."),

    /**
     * Die eingegebene Bestaetigungs-PIN zur Aenderung des Admin-Anmeldenamens stimmt nicht
     * (Ergaenzung vom 04.10.2026). Der Versuch ist verbraucht; nach der letzten Wiederholung
     * antwortet der Endpunkt mit {@link #NAME_AENDERUNG_UNGUELTIG}.
     *
     * <p><b>Ein eigener Code neben {@link #RESET_PIN_FALSCH}</b>, obwohl die PIN dieselbe Form hat:
     * Beide Vorgaenge koennen gleichzeitig offen sein, und der Client muss wissen, welches
     * Formular betroffen ist.
     *
     * <p><b>{@code 401} mitten in einer gueltigen Sitzung</b> - dasselbe Muster wie
     * {@link #ADMIN_PASSWORT_FALSCH} beim Passwortwechsel. Der Client verzweigt ueber den Code;
     * nur {@link #SESSION_UNGUELTIG} beendet die Sitzung.
     */
    NAME_PIN_FALSCH(HttpStatus.UNAUTHORIZED, "Die Bestätigungs-PIN ist nicht korrekt."),

    /**
     * Es gibt keine brauchbare Anforderung zur Namensaenderung: nie angefordert, abgelaufen,
     * bereits eingeloest, durch eine neuere entwertet oder die Versuche sind erschoepft
     * (Ergaenzung vom 04.10.2026). Die Faelle werden aus demselben Grund nicht unterschieden wie
     * bei {@link #RESET_UNGUELTIG}: Die Folge ist dieselbe - neu anfordern.
     */
    NAME_AENDERUNG_UNGUELTIG(HttpStatus.CONFLICT,
            "Es liegt keine gültige Anforderung zur Namensänderung vor. Bitte neu anfordern."),

    /**
     * Zu viele Anforderungen zur Namensaenderung von derselben Adresse (Ergaenzung vom
     * 04.10.2026). Ein eigener Code neben {@link #RESET_GEDROSSELT}, weil ein eigener Zaehler
     * dahintersteht - wer den einen ausschoepft, behaelt den anderen.
     */
    NAME_AENDERUNG_GEDROSSELT(HttpStatus.TOO_MANY_REQUESTS,
            "Zu viele Anforderungen. Bitte später erneut versuchen."),

    /**
     * Der Versand der Bestaetigungs-PIN ist fehlgeschlagen (S2b).
     *
     * <p>{@code 503} und nicht {@code 500}: Die Anwendung ist in Ordnung, ein nachgelagerter
     * Dienst ist es nicht - der Aufruf laesst sich unveraendert wiederholen. Es bleibt kein
     * Vorgang zurueck; der Versand laeuft innerhalb der Transaktion und rollt mit ihr zurueck.
     */
    VERSAND_FEHLGESCHLAGEN(HttpStatus.SERVICE_UNAVAILABLE,
            "Die Nachricht konnte nicht versendet werden. Bitte später erneut versuchen."),

    SESSION_UNGUELTIG(HttpStatus.UNAUTHORIZED, "Die Sitzung ist abgelaufen."),
    KEINE_BERECHTIGUNG(HttpStatus.FORBIDDEN, "Für diese Aktion fehlt die Berechtigung."),
    NAME_BELEGT(HttpStatus.CONFLICT, "Dieser Name ist bereits angemeldet."),

    /**
     * Das Adminprofil laesst sich weder entfernen noch sperren (S2b, Abschnitt 8).
     *
     * <p>{@code admin_konto.spieler_id} verweist darauf, und ohne Adminprofil kaeme niemand
     * mehr in den Adminbereich - der Admin wuerde sich mit einem einzigen Aufruf selbst
     * aussperren.
     */
    PROFIL_GESCHUETZT(HttpStatus.CONFLICT,
            "Das Adminprofil ist geschützt und kann weder entfernt noch gesperrt werden."),

    /**
     * Das Profil ist noch in fachlichen Daten in Gebrauch und kann deshalb nicht geloescht
     * werden (S2b, Abschnitt 8).
     *
     * <p>Teilnahmen, Terminserien, Generierungslaeufe, Ergebnisse und Audit-Eintraege
     * verweisen ohne {@code ON DELETE} auf {@code profil.spieler}. Ein Loeschen vernichtete
     * Belege, auf die sich andere Datensaetze berufen; {@code blockieren} ist dann der
     * richtige Weg.
     */
    PROFIL_IN_VERWENDUNG(HttpStatus.CONFLICT,
            "Das Profil wird bereits verwendet und kann nicht entfernt werden. Es lässt sich stattdessen blockieren."),
    KEIN_GAST_SLOT_FREI(HttpStatus.CONFLICT, "Es sind bereits alle Gastplätze belegt."),

    /**
     * Der Datensatz wurde zwischenzeitlich von jemand anderem geaendert (S3, Abschnitt 5.2).
     *
     * <p><b>{@code 409} und nicht {@code 412}:</b> {@code 412 Precondition Failed} gehoert nach
     * RFC 9110 zu den bedingten Anfragen mit {@code If-Match} und einem ETag. Hier steht die
     * Version im Koerper, nicht in einem Header - ein {@code 412} behauptete eine Semantik, die
     * der Endpunkt nicht umsetzt.
     *
     * <p><b>Bewusst allgemein benannt</b> und nicht {@code KONFIG_VERALTET}: Termine (S4) und
     * Ergebnisse (S6) tragen dieselbe {@code version}-Spalte und werden ihn wiederverwenden.
     */
    DATEN_VERALTET(HttpStatus.CONFLICT,
            "Die Daten wurden zwischenzeitlich geändert. Bitte neu laden und erneut speichern."),
    /**
     * Zu diesem Zeitpunkt gibt es bereits einen Termin (S4, Abschnitt 3.3).
     *
     * <p><b>Die Bedingung ist global.</b> {@code uq_termin_zeit UNIQUE (datum, uhrzeit)}
     * laesst je Zeitpunkt genau einen Termin zu - auch an verschiedenen Orten. Der
     * bestehende Termin ist deshalb nicht unbedingt der, den der Admin gerade im Blick hat.
     *
     * <p>Ohne eigene Behandlung braechte der Constraint eine
     * {@code DataIntegrityViolationException} und daraus einen {@code 500}. Der Code steht
     * fuer den gleichen Fall an zwei Stellen: beim Anlegen entscheidet ihn die
     * {@code ON CONFLICT}-Klausel, beim Aendern eine vorgelagerte Abfrage - ein
     * {@code UPDATE} kennt kein {@code ON CONFLICT}.
     */
    TERMIN_BELEGT(HttpStatus.CONFLICT,
            "Zu diesem Zeitpunkt existiert bereits ein Termin."),

    /**
     * Der Termin laesst sich nicht entfernen, weil fachliche Daten auf ihn verweisen
     * (A19, S4 Paket 3).
     *
     * <p>Geprueft werden Teilnahmen, Generierungslaeufe, Kontingente und Ergebnisse. Alle
     * vier haengen mit {@code ON DELETE CASCADE} am Termin - ein {@code DELETE} raeumte sie
     * lautlos mit ab, und die Rueckmeldungen sind der einzige Beleg dafuer, wer zugesagt
     * hatte. Dasselbe Muster wie bei {@link #PROFIL_IN_VERWENDUNG}: Wo geloescht nicht mehr
     * geht, ist Absagen der richtige Weg.
     *
     * <p><b>Nie bei einem abgesagten Termin</b> (Ergaenzung vom 31.10.2026): Er laesst sich
     * auch mit Rueckmeldungen, Generierungslaeufen und Kontingenten entfernen. Der Code
     * betrifft nur {@code GEPLANT} und {@code ABGESCHLOSSEN}.
     */
    TERMIN_IN_VERWENDUNG(HttpStatus.CONFLICT,
            "Für diesen Termin liegen bereits Rückmeldungen oder Ergebnisse vor. "
                    + "Er lässt sich stattdessen absagen."),

    /**
     * Der Termin ist nicht mehr offen (S4, Abschnitte 3.4 und 5.2).
     *
     * <p><b>Bewusst allgemein benannt und allgemein formuliert.</b> Der Code deckt jeden
     * Fall ab, in dem ein Termin keine Aenderung mehr annimmt: Er ist abgesagt, er ist
     * abgeschlossen, oder - ab S4-Paket 5 - sein Beginn liegt zurueck. Fuer den Aufrufer ist
     * die Wirkung dieselbe, und der Status steht ohnehin in der Terminliste. Dieselbe
     * Ueberlegung wie bei {@link #RESET_UNGUELTIG}, das vier Faelle buendelt.
     *
     * <p>Wo eine genauere Meldung hilft, setzt der Aufrufer sie ueber den zweiten
     * Konstruktor von {@code FachlicherFehler} - so wie {@link #ADMIN_PASSWORT_FALSCH} an
     * zwei Endpunkten mit unterschiedlichem Anzeigetext auftritt. Der Code bleibt derselbe;
     * {@code detail} ist Anzeigetext und darf sich ohne Vertragsaenderung aendern.
     */
    TERMIN_GESCHLOSSEN(HttpStatus.CONFLICT,
            "Dieser Termin ist nicht mehr offen."),

    /**
     * Es haben zu wenige Teilnehmer zugesagt, als dass sich zwei Teams bilden liessen
     * (A10, S5 Abschnitte 2.4 und 2.5).
     *
     * <p>Massgeblich ist {@code configs.app_config.min_teilnehmer}. <b>{@code detail} nennt
     * Ist und Soll</b> - "zu wenige" ohne Zahlen zwingt den Nutzer, die Teilnehmerliste zu
     * zaehlen und die Konfiguration nachzuschlagen.
     *
     * <p>{@code 409} und nicht {@code 400}: Die Anfrage ist in Ordnung, der Zustand ist es
     * nicht - und er aendert sich, sobald jemand zusagt. Dieselbe Ueberlegung wie bei
     * {@link #TERMIN_GESCHLOSSEN}.
     */
    ZU_WENIG_TEILNEHMER(HttpStatus.CONFLICT,
            "Es haben zu wenige Teilnehmer zugesagt."),

    /**
     * Im manuellen Lauf des Admins wurden mehr Teilnehmer benannt, als
     * {@code configs.app_config.max_teilnehmer} zulaesst (A24, S5 Abschnitt 2.5).
     *
     * <p><b>Es gibt keine Entsprechung am Termin</b>, und das ist der ganze Punkt: Dort
     * ergibt sich die Menge, alles jenseits der Grenze wartet. Im manuellen Lauf hat der
     * Admin jeden Einzelnen benannt; wer eine genannte Id kommentarlos herausnimmt, liefert
     * Teams, die niemand angefordert hat - und es faellt erst auf, wenn jemand vor Ort ohne
     * Team dasteht. <b>Die Grenze begrenzt hier, sie schneidet nicht ab.</b>
     */
    ZU_VIELE_TEILNEHMER(HttpStatus.CONFLICT,
            "Es wurden mehr Teilnehmer ausgewählt, als zugelassen sind."),

    /**
     * Mindestens einem eingeteilten Spieler fehlt der Wert zu einer aktiven Skillkategorie
     * (A12, S5 Abschnitt 2.3).
     *
     * <p><b>Nicht stillschweigend auffuellen.</b> Ein ergaenztes "mittleres" Ergebnis saehe
     * in der Einteilung aus wie ein gepflegter Wert: Der Fehler bliebe unsichtbar, die Teams
     * waeren falsch ausbalanciert, und niemand koennte nachsehen, warum. <b>{@code detail}
     * nennt die betroffenen Namen</b>, sonst muesste der Admin alle Profile durchsehen.
     *
     * <p>Gemeint sind Altbestaende: Seit dem 30.08.2026 verlangt {@code /admin/user/anlegen}
     * vollstaendige Skillwerte, eine neue Luecke kann also nicht mehr entstehen. Beim Gast
     * ist es anders - dort <i>ist</i> die Stufe optional (A17), und die fehlende Stufe
     * ersetzt {@code MITTEL} aus {@code profil.gast_vorlage}.
     */
    SKILLWERTE_UNVOLLSTAENDIG(HttpStatus.CONFLICT,
            "Für mindestens einen Teilnehmer fehlen Skillwerte."),

    /**
     * Das Generierungskontingent dieses Nutzers ist fuer den aktuellen Teilnehmerstand
     * aufgebraucht (A15, S5 Abschnitt 6.1).
     *
     * <p>Massgeblich ist {@code configs.app_config.anz_team_generator}, gezaehlt <b>je Nutzer,
     * je Termin und je {@code kontingent_version}</b>. Das Kontingent wird nie zurueckgesetzt,
     * sondern durch einen neuen Schluessel umgangen: Sagt jemand neu zu, sagt jemand aus der
     * Besetzung ab oder aendert der Admin einen Skillwert oder eine Gast-Stufe eines
     * Teilnehmers, steigt der Zaehler, und dieselbe Person darf wieder generieren. <b>Die Absage
     * einer wartenden Zusage oeffnet das Kontingent nicht</b> (A15, Regel vom 28.11.2026) - die
     * Besetzung bleibt dieselbe.
     *
     * <p>{@code 409} und nicht {@code 429}: Es ist keine Drosselung ueber die Zeit, sondern ein
     * Zustand, der sich mit dem Teilnehmerkreis aendert - ein {@code Retry-After} liesse sich
     * gar nicht angeben.
     *
     * <p><b>Im manuellen Lauf des Admins gibt es ihn nicht</b> (A24): A15 zaehlt je Termin und
     * Teilnehmerstand, beides fehlt dort.
     */
    KONTINGENT_ERSCHOEPFT(HttpStatus.CONFLICT,
            "Für diesen Teilnehmerstand wurde bereits die zulässige Anzahl an Läufen verbraucht."),

    /**
     * Der Aufrufer hat fuer diesen Termin nicht zugesagt und darf deshalb keine Teams
     * generieren (A15, Ergaenzung vom 22.10.2026).
     *
     * <p>Generieren duerfen nur Teilnehmer mit Zusage und der Admin. Wer nie gemeldet oder
     * abgesagt hat, steht nicht in der Teilnehmerliste - er koennte sonst Kontingent
     * verbrauchen und Teams einsehen, die ihn nichts angehen. Gemeint ist die
     * <b>Zusage</b> und nicht die Aufstellung: Auch wer in der Warteschlange steht, hat
     * zugesagt und darf generieren.
     *
     * <p>{@code 403} und kein {@code 409}: Es ist keine Frage des Zustands, der sich von
     * selbst aendert, sondern eine Berechtigung - die der Aufrufer sich aber durch eine
     * Zusage verschaffen kann. Deshalb ein eigener Code und nicht {@link #KEINE_BERECHTIGUNG},
     * der "Rolle fehlt" meint: Die Oberflaeche soll hier zur Zusage raten koennen und nicht
     * allgemein eine Berechtigung vermissen.
     *
     * <p><b>Der Admin ist ausgenommen</b> - er steht vor Ort und liest die Teams vor, hat aber
     * nie eine Teilnahmezeile (das Adminprofil kann nicht zusagen).
     */
    KEINE_ZUSAGE(HttpStatus.FORBIDDEN,
            "Teams generieren darf nur, wer für diesen Termin zugesagt hat."),

    /**
     * Waehrend des Generierungslaufs hat sich der Teilnehmerkreis geaendert (A15, S5
     * Abschnitt 6.3).
     *
     * <p>Die {@code teilnehmer_version} wird zu Beginn gemerkt und am Ende gegengeprueft; weicht
     * sie ab, wird der Lauf verworfen. <b>Die Alternative waere eine Sperre auf dem Termin</b>
     * ueber die gesamte Rechnung - bei einem Vorgang von Millisekunden der schlechtere Handel.
     *
     * <p><b>Es geht nichts verloren:</b> Der Lauf rollt als Ganzes zurueck, auch das verbuchte
     * Kontingent. Der Aufruf laesst sich unveraendert wiederholen - genau das sagt
     * {@code detail}. <b>Gegengeprueft wird {@code teilnehmer_version}</b>, nicht
     * {@code kontingent_version}: Auch eine Absage waehrend des Laufs macht ihn unbrauchbar,
     * obwohl sie das Kontingent nicht oeffnet.
     */
    TEILNEHMER_GEAENDERT(HttpStatus.CONFLICT,
            "Der Teilnehmerkreis hat sich zwischenzeitlich geändert. Bitte erneut versuchen."),

    /**
     * Der Termin hat begonnen; seine Teams stehen fest (A18, S5 Abschnitt 10.2).
     *
     * <p>{@code spieltag.termin.teams_fixiert} setzt derselbe Auftrag, der einen Termin 30
     * Minuten nach Beginn abschliesst - das Flag faellt bei Beginn, der Abschluss folgt spaeter.
     * Zwischen beiden liegt das Zeitfenster, in dem der Termin noch {@code GEPLANT} ist und
     * {@link #TERMIN_GESCHLOSSEN} deshalb nicht greift.
     *
     * <p><b>Grossteils redundant und trotzdem ausdruecklich:</b> Nach Terminbeginn nimmt A7
     * ohnehin keine Rueckmeldung mehr an, der Teilnehmerkreis kann sich also nicht mehr aendern.
     * Der Gewinn ist eine benennbare Antwort statt eines Scheiterns an einer impliziten
     * Statuspruefung - und ein in der Datenbank ablesbarer Zustand.
     *
     * <p>Verschiebt der Admin den Termin wieder in die Zukunft, faellt das Flag zurueck.
     */
    TEAMS_FIXIERT(HttpStatus.CONFLICT,
            "Der Termin hat begonnen; die Teameinteilung steht fest."),

    /**
     * Fuer diesen Termin liegt bereits ein Ergebnis vor (A21, S6 Abschnitt 2.3).
     *
     * <p><b>Das ist kein Bedienfehler.</b> Nach dem Abpfiff tippen mehrere gleichzeitig; der
     * Zweite soll nicht "Fehler" sehen, sondern "hat schon jemand gemacht" - und danach das
     * bereits erfasste Ergebnis. Genau das sagt {@code detail}.
     *
     * <p>Entschieden wird der Wettlauf von {@code uq_ergebnis_termin} ueber
     * {@code ON CONFLICT ... DO NOTHING RETURNING id}: Eine leere Ergebnismenge heisst "liegt
     * schon vor". Derselbe Griff wie beim Anlegen eines Termins und aus demselben Grund -
     * "erst pruefen, dann einfuegen" liesse ein Fenster offen, in dem ein zweiter Aufruf
     * denselben Termin belegt, und der {@code INSERT} braeche doch am Constraint, mit genau
     * dem {@code 500}, den die Pruefung verhindern sollte.
     *
     * <p><b>Korrigieren darf nur der Admin</b> ({@code /admin/ergebnis/korrigieren}); wer
     * zuerst war, steht im Feld {@code erfasstVon} der Einzelansicht.
     */
    ERGEBNIS_VORHANDEN(HttpStatus.CONFLICT,
            "Für diesen Termin wurde bereits ein Ergebnis erfasst."),

    /**
     * Der Termin ist noch nicht abgeschlossen (A21, S6 Abschnitt 2.1).
     *
     * <p><b>Bewusst nicht {@link #TERMIN_GESCHLOSSEN}</b>, obwohl beide einen Status
     * beanstanden: Dort bedeutet der Code "nimmt keine Aenderung mehr an", hier ist die
     * Polaritaet umgekehrt - der Termin ist <i>noch nicht</i> so weit. Derselbe Code fuer zwei
     * entgegengesetzte Zustaende waere fuer den Aufrufer unbrauchbar; er koennte aus der
     * Antwort nicht ableiten, ob Warten hilft.
     *
     * <p>Der Fall trifft einen geplanten <b>und</b> einen abgesagten Termin: Vor dem Anpfiff
     * gibt es kein Ergebnis, und ein abgesagter Termin hat nicht stattgefunden. <b>Warten
     * hilft nur im ersten Fall</b> - der Status setzt sich 30 Minuten nach Beginn selbst
     * (A18), das Fenster ist also nie laenger als rund 35 Minuten. {@code detail} nennt
     * deshalb den tatsaechlichen Status.
     */
    TERMIN_NICHT_ABGESCHLOSSEN(HttpStatus.CONFLICT,
            "Für diesen Termin lässt sich noch kein Ergebnis erfassen."),

    /**
     * Zu diesem Termin gibt es keine Teameinteilung (A21, S6 Abschnitt 2.4).
     *
     * <p><b>Warum abgelehnt und nicht still gespeichert:</b> Ein Ergebnis ohne Einteilung hat
     * keine beteiligten Spieler. Es stuende in der Tabelle, die Bilanz bliebe unveraendert,
     * und niemand koennte spaeter sagen, ob das ein Fehler war oder ein Spiel, bei dem
     * zufaellig niemand mitgezaehlt wurde.
     *
     * <p><b>Der Fall ist selten und deshalb gefaehrlich:</b> Er tritt nur auf, wenn ein Termin
     * gespielt wurde, ohne dass jemand generiert hat - und genau dann faellt eine stumme
     * Nullbilanz nicht auf.
     *
     * <p>Massgeblich ist die Einteilung mit {@code abgeloest_am IS NULL}. Ein abgeloester Lauf
     * zaehlt nicht: Er beschreibt einen Teilnehmerkreis, der so nicht gespielt hat.
     */
    KEINE_EINTEILUNG(HttpStatus.CONFLICT,
            "Für diesen Termin wurde keine Teameinteilung erzeugt."),

    /**
     * Der Aufrufer war in diesem Termin nicht eingeteilt und darf deshalb kein Ergebnis
     * eintragen (A21, Aenderung vom 22.10.2026).
     *
     * <p>Eintragen duerfen der Admin und die Eingeteilten der <b>aktuellen</b> Einteilung:
     * Team A, Team B und der Springer, Spieler wie Gast. Wer nur zugesagt hat (etwa
     * in der Warteschlange oder nach dem Lauf), abgesagt oder sich nie gemeldet hat, steht
     * nicht darin. Nach dem Termin ist die Einteilung der einzige verlaessliche Nachweis, wer
     * gespielt hat - und die Grundlage der Bilanz. Weil der erste Eintrag gilt und nur der
     * Admin korrigieren kann, duerfte sonst ein Aussenstehender das endgueltige Ergebnis
     * setzen.
     *
     * <p>{@code 403} und kein {@code 409}, anders als {@link #KEINE_EINTEILUNG}: Es ist keine
     * Frage eines Zustands, der sich noch aendert (ein abgeschlossener Termin bekommt keine
     * neue Einteilung), sondern der Berechtigung. Und ein eigener Code statt
     * {@link #KEINE_ZUSAGE}: Dort hilft eine Zusage, hier hilft nichts - die Oberflaeche soll
     * nicht zum Zusagen raten.
     *
     * <p><b>Die Pruefung steht nach {@link #KEINE_EINTEILUNG} und vor
     * {@link #ERGEBNIS_VORHANDEN}:</b> Ohne Einteilung gibt es niemanden, der eingeteilt war,
     * und ein Nicht-Eingeteilter erfaehrt nicht, ob schon ein Ergebnis vorliegt.
     */
    NICHT_EINGETEILT(HttpStatus.FORBIDDEN,
            "Ein Ergebnis eintragen darf nur, wer in diesem Termin eingeteilt war."),

    /**
     * Der Hallenmodus ist abgeschaltet (A23, Ergaenzung vom 13.09.2026).
     *
     * <p>{@code configs.app_config.hallen_modus_aktiv} steht auf {@code false}; der Verein
     * spielt zurzeit nicht in einer gebuchten Halle. <b>A23 verlangt, dass sich der Modus
     * serverseitig abschalten laesst</b> - ein Flag, das nur der Client auswertet, waere ein
     * ausgeblendeter Knopf und keine Abschaltung. Ein alter Browser-Tab, ein Bruno-Aufruf oder
     * ein Skript kaemen daran vorbei, und am Ende steht eine Mail bei einem Aussenstehenden,
     * die sich nicht zuruecknehmen laesst.
     *
     * <p><b>Diese Pruefung steht als erste</b>, noch vor der Suche nach dem Termin: Ist die
     * Funktion aus, spielt es keine Rolle, welchen Termin der Aufruf meint - und eine
     * Datenbankabfrage fuer einen Vorgang, der ohnehin abgelehnt wird, waere verschenkt.
     * <b>Folge, die man kennen muss:</b> Bei ausgeschaltetem Modus liefert auch eine unbekannte
     * Termin-Id diesen Code und nicht {@code 404}.
     *
     * <p>{@code 409} und nicht {@code 403}: Es fehlt keine Berechtigung - der Admin darf, die
     * Funktion ist nur aus. Und es aendert sich mit einer Einstellung, nicht mit der Rolle.
     */
    HALLE_MODUS_INAKTIV(HttpStatus.CONFLICT,
            "Der Hallenmodus ist nicht aktiv."),

    /**
     * Die Vorlauffrist fuer die Hallenabsage ist abgelaufen (A23, S7 Abschnitt 3.3).
     *
     * <p>Zulaessig ist die Absage, solange bis zum Terminbeginn mindestens
     * {@code configs.app_config.halle_vorlauf_stunden} verbleiben. <b>{@code detail} nennt den
     * geltenden Vorlauf und den spaetesten Zeitpunkt</b> - "zu spaet" ohne Zahlen zwingt den
     * Admin, die Konfiguration nachzuschlagen.
     *
     * <p><b>Ein bereits vergangener Termin faellt automatisch darunter</b>; es braucht keine
     * zweite Pruefung auf die Vergangenheit, die Differenz ist dann negativ. Das gilt auch bei
     * einem Vorlauf von {@code 0}, der "bis zum Anpfiff" bedeutet.
     *
     * <p>{@code 409} und nicht {@code 400}: Die Anfrage ist in Ordnung, der Zeitpunkt ist es
     * nicht. Anders als bei {@link #TERMIN_GESCHLOSSEN} hilft Warten hier nie - die Frist
     * laeuft in die falsche Richtung.
     */
    HALLE_FRIST_ABGELAUFEN(HttpStatus.CONFLICT,
            "Die Frist für die Absage beim Hallenbetreiber ist abgelaufen."),

    /**
     * Es ist keine Empfaengeradresse fuer den Hallenbetreiber hinterlegt (A23, S7 Abschnitt 3.2).
     *
     * <p>{@code configs.app_config.halle_email} ist nullbar und ohne sie gibt es kein Ziel.
     * <b>Die leere Adresse ist ein Fehler, die leere Vorlage nicht</b> - eine Nachricht mit
     * Betreff und Datenblock ist eine vollstaendige Absage, eine Nachricht ohne Empfaenger ist
     * keine.
     *
     * <p><b>Geprueft wird erst nach der Frist</b>: Wer beides falsch hat, soll zuerst erfahren,
     * was er nicht mehr aendern kann. Umgekehrt schickte man ihn in die Konfiguration, nur damit
     * er danach erfaehrt, dass es ohnehin zu spaet ist.
     */
    HALLE_NICHT_KONFIGURIERT(HttpStatus.CONFLICT,
            "Es ist keine E-Mail-Adresse für den Hallenbetreiber hinterlegt."),

    /**
     * Fuer diesen Termin ist die Absage an den Hallenbetreiber bereits hinausgegangen
     * (A23, S7 Abschnitt 2.3).
     *
     * <p><b>Das ist kein Bedienfehler</b>, sondern die Antwort auf den Doppelklick - dieselbe
     * Lage wie bei {@link #ERGEBNIS_VORHANDEN}. Die Oberflaeche zeigt "ist schon raus" und den
     * Zeitpunkt, den {@code detail} nennt und den die Einzelansicht als {@code halleAbgesagtAm}
     * fuehrt.
     *
     * <p>Entschieden wird der Wettlauf in der Datenbank: Der bedingte {@code UPDATE} mit
     * {@code WHERE halle_abgesagt_am IS NULL} trifft genau eine oder keine Zeile. "Erst lesen,
     * dann schreiben, dann versenden" liesse ein Fenster offen, in dem zwei gleichzeitige Klicks
     * beide durchkommen - <b>und der Hallenbetreiber bekaeme zwei Mails.</b> Das ist der
     * teuerste Fehler dieses Meilensteins, teurer als eine ausgebliebene Nachricht.
     *
     * <p><b>Es gibt keinen Weg zurueck.</b> Eine versandte Absage laesst sich nicht zuruecknehmen;
     * faellt der Termin doch nicht aus, bleibt nur der Anruf beim Betreiber.
     */
    HALLE_BEREITS_ABGESAGT(HttpStatus.CONFLICT,
            "Für diesen Termin wurde bereits eine Absage an den Hallenbetreiber versendet."),

    /**
     * Push-Benachrichtigungen sind auf diesem Server nicht eingerichtet (A25b, S8
     * Abschnitt 7.4).
     *
     * <p>Es fehlt mindestens eine der drei VAPID-Angaben in der Umgebung, oder sie passen
     * nicht zueinander. {@code PushConfig} hat das beim Start protokolliert und Push
     * abgeschaltet; die Anwendung laeuft ohne sie vollstaendig weiter.
     *
     * <p><b>{@code VERSAND_FEHLGESCHLAGEN} wird nicht wiederverwendet.</b> Jener Code bedeutet
     * "ein nachgelagerter Dienst war nicht erreichbar, wiederhole den Aufruf" - hier ist
     * nichts fehlgeschlagen, es ist nichts eingerichtet, und <b>Wiederholen hilft nie</b>. Ein
     * Client, der die beiden nicht unterscheiden kann, baut entweder eine sinnlose
     * Wiederholung ein oder zeigt bei einem echten Ausfall "nicht eingerichtet".
     *
     * <p>{@code 503} und nicht {@code 404}: Der Endpunkt existiert, die Funktion ist nur nicht
     * betriebsbereit. Fuer die Oberflaeche heisst das <b>ausblenden</b>, nicht deaktiviert
     * anzeigen - es gibt nichts, was der Nutzer daran aendern koennte.
     *
     * <p>Betroffen sind {@code GET /push/schluessel/lesen} und
     * {@code POST /admin/push/test}. Die uebrigen Push-Endpunkte antworten weiterhin normal:
     * Ein Abonnement anzulegen ist ohne Schluessel sinnlos, aber der Personenschalter und die
     * Statusauskunft bleiben brauchbar.
     */
    PUSH_NICHT_KONFIGURIERT(HttpStatus.SERVICE_UNAVAILABLE,
            "Push-Benachrichtigungen sind auf diesem Server nicht eingerichtet."),

    EINGABE_UNGUELTIG(HttpStatus.BAD_REQUEST, "Ungültige Eingabedaten."),
    INTERNER_FEHLER(HttpStatus.INTERNAL_SERVER_ERROR, "Ein unerwarteter Fehler ist aufgetreten."),
    INHALT_NICHT_GEFUNDEN(HttpStatus.NOT_FOUND, "Der gesuchte Inhalt wurde nicht gefunden.");

    private final HttpStatus status;
    private final String standardMeldung;

    Fehlercode(HttpStatus status, String standardMeldung) {
        this.status = status;
        this.standardMeldung = standardMeldung;
    }

    public HttpStatus getStatus() { return status; }
    public String getStandardMeldung() { return standardMeldung; }
}
