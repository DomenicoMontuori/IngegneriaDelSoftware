package it.unisa.models;

public class Aula {
    private String codice;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;

    // Codice
    public String getCodice() {
        return codice;
    }
    public void setCodice(String codice) {
        this.codice = codice;
    }

    // Nome
    public String getNome() {
        return nome;
    }
    public void setNome(String nome) {
        this.nome = nome;
    }

    // Edificio
    public String getEdificio() {
        return edificio;
    }
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    // Capienza
    public int getCapienza() {
        return capienza;
    }
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    // Piano
    public int getPiano() {
        return piano;
    }
    public void setPiano(int piano) {
        this.piano = piano;
    }

}
