package it.unisa.ui;

import it.unisa.db.Archivio;
import it.unisa.exception.ConflictsEccezione;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.dialogs.DialogAuleDisponibili;
import it.unisa.ui.dialogs.DialogConfermaElPrenotazioni;
import it.unisa.ui.dialogs.DialogPrenotazione;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

/**
 * Sezione per la gestione delle prenotazioni
 */
public class PrenotazioneSezione extends BorderPane {
    /**
     * [Filtraggio] Bind {@link FXML} al {@link ComboBox} per filtrare le prenotazioni per aula
     */
    @FXML private ComboBox<Aula> filtroAula;
    /**
     * [Filtraggio] Bind {@link FXML} al {@link ComboBox} per filtrare le prenotazioni per docente
     */
    @FXML private ComboBox<Docente> filtroDocente;
    /**
     * [Filtraggio] Bind {@link FXML} al {@link TextField} per filtrare le prenotazioni per attivita
     */
    @FXML private TextField txtAttivita;
    /**
     * [Navigazione] Bind {@link FXML} al {@link Button} per visualizzare le aule disponibili
     */
    @FXML private Button btnDisponibilita;
    /**
     * [Navigazione] Bind {@link FXML} al {@link Button} per creare una nuova prenotazione
     */
    @FXML private Button btnNuovaPrenotazione;
    /**
     * [Filtraggio] Bind {@link FXML} al {@link Button} per filtrare le prenotazioni
     */
    @FXML private Button btnFiltraPrenotazioni;
    /**
     * [Filtraggio] Bind {@link FXML} al {@link Button} per azzerare i filtri
     */
    @FXML private Button btnAzzeraFiltri;
    /**
     * [Tabella] Bind {@link FXML} al {@link TableView} per visualizzare le prenotazioni
     */
    @FXML private TableView<Prenotazione> tabellaPrenotazioni;
    /**
     * [Colonne Tabella] Bind {@link FXML} alle {@link TableColumn} per visualizzare le date di inizio e fine delle prenotazioni
     */
    @FXML private TableColumn<Prenotazione, LocalDateTime> colInizio, colFine;
    /**
     * [Colonne Tabella] Bind {@link FXML} alle {@link TableColumn} per visualizzare le informazioni delle prenotazioni
     */
    @FXML private TableColumn<Prenotazione, String> colDocentePrenotazione, colTipoAttivita, colDenominazione, colRicorrenza, colAulaPrenotazione;
    /**
     * [Colonne Tabella] Bind {@link FXML} alle {@link TableColumn} per visualizzare le azioni delle prenotazioni
     */
    @FXML private TableColumn<Prenotazione, Void> colAzioniPrenotazione;

    /**
     * Lista delle prenotazioni
     */
    private final ObservableList<Prenotazione> lista = FXCollections.observableArrayList();

    /**
     * Costruttore della sezione di prenotazione
     */
    public PrenotazioneSezione() {
        setCenter(UiUtility.load(this, "PrenotazioneSezione.fxml"));
    }

    /**
     * Inizializza la sezione di prenotazione
     */
    @FXML
    private void initialize() {
        UiUtility.scelta(filtroAula, a -> a.getCodice() + " — " + a.getNome());
        UiUtility.scelta(filtroDocente, d -> d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");

        UiUtility.colonnaData(colInizio, Prenotazione::getInizio);
        UiUtility.colonnaData(colFine, Prenotazione::getFine);
        UiUtility.colonna(colAulaPrenotazione, Prenotazione::getAulaCodice);
        UiUtility.colonna(colDocentePrenotazione, Prenotazione::getDocenteEmail);
        UiUtility.colonna(colTipoAttivita, Prenotazione::getTipo);
        UiUtility.colonna(colDenominazione, Prenotazione::getDenominazione);
        UiUtility.colonna(colRicorrenza, p -> p.getFineRicorrenza() == null ? "—" : "Settimanale");
        UiUtility.azioni(colAzioniPrenotazione, this::apri, this::elimina);

        tabellaPrenotazioni.setItems(lista);
        caricaFiltri();
        aggiorna();

        btnFiltraPrenotazioni.setOnAction(e -> aggiorna());
        btnAzzeraFiltri.setOnAction(e -> azzeraFiltri());
        btnNuovaPrenotazione.setOnAction(e -> apri(null));
        btnDisponibilita.setOnAction(e -> {
            DialogAuleDisponibili dialog = new DialogAuleDisponibili();
            UiUtility.<Aula>mostraDialog(this, dialog, aula -> {
                if (aula != null) {
                    apriDialog(new DialogPrenotazione(aula, dialog.getInizioRicerca(), dialog.getFineRicerca()));
                }
            });
        });
    }

    /**
     * Carica i filtri dalla gestione archivio
     */
    private void caricaFiltri() {
        if (Archivio.gestioneArchivio == null) {
            UiUtility.mostraMessaggio(this, "Errore", "Impossibile caricare i filtri");
            return;
        }

        try {
            List<Aula> aule = new ArrayList<>();
            Iterable<Aula> auleArchivio = Archivio.gestioneArchivio.getAule();
            if (auleArchivio != null) {
                for (Aula a : auleArchivio) aule.add(a);
            }
            aule.sort(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER));
            filtroAula.getItems().setAll(aule);

            List<Docente> docenti = new ArrayList<>();
            Iterable<Docente> docentiArchivio = Archivio.gestioneArchivio.getDocenti();
            if (docentiArchivio != null) {
                for (Docente d : docentiArchivio) docenti.add(d);
            }
            docenti.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));
            filtroDocente.getItems().setAll(docenti);
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento filtri",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile caricare aule e docenti.");
        }
    }

    /**
     * Azzera i filtri e aggiorna la tabella
     */
    private void azzeraFiltri() {
        filtroAula.setValue(null);
        filtroDocente.setValue(null);
        txtAttivita.clear();
        aggiorna();
    }

    /**
     * Aggiorna la tabella delle prenotazioni
     */
    private void aggiorna() {
        lista.clear();
        if (Archivio.gestioneArchivio == null) {
            UiUtility.mostraMessaggio(this, "Errore", "Impossibile caricare le prenotazioni");
            return;
        }

        try {
            Iterable<Prenotazione> tutte = Archivio.gestioneArchivio.getPrenotazioni();
            if (tutte == null) return;

            Aula aula = filtroAula.getValue();
            Docente docente = filtroDocente.getValue();
            String attivita = txtAttivita.getText().trim().toLowerCase(Locale.ROOT);

            for (Prenotazione p : tutte) {
                boolean okAula = aula == null || aula.getCodice().equals(p.getAulaCodice());
                boolean okDocente = docente == null || docente.getEmail().equals(p.getDocenteEmail());
                boolean okAttivita = attivita.isEmpty()
                        || p.getDenominazione().toLowerCase(Locale.ROOT).contains(attivita)
                        || p.getTipo().toLowerCase(Locale.ROOT).contains(attivita);

                if (okAula && okDocente && okAttivita) {
                    lista.add(p);
                }
            }
            lista.sort(Comparator.comparing(Prenotazione::getInizio));
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile caricare le prenotazioni.");
        }
    }

    /**
     * Apre il dialog per creare o modificare una prenotazione
     * @param prenotazione la prenotazione da modificare, o null per crearne una nuova
     */
    private void apri(Prenotazione prenotazione) {
        DialogPrenotazione dialog = (prenotazione == null)
                ? new DialogPrenotazione()
                : new DialogPrenotazione(prenotazione);
        apriDialog(dialog);
    }

    /** Mostra il dialog e salva solo dopo la conferma dell'operatore. 
     * @param dialog il dialog da mostrare
     */
    private void apriDialog(DialogPrenotazione dialog) {
        UiUtility.<Prenotazione>mostraDialog(this, dialog, risultato -> {
            if (risultato == null) return;
            if (Archivio.gestioneArchivio == null) {
                UiUtility.mostraMessaggio(this, "Errore", "Archivio non disponibile: impossibile salvare la prenotazione.");
                return;
            }

            try {
                boolean salvato;
                if (risultato.getIdPrenotazione() != null) {
                    salvato = Archivio.gestioneArchivio.editPrenotazione(risultato) != null;
                } else if (risultato.getFineRicorrenza() != null) {
                    Iterable<Prenotazione> serie = Archivio.gestioneArchivio.insertSerie(risultato);
                    salvato = serie != null && serie.iterator().hasNext();
                } else {
                    salvato = Archivio.gestioneArchivio.insertPrenotazione(risultato) != null;
                }

                aggiorna();
                if (!salvato) {
                    UiUtility.mostraMessaggio(this, "Errore salvataggio",
                            "Impossibile salvare la prenotazione. Verifica i dati inseriti.");
                }
            } catch (ConflictsEccezione ex) {
                int n = (ex.getConflitti() != null) ? ex.getConflitti().size() : 0;
                String dettaglio = n > 0 ? " (" + n + " sovrapposizioni rilevate)" : "";
                UiUtility.mostraMessaggio(this, "Conflitto di orario",
                        "L'aula o il docente risultano già impegnati nella fascia oraria selezionata" + dettaglio + ".");
            } catch (ErroreEccezione ex) {
                String msg = (ex.getMessage() != null && !ex.getMessage().isEmpty())
                        ? ex.getMessage()
                        : "Errore durante il salvataggio della prenotazione.";
                UiUtility.mostraMessaggio(this, "Errore salvataggio", msg);
            }
        });
    }

    /**
     * Elimina una prenotazione
     * @param p la prenotazione da eliminare
     */
    private void elimina(Prenotazione p) {
        if (Archivio.gestioneArchivio == null) {
            UiUtility.mostraMessaggio(this, "Errore", "Impossibile eliminare la prenotazione");
            return;
        }

        Iterable<Prenotazione> tutte;
        try {
            tutte = Archivio.gestioneArchivio.getPrenotazioni();
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile recuperare le prenotazioni della serie.");
            return;
        }

        UiUtility.<Boolean>mostraDialog(this,
                new DialogConfermaElPrenotazioni(p, tutte),
                serie -> {
                    if (serie == null) return;

                    try {
                        boolean eliminato;
                        if (serie && p.getIdRicorrenza() != null) {
                            eliminato = Archivio.gestioneArchivio.removeSerie(p.getIdRicorrenza(), p.getInizio());
                        } else {
                            eliminato = Archivio.gestioneArchivio.removePrenotazione(p) != null;
                        }

                        aggiorna();
                        if (!eliminato) {
                            UiUtility.mostraMessaggio(this, "Errore eliminazione",
                                    "Impossibile eliminare la prenotazione selezionata.");
                        }
                    } catch (ErroreEccezione ex) {
                        UiUtility.mostraMessaggio(this, "Errore eliminazione",
                                ex.getMessage() != null ? ex.getMessage() : "Impossibile eliminare la prenotazione selezionata.");
                    }
                });
    }
}