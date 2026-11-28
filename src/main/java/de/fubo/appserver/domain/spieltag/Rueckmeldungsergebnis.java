package de.fubo.appserver.domain.spieltag;

/**
 * Was eine Rueckmeldung am Teilnehmerkreis geaendert hat - entschieden in derselben
 * SQL-Anweisung, die sie schreibt ({@code TeilnahmeRepository}).
 *
 * <h2>Warum zwei Wahrheitswerte und nicht einer</h2>
 * Bis zum 28.11.2026 genuegte {@code neueZusage}: Nur eine neue Zusage oeffnete das
 * Generierungskontingent. Seither oeffnet es auch eine Absage, die <b>aus der Besetzung</b>
 * kommt (Position bis {@code maxTeilnehmer}). Beide Faelle stehen getrennt da, weil sie
 * verschiedene Ursachen haben und getrennt geprueft werden; die Entscheidung, was daraus
 * folgt, steht an genau einer Stelle ({@link #oeffnetKontingent()}).
 *
 * <p>Die beiden Werte schliessen sich aus: {@code neueZusage} verlangt eine Zusage
 * <i>nach</i> der Anweisung, {@code besetzungVerlassen} eine Zusage <i>davor</i> und keine
 * danach.
 *
 * @param neueZusage         jetzt zugesagt, vorher nicht (keine Zeile oder Absage)
 * @param besetzungVerlassen vorher zugesagt und auf einer Position bis {@code maxTeilnehmer},
 *                           jetzt abgesagt. {@code false} fuer eine wartende Zusage, eine
 *                           wiederholte Absage und eine Absage ohne vorherige Zeile
 */
public record Rueckmeldungsergebnis(boolean neueZusage, boolean besetzungVerlassen) {

    /**
     * Ob die Rueckmeldung das Generierungskontingent des Termins oeffnet (A15, Regel vom
     * 28.11.2026): bei einer neuen Zusage und bei einer Absage aus der Besetzung. In beiden
     * Faellen ist der Kreis der Eingeteilten ein anderer - es kommt jemand hinzu, oder jemand
     * faellt weg und ein Wartender rueckt nach.
     *
     * @return {@code true}, wenn neben {@code teilnehmer_version} auch
     *         {@code kontingent_version} steigen muss
     */
    public boolean oeffnetKontingent() {
        return neueZusage || besetzungVerlassen;
    }
}
