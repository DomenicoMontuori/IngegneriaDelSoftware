package it.unisa.models;

import java.time.LocalDateTime;

/**
* Rappresenta l'aula del dipartimento.
* <p>
* L'aula è identificato in modo univoco dal suo codice univoco.
*/
public class Aula {
    /**
     * Codice univoco identificativo dell'aula.
     */
    private final String codice;

    /**
     * Nome dell'aula.
     */
    private String nome;

    /**
     * Edificio nel quale è ubicata l'aula.
     */
    private String edificio;

    /**
     * Piano sul quale si trova l'aula.
     * <p>
     * Convenzione: {@code 0} indica il piano terra, 
     * i valori positivi indicano i piani rialzati, 
     * i valori negativi indicano i piani interrati.
     */
    private int piano;

    /**
     * Capienza dell'aula, espressa come numero di posti.
     * <p>
     * Deve essere un numero intero strettamente maggiore di zero
     * ({@code capienza > 0}).
     */
    private int capienza;


    /**
     * Inizializza la classe aula.
     *
     * @param codice    codice univoco identificativo dell'aula
     * @param nome      nome dell'aula
     * @param edificio  edificio nel quale è ubicata l'aula
     * @param piano     piano dell'aula: 0 per il piano terra, valori positivi per i piani
     *                  rialzati, valori negativi per i piani interrati
     * @param capienza  capienza dell'aula, intero strettamente maggiore di 0
     * @throws IllegalArgumentException se {@code capienza <= 0}
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di 0");
        }
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * Restituisce il codice univoco identificativo dell'aula.
     * 
     * @return il codice dell'aula.
     */
    public String getCodice() {
        return codice;
    }

    /**
     * Restituisce il nome dell'aula.
     * 
     * @return il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }
    /**
     * Imposta il nome dell'aula.
     * 
     * @param nome il nuovo nome dell'aula
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce l'edificio in cui è ubicata l'aula.
     * @return l'edificio in cui è ubicata l'aula.
     */
    public String getEdificio() {
        return edificio;
    }
    /**
     * Imposta l'edificio in cui è ubicata l'aula.
     * 
     * @param edificio il nuovo edificio in cui è ubicata l'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }


    /**
     * Restituisce la capienza dell'aula.
     * @return la capienza dell'aula.
     */
    public int getCapienza() {
        return capienza;
    }
    /**
     * Imposta la capienza dell'aula.
     * @param capienza la capienza dell'aula.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * Restistuisc il piano su quale si trova l'aula.
     * @return {@code > 0} per piani rialzati, {@code = 0} per il piano terra, {@code < 0} per i piani interrati.
     */
    public int getPiano() {
        return piano;
    }
    /**
     * Imposta il piano su quale si trova l'aula.
     * @param piano {@code > 0} per piani rialzati, {@code = 0} per il piano terra, {@code < 0} per i piani interrati.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }


    /**
     * Controlla se l'aula è libera per una data e ora passati come parametro
     * @param dataOra Data e ora per cui controllare
     */
    public boolean isLibera(LocalDateTime dataOra) {return false;}

    
}

/**
 * @page sovrapposizioneaula Sovrapposizione di aule
 * Due aule sono sovrapposte quando il loro codice è uguale 
 * 
 */