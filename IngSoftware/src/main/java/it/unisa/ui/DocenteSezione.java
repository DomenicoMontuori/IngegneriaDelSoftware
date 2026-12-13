package it.unisa.ui;

import java.util.ArrayList;
import java.util.List;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.dialogs.DialogConfermaEliminazione;
import it.unisa.ui.dialogs.DialogDocente;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

/**
 * Sezione per la gestione dei docenti
 */
public class DocenteSezione extends BorderPane {

    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del cognome del docente
     */
    @FXML private TextField txtCognomeDocente;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del nome del docente
     */
    @FXML private TextField txtNomeDocente;
    /**
     * [Form di Inserimento] Bind {@link FXML} al {@link TextField} dell'email del docente
     */
    @FXML private TextField txtEmailDocente;
    /**
     * [Cerca Docenti] Bind {@link FXML} al {@link Button} che cerca i docenti
     */
    @FXML private Button btnCercaDocenti;
    /**
     * [Cerca Docenti] Bind {@link FXML} al {@link Button} che mostra tutti i docenti
     */
    @FXML private Button btnTuttiDocenti;
    /**
     * [Cerca Docenti] Bind {@link FXML} al {@link Button} che apre la finestra per inserire un nuovo docente
     */
    @FXML private Button btnNuovoDocente;
    /**
     * [Tabella] Bind {@link FXML} alla {@link TableView} che mostra i docenti
     */
    @FXML private TableView<Docente> tabellaDocenti;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra il cognome del docente
     */
    @FXML private TableColumn<Docente, String> colCognomeDocente;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra il nome del docente
     */
    @FXML private TableColumn<Docente, String> colNomeDocente;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra l'email del docente
     */
    @FXML private TableColumn<Docente, String> colEmailDocente;
    /**
     * [Tabella Colonna] Bind {@link FXML} alla {@link TableColumn} che mostra le azioni sui docenti
     */
    @FXML private TableColumn<Docente, Void> colAzioniDocente;

    /**
     * [Tabella] Lista dei docenti
     */
    private final ObservableList<Docente> listaDocenti = FXCollections.observableArrayList();

    /**
     * Crea una nuova sezione per la gestione dei docenti
     */
    public DocenteSezione() {
        setCenter(UiUtility.load(this, "DocenteSezione.fxml"));
    }

    /**
     * Inizializza la sezione per la gestione dei docenti
     */
    @FXML
    private void initialize() {
        UiUtility.colonna(colCognomeDocente, Docente::getCognome);
        UiUtility.colonna(colNomeDocente, Docente::getNome);
        UiUtility.colonna(colEmailDocente, Docente::getEmail);

        tabellaDocenti.setItems(listaDocenti);
        caricaDocenti();

        btnCercaDocenti.setOnAction(e -> cercaDocenti());
        btnTuttiDocenti.setOnAction(e -> azzeraRicerca());
        btnNuovoDocente.setOnAction(e -> nuovoDocente());
        UiUtility.azioni(colAzioniDocente, this::modificaDocente, this::eliminaDocente);
    }

    /**
     * Carica i docenti dall'archivio
     */
    private void caricaDocenti() {
        listaDocenti.clear();
        if (Archivio.gestioneArchivio == null) return;

        try {
            Iterable<Docente> docenti = Archivio.gestioneArchivio.getDocenti();
            if (docenti != null) {
                for (Docente d : docenti) {
                    listaDocenti.add(d);
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile caricare i docenti.");
        }
    }

    /**
     * Cerca i docenti in base ai criteri di ricerca
     */
    private void cercaDocenti() {
        String cognome = txtCognomeDocente.getText().trim().toLowerCase();
        String nome = txtNomeDocente.getText().trim().toLowerCase();
        String email = txtEmailDocente.getText().trim().toLowerCase();

        listaDocenti.clear();
        if (Archivio.gestioneArchivio != null) {
            try {
                Iterable<Docente> docenti = Archivio.gestioneArchivio.getDocenti();
                if (docenti != null) {
                    for (Docente d : docenti) {
                        boolean okCognome = cognome.isEmpty() || d.getCognome().toLowerCase().contains(cognome);
                        boolean okNome = nome.isEmpty() || d.getNome().toLowerCase().contains(nome);
                        boolean okEmail = email.isEmpty() || d.getEmail().toLowerCase().contains(email);

                        if (okCognome && okNome && okEmail) {
                            listaDocenti.add(d);
                        }
                    }
                }
            } catch (ErroreEccezione ex) {
                UiUtility.mostraMessaggio(this, "Errore ricerca",
                        ex.getMessage() != null ? ex.getMessage() : "Impossibile eseguire la ricerca.");
                return;
            }
        }

        if (listaDocenti.isEmpty()) {
            UiUtility.mostraMessaggio(this, "Ricerca docenti", "Nessun docente trovato.");
        }
    }

    /**
     * Azzera i criteri di ricerca e ricarica tutti i docenti
     */
    private void azzeraRicerca() {
        txtCognomeDocente.clear();
        txtNomeDocente.clear();
        txtEmailDocente.clear();
        caricaDocenti();
    }

    /**
     * Apre il dialog per l'inserimento di un nuovo docente
     */
    private void nuovoDocente() {
        UiUtility.<Docente>mostraDialog(this, new DialogDocente(), nuovo -> {
            if (nuovo != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.insertDocente(nuovo) != null) {
                        caricaDocenti();
                    } else {
                        UiUtility.mostraMessaggio(this, "Errore inserimento", "Email docente già esistente o dati non validi.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore inserimento",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile inserire il docente.");
                }
            }
        });
    }

    /**
     * Apre il dialog per la modifica di un docente
     * @param docente Il docente da modificare
     */
    private void modificaDocente(Docente docente) {
        UiUtility.<Docente>mostraDialog(this, new DialogDocente(docente), docenteModificato -> {
            if (docenteModificato != null) {
                try {
                    if (Archivio.gestioneArchivio != null && Archivio.gestioneArchivio.editDocente(docenteModificato) != null) {
                        caricaDocenti();
                    } else {
                        UiUtility.mostraMessaggio(this, "Errore modifica", "Impossibile aggiornare il docente.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore modifica",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile aggiornare il docente.");
                }
            }
        });
    }

    /**
     * Elimina un docente e gestisce le prenotazioni associate
     * @param docente Il docente da eliminare
     */
    private void eliminaDocente(Docente docente) {
        if (Archivio.gestioneArchivio == null) return;

        List<Prenotazione> prenotazioniAssociate = new ArrayList<>();
        try {
            Iterable<Prenotazione> tutte = Archivio.gestioneArchivio.getPrenotazioni();
            if (tutte != null) {
                for (Prenotazione p : tutte) {
                    if (docente.getEmail().equals(p.getDocenteEmail())) {
                        prenotazioniAssociate.add(p);
                    }
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile verificare le prenotazioni del docente.");
            return;
        }

        UiUtility.<Boolean>mostraDialog(this, new DialogConfermaEliminazione(docente, prenotazioniAssociate), confermato -> {
            if (Boolean.TRUE.equals(confermato)) {
                try {
                    if (Archivio.gestioneArchivio.removeDocente(docente) != null) {
                        caricaDocenti();
                    } else {
                        UiUtility.mostraMessaggio(this, "Errore eliminazione", "Impossibile eliminare il docente.");
                    }
                } catch (ErroreEccezione ex) {
                    UiUtility.mostraMessaggio(this, "Errore eliminazione",
                            ex.getMessage() != null ? ex.getMessage() : "Impossibile eliminare il docente.");
                }
            }
        });
    }
}