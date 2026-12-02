package it.unisa.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Prenotazione {
    private String aulaCodice;
    private String docenteEmail;
    private String denominazione;
    private String tipo;
    private LocalDateTime inizio;
    private LocalDateTime fine;
    private LocalDate fineRicorrenza;
    private int idRicorrenza;

    // Bind all'aula tramite codice
    public String getAulaCodice() {
        return aulaCodice;
    }
    public void setAulaCodice(String aulaCodice) {
        this.aulaCodice = aulaCodice;
    }

    // Bind al docente tramite email
    public String getDocenteEmail() {
        return docenteEmail;
    }
    public void setDocenteEmail(String docenteEmail) {
        this.docenteEmail = docenteEmail;
    }

    // Denominazione
    public String getDenominazione() {
        return denominazione;
    }
    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    // Tipo
    public String getTipo() {
        return tipo;
    }
    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    // Data+Ora di inizio
    public LocalDateTime getInizio() {
        return inizio;
    }
    public void setInizio(LocalDateTime inizio) {
        this.inizio = inizio;
    }

    // Data+Ora di fine
    public LocalDateTime getFine() {
        return fine;
    }
    public void setFine(LocalDateTime fine) {
        this.fine = fine;
    }

    // Data di fine ricorrenza (inclusa)
    public LocalDate getFineRicorrenza() {
        return fineRicorrenza;
    }
    public void setFineRicorrenza(LocalDate fineRicorrenza) {
        this.fineRicorrenza = fineRicorrenza;
    }
    public int getIdRicorrenza() {
        return idRicorrenza;
    }
}
