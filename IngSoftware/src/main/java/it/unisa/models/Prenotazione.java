package it.unisa.models;

import java.time.LocalDate;
import java.time.LocalDateTime;



/**
 * Rappresenta la prenotazione di un'aula per un docente.
 * <p>
 * Una prenotazione è legata a un'{@code Aula} tramite il suo codice e a un
 * {@code Docente} tramite la sua email istituzionale. Può essere singola
 * oppure ricorrente: in tal caso si ripete fino a {@link #getFineRicorrenza()}
 * e tutte le occorrenze condividono lo stesso identificativo di ricorrenza.
 */
public class Prenotazione {
    /**
     * Id della prenotazione, chiave univoca assegnata nell'assegnazione nel database
     * {@code -1} o {@code null} se non ancora definito
     * {@code >=0} id assegnato
     */
    private Integer idPrenotazione;

    /**
     * Codice dell'aula prenotata 
     * (riferimento all'aula tramite il suo codice univoco)
     */
    private String aulaCodice;

    /**
     * Email istituzionale del docente che effettua la prenotazione
     * (riferimento al docente tramite la sua email univoca)
     */
    private String docenteEmail;

    /**
     * Denominazione della prenotazione
     */
    private String denominazione;

    /**
     * Tipo della prenotazione
     */
    private String tipo;

    /**
     * Data e ora di inizio della prenotazione
     */
    private LocalDateTime inizio;

    /**
     * Data e ora di fine della prenotazione
     */
    private LocalDateTime fine;

    /**
     * Data di fine della ricorrenza (inclusa), per le prenotazioni ricorrenti
     */
    private LocalDate fineRicorrenza;

    /**
     * Identificativo della ricorrenza a cui appartiene la prenotazione
     */
    private Integer idRicorrenza;

    public Prenotazione(Integer idPrenotazione,String aulaCodice,String docenteEmail,String denominazione,String tipo,LocalDateTime inizio,LocalDateTime fine, Integer idRiccorenza, LocalDate fineRicorrenza) {
        this.idPrenotazione = idPrenotazione;
        this.aulaCodice = aulaCodice;
        this.docenteEmail = docenteEmail;
        this.denominazione = denominazione;
        this.tipo = tipo;
        this.inizio = inizio;
        this.fine = fine;
        this.fineRicorrenza = fineRicorrenza;
        this.idRicorrenza = idRiccorenza;
    }
    public Prenotazione(String aulaCodice,String docenteEmail,String denominazione,String tipo,LocalDateTime inizio,LocalDateTime fine) {
        this.idPrenotazione = null;
        this.aulaCodice = aulaCodice;
        this.docenteEmail = docenteEmail;
        this.denominazione = denominazione;
        this.tipo = tipo;
        this.inizio = inizio;
        this.fine = fine;
        this.fineRicorrenza = null;
        this.idRicorrenza = null;
    }
    public Prenotazione(String aulaCodice,String docenteEmail,String denominazione,String tipo,LocalDateTime inizio,LocalDateTime fine, LocalDate fineRicorrenza) {
        this.idPrenotazione = null;
        this.aulaCodice = aulaCodice;
        this.docenteEmail = docenteEmail;
        this.denominazione = denominazione;
        this.tipo = tipo;
        this.inizio = inizio;
        this.fine = fine;
        this.fineRicorrenza = fineRicorrenza;
        this.idRicorrenza = null;
    }
    /**
     * Restituisce l'identificativo della prenotazione
     * @return l'identificativo della prenotazione. {@code -1} o {@code null} se non ancora definito. {@code >=0} id assegnato
     */
    public Integer getIdPrenotazione() {
        return idPrenotazione;
    }
    /**
     * Imposta l'identificativo della prenotazione
     * @param id Iidentificativo della prenotazione {@code -1} o {@code null} se non ancora definito. {@code >=0} id assegnato
     */
    public void setIdPrenotazione(Integer id) {
        this.idPrenotazione = id;
    }


    /**
     * Restituisce il codice dell'aula prenotata.
     *
     * @return il codice dell'aula associata alla prenotazione
     */
    public String getAulaCodice() {
        return aulaCodice;
    }

    /**
     * Imposta l'aula prenotata tramite il suo codice.
     *
     * @param aulaCodice il codice univoco dell'aula da prenotare
     */
    public void setAulaCodice(String aulaCodice) {
        this.aulaCodice = aulaCodice;
    }

    /**
     * Restituisce l'email del docente che ha effettuato la prenotazione.
     *
     * @return l'email istituzionale del docente
     */
    public String getDocenteEmail() {
        return docenteEmail;
    }

    /**
     * Imposta il docente della prenotazione tramite la sua email.
     *
     * @param docenteEmail l'email istituzionale univoca del docente
     */
    public void setDocenteEmail(String docenteEmail) {
        this.docenteEmail = docenteEmail;
    }

    /**
     * Restituisce la denominazione della prenotazione.
     *
     * @return la denominazione della prenotazione
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * Imposta la denominazione della prenotazione.
     *
     * @param denominazione la nuova denominazione
     */
    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    /**
     * Restituisce il tipo della prenotazione.
     *
     * @return il tipo della prenotazione
     */
    public String getTipo() {
        return tipo;
    }

    /**
     * Imposta il tipo della prenotazione.
     *
     * @param tipo il nuovo tipo della prenotazione
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    /**
     * Restituisce data e ora di inizio della prenotazione.
     *
     * @return data e ora di inizio
     */
    public LocalDateTime getInizio() {
        return inizio;
    }

    /**
     * Imposta data e ora di inizio della prenotazione.
     *
     * @param inizio data e ora di inizio
     */
    public void setInizio(LocalDateTime inizio) {
        this.inizio = inizio;
    }

    /**
     * Restituisce data e ora di fine della prenotazione.
     *
     * @return data e ora di fine
     */
    public LocalDateTime getFine() {
        return fine;
    }

    /**
     * Imposta data e ora di fine della prenotazione.
     *
     * @param fine data e ora di fine
     */
    public void setFine(LocalDateTime fine) {
        this.fine = fine;
    }

    /**
     * Restituisce la data di fine della ricorrenza.
     *
     * @return la data (inclusa) fino alla quale la prenotazione si ripete,
     *         oppure {@code null} se la prenotazione non è ricorrente
     */
    public LocalDate getFineRicorrenza() {
        return fineRicorrenza;
    }

    /**
     * Imposta la data di fine della ricorrenza.
     *
     * @param fineRicorrenza la data (inclusa) fino alla quale la prenotazione si ripete,
     *                       oppure {@code null} se la prenotazione non è ricorrente
     */
    public void setFineRicorrenza(LocalDate fineRicorrenza) {
        this.fineRicorrenza = fineRicorrenza;
    }

    /**
     * Restituisce l'identificativo della ricorrenza.
     *
     * @return l'identificativo della ricorrenza a cui appartiene la prenotazione
     */
    public Integer getIdRicorrenza() {
        return idRicorrenza;
    }
    
    /**
     * Imposta l'identificativo della ricorrenza.
     *
     * @param id l'identificativo della ricorrenza a cui appartiene la prenotazione. {@code -1} o {@code null} se non ancora definito. {@code >=0} id assegnato
     */
    public void setIdRicorrenza(Integer id) {
        this.idRicorrenza = id;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Prenotazione{");

        sb.append(this.getIdPrenotazione());
        sb.append(";");

        sb.append(this.getAulaCodice());
        sb.append(";");

        sb.append(this.getDocenteEmail());
        sb.append(";");

        sb.append(this.getDenominazione());
        sb.append(";");

        sb.append(this.getInizio().toString());
        sb.append(";");

        sb.append(this.getFine().toString());
        
        if (this.getIdRicorrenza()!=null) {
            sb.append(";");
            sb.append(this.getIdRicorrenza());
        }
        if (this.getFineRicorrenza()!=null) {
            sb.append(";");
            sb.append(this.getFineRicorrenza().toString());
        }
        sb.append("}");
        return sb.toString();
    }
}

/**
 * @page sovrapposizioneprenotazione Sovrapposizione di prenotazioni
 * 
 * Due prenotazioni (A e B) si sovrappongono quando l'aula o il docente coincidono e quando si verifica una di queste opzioni:
 * <ul>
 * <li>la data e ora di inizio di A è {@code dataEOraInizioB <= dataEOraInizioA < dataEOraFineB}</li>
 * <li>la data e ora di inizio di B è {@code dataEOraInizioA <= dataEOraInizioB < dataEOraFineA}</li>
 * <li>la data e ora di fine di A è {@code dataEOraInizioB < dataEOraFineA <= dataEOraFineB}</li>
 * <li>la data e ora di fine di B è {@code dataEOraInizioA < dataEOraFineB <= dataEOraFineA}</li>
 * </ul>
 * 
 */