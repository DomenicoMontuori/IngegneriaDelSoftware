package it.unisa.models;

/**
* Rappresenta un docente del dipartimento.
* <p>
* Il docente è identificato in modo univoco dalla sua email istituzionale.
*/
public class Docente {

    /**
     * L'email istituzionale univoca identificativa del docente
     */
    private final String email;

    /**
     * Il nome del docente
     */
    private String nome;

    /**
     * Il cognome del docente
     */
    private String cognome;

    /**
     * Costruisce un nuovo docente.
     *
     * @param email   email istituzionale univoca del docente
     * @param nome    nome del docente
     * @param cognome cognome del docente
     */
    public Docente(String email, String nome, String cognome) {
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }

    /**
     * Restituisce l'email istituzionale del docente.
     *
     * @return l'email istituzionale univoca del docente
     */
    public String getEmail() {
        return email;
    }

    /**
     * Restituisce il nome del docente.
     *
     * @return il nome del docente
     */
    public String getNome() {
        return nome;
    }

    /**
     * Imposta il nome del docente.
     *
     * @param nome il nuovo nome del docente
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * Restituisce il cognome del docente.
     *
     * @return il cognome del docente
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * Imposta il cognome del docente.
     *
     * @param cognome il nuovo cognome del docente
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Docente");

        sb.append(this.getEmail());
        sb.append(";");

        sb.append(this.getNome());
        sb.append(";");

        sb.append(this.getCognome());

        sb.append("}");
        return sb.toString();
    }
}
/**
 * @page sovrapposizionedocente Sovrapposizione di docenti
 * Due docenti sono sovrapposti quando la loro email istituzionale è uguale 
 * 
 */