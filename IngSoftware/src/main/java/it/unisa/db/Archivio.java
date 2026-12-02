package it.unisa.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;

public class Archivio {
    private static final String SCHEMA = ""
    +"CREATE TABLE IF NOT EXISTS Aula ("
        +"codiceAula varchar(100) NOT NULL UNIQUE PRIMARY KEY,"
        +"nome VARCHAR(100),"
        +"edificio VARCHAR(100),"
        +"piano INT,"
        +"capienza INT NOT NULL CHECK DEFAULT 1 (capienza > 0)"
    +");"
    +"CREATE TABLE IF NOT EXISTS Docente ("
        +"email VARCHAR(150) NOT NULL UNIQUE PRIMARY KEY,"
        +"nome VARCHAR(30),"
        +"cognome VARCHAR(30)"
    +");"
    +"CREATE TABLE IF NOT EXISTS Prenotazione ("
        +"idPrenotazione INT AUTO_INCREMENT PRIMARY KEY,"
        +"codiceAulaPrenotata INT NOT NULL,"
        +"emailDocenteResponsabile INT NOT NULL,"
        +"idPrimaPrenotazioneRicorrente INT,"
        +"tipoAttivita VARCHAR(100) NOT NULL,"
        +"denominazioneAttivita VARCHAR(100) NOT NULL,"
        +"dataEOraInizio DATETIME NOT NULL,"
        +"dataEOraFine DATETIME NOT NULL CHECK (dataEOraFine > dataEOraInizio),"
        +"dataFineserie DATE,"

        +"CONSTRAINT fk_prenotazione_aula"
            +"FOREIGN KEY (codiceAulaPrenotata) REFERENCES Aula(codiceAula),"

        +"CONSTRAINT fk_prenotazione_docente"
            +"FOREIGN KEY (emailDocenteResponsabile) REFERENCES Docente(email)"
    +");";

    private final Connection conn;
    ArchivioSingolo<Aula> aula;
    ArchivioSingolo<Docente> docente;
    ArchivioSingolo<Prenotazione> prenotazione;
    

    // var url = "jdbc:sqlite:my.db"; new Archivio(url);
    Archivio(String url) throws SQLException {
        this.conn = DriverManager.getConnection(url);
        try {
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON"); // before any transaction
                st.execute(SCHEMA);
            }
        } catch (SQLException | RuntimeException e) {
            conn.close();
            throw e;
        }
        this.aula = new ArchivioSingolo<Aula>(conn, "aula");
        this.docente = new ArchivioSingolo<Docente>(conn, "docente");
        this.prenotazione = new ArchivioSingolo<Prenotazione>(conn, "prenotazione");
    }
}
