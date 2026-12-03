package it.unisa.ui.components;

/**
 * Classe che implementa un selettore di ora e minuti sottoforma utilizzando due TextField raggruppati
 */
public class TimePicker {
    /**
     * Il valore delle ore
     */
    private int ore;
    /**
     * Il valore dei minuti
     */
    private int minuti;
    

    /**
     * Restituisce il valore delle ore 
     * @return il valore delle ore
     */
    public int getOre() {
        return ore;
    }

    /**
     * Imposta un nuovo valore per le ore
     * @param ore il nuovo valore per le ore
     */
    public void setOre(int ore) {
        this.ore = ore;
    }

    /**
     * Restituisce il valore dei minuti 
     * @return il valore dei minuti
     */
    public int getMinuti() {
        return minuti;
    }

    /**
     * Imposta un nuovo valore per i minuti
     * @param ore il nuovo valore per i minuti
     */
    public void setMinuti(int minuti) {
        this.minuti = minuti;
    }
}