package de.fubo.appserver.domain.spieltag;

/**
 * Ausgang der Absage eines Gastes durch den Admin (Ergaenzung vom 24.10.2026, erweitert am
 * 28.11.2026).
 *
 * <p>Vier Zustaende statt eines Wahrheitswerts, weil der Dienst vier verschiedene Dinge tun
 * muss: bei {@link #KEINE_TEILNAHME} ablehnen ({@code 404}), bei {@link #BEREITS_ABGESAGT}
 * nichts aendern und trotzdem {@code 204} melden, bei {@link #ABGESAGT_AUS_BESETZUNG} beide
 * Zaehler fortschreiben und protokollieren, bei {@link #ABGESAGT_WARTEND} nur
 * {@code teilnehmer_version} und protokollieren.
 *
 * <h2>Zwei Werte statt eines {@code ABGESAGT} mit Zusatzangabe (28.11.2026)</h2>
 * Die Alternative waere ein Record mit einem Wahrheitswert "aus der Besetzung" gewesen. Der
 * Wert haette nur bei einem der drei Ausgaenge eine Bedeutung und bei den beiden anderen
 * irgendeinen Inhalt. Mit zwei Konstanten bleibt der {@code switch} im Dienst
 * <b>vollstaendig und vom Compiler geprueft</b>: Wer einen weiteren Ausgang ergaenzt, muss an
 * dieser einen Stelle entscheiden, ob er das Kontingent oeffnet.
 */
public enum GastAbsageErgebnis {

    /** Fuer diesen Termin gibt es keine Teilnahme mit diesem Gastnamen. */
    KEINE_TEILNAHME,

    /** Die Teilnahme war schon eine Absage; es wurde nichts geaendert. */
    BEREITS_ABGESAGT,

    /**
     * Die Zusage wurde zurueckgenommen, und sie stand unmittelbar davor in der Besetzung
     * (Position bis {@code maxTeilnehmer}). Oeffnet das Generierungskontingent.
     */
    ABGESAGT_AUS_BESETZUNG,

    /**
     * Die Zusage wurde zurueckgenommen, sie stand aber in der Warteschlange. Die Einteilung
     * veraltet, das Kontingent bleibt, wie es ist.
     */
    ABGESAGT_WARTEND
}
