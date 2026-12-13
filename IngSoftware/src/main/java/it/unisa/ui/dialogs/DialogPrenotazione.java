package it.unisa.ui.dialogs;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.UiUtility;
import it.unisa.ui.components.DateTimePicker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * {@link Dialog} di inserimento di una nuova Prenotazione
 */
public class DialogPrenotazione extends VBox {
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link TextField} del tipo di attività della prenotazione
	 */
    @FXML private Label titoloDialogPrenotazione;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link DatePicker} della data di inizio della prenotazione
	 */
    @FXML private DatePicker dataInizio, dataFine, termineRicorrenza;
    /**
	 * [Form di Inserimento] Bind {@link FXML} ai {@link TextField} delle ore e dei minuti di inizio e fine della prenotazione
	 */
    @FXML private TextField oreInizio, minutiInizio, oreFine, minutiFine, tipoAttivita, denominazione;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link ComboBox} per selezionare l'aula.
	 */
    @FXML private ComboBox<Aula> sceltaAula;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link ComboBox} per selezionare il docente.
	 */
    @FXML private ComboBox<Docente> sceltaDocente;
    /**
	 * [Form di Inserimento] Bind {@link FXML} al {@link CheckBox} per selezionare se la prenotazione è ricorrente.
	 */
    @FXML private CheckBox checkRicorrente;
    /**
	 * [Annulla Prenotazione] Bind {@link FXML} al {@link Button} per annullare la prenotazione.
	 */
    @FXML private Button btnAnnulla;
    /**
	 * [Salva Prenotazione] Bind {@link FXML} al {@link Button} per salvare la prenotazione.
	 */
    @FXML private Button btnSalva;
    /**
	 * [Aule Disponibili] Bind {@link FXML} al {@link Button} per cercare le aule disponibili.
	 */
    @FXML private Button btnCercaDisponibili;

	/**
	 * [DateTimePicker] Bind {@link FXML} al {@link DateTimePicker} per selezionare l'orario di inizio della prenotazione.
	 */
    private DateTimePicker pickerInizio, pickerFine;
	/**
	 * [Prenotazione] Prenotazione originale, se presente.
	 */
    private Prenotazione originale;

    /**
     * Costruttore di default.
     */
    public DialogPrenotazione() {
        getChildren().setAll(UiUtility.load(this, "dialogPrenotazione.fxml"));
    }

    /** Precompila l'aula e l'intervallo scelti nella ricerca delle disponibilità. 
     * @param aula Aula da precompilare
     * @param inizio Inizio dell'intervallo da precompilare
     * @param fine Fine dell'intervallo da precompilare
     */
    public DialogPrenotazione(Aula aula, LocalDateTime inizio, LocalDateTime fine) {
        this();
        if (aula != null) selezionaAula(aula.getCodice());
        if (inizio != null) pickerInizio.setData(inizio);
        if (fine != null) pickerFine.setData(fine);
    }

    /**
     * Precompila i dati, mantenendo l'identificativo dell'eventuale prenotazione esistente.
     * @param prenotazione La prenotazione da modificare
     */
    public DialogPrenotazione(Prenotazione prenotazione) {
        this();
        if (prenotazione == null) return;
        this.originale = prenotazione;

        if (prenotazione.getIdPrenotazione() != null) {
            titoloDialogPrenotazione.setText("Modifica prenotazione");
        }
        pickerInizio.setData(prenotazione.getInizio());
        pickerFine.setData(prenotazione.getFine());
        tipoAttivita.setText(prenotazione.getTipo());
        denominazione.setText(prenotazione.getDenominazione());
        selezionaAula(prenotazione.getAulaCodice());

        for (Docente d : sceltaDocente.getItems()) {
            if (d.getEmail().equals(prenotazione.getDocenteEmail())) {
                sceltaDocente.setValue(d);
                break;
            }
        }
        checkRicorrente.setSelected(prenotazione.getFineRicorrenza() != null);
        termineRicorrenza.setValue(prenotazione.getFineRicorrenza());
    }

    /**
     * Inizializza il dialog.
     */
    @FXML
    private void initialize() {
        pickerInizio = new DateTimePicker(dataInizio, oreInizio, minutiInizio);
        pickerFine = new DateTimePicker(dataFine, oreFine, minutiFine);

        LocalDateTime oraCorrente = LocalDateTime.now();
        pickerInizio.setData(oraCorrente.withMinute(0));
        pickerFine.setData(oraCorrente.plusHours(1).withMinute(0));

        termineRicorrenza.disableProperty().bind(checkRicorrente.selectedProperty().not());
        UiUtility.scelta(sceltaAula, a -> a.getCodice() + " — " + a.getNome());
        UiUtility.scelta(sceltaDocente, d -> d.getCognome() + " " + d.getNome() + " (" + d.getEmail() + ")");

        carica();

        btnAnnulla.setOnAction(e -> UiUtility.chiudiDialog(btnAnnulla, null));
        btnSalva.setOnAction(e -> salva());
        btnCercaDisponibili.setOnAction(e -> cercaDisponibili());
    }

    /**
     * Carica i dati dall'archivio.
     */
    private void carica() {
        if (Archivio.gestioneArchivio == null) return;

        try {
            List<Aula> aule = new ArrayList<>();
            Iterable<Aula> auleArchivio = Archivio.gestioneArchivio.getAule();
            if (auleArchivio != null) {
                for (Aula a : auleArchivio) aule.add(a);
            }
            aule.sort(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER));
            sceltaAula.getItems().setAll(aule);

            List<Docente> docenti = new ArrayList<>();
            Iterable<Docente> docentiArchivio = Archivio.gestioneArchivio.getDocenti();
            if (docentiArchivio != null) {
                for (Docente d : docentiArchivio) docenti.add(d);
            }
            docenti.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));
            sceltaDocente.getItems().setAll(docenti);
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile caricare aule e docenti.");
        }
    }

    /**
     * Seleziona l'aula corrispondente al codice fornito.
     */
    private void selezionaAula(String codice) {
        if (codice == null) return;
        for (Aula a : sceltaAula.getItems()) {
            if (codice.equals(a.getCodice())) {
                sceltaAula.setValue(a);
                break;
            }
        }
    }

    /**
     * Cerca le aule disponibili nell'intervallo di tempo specificato.
     */
    private void cercaDisponibili() {
        LocalDateTime inizio = pickerInizio.getData();
        LocalDateTime fine = pickerFine.getData();
        if (inizio == null || fine == null || !inizio.isBefore(fine)) {
            UiUtility.mostraMessaggio(this, "Intervallo non valido", "Inserisci un intervallo di data e ora valido.");
            return;
        }
        DialogAuleDisponibili dialog = new DialogAuleDisponibili(inizio, fine);
        UiUtility.<Aula>mostraDialog(this, dialog, aula -> {
            if (aula != null) {
                selezionaAula(aula.getCodice());
                pickerInizio.setData(dialog.getInizioRicerca());
                pickerFine.setData(dialog.getFineRicerca());
            }
        });
    }

    /**
     * Salva la prenotazione.
     */
    private void salva() {
        LocalDateTime inizio = pickerInizio.getData();
        LocalDateTime fine = pickerFine.getData();
        if (inizio == null || fine == null || !inizio.isBefore(fine)) {
            UiUtility.mostraMessaggio(this, "Dati non validi", "Inserisci data e ora valide: la fine deve seguire l'inizio.");
            return;
        }
        if (sceltaAula.getValue() == null || sceltaDocente.getValue() == null
                || tipoAttivita.getText().trim().isEmpty() || denominazione.getText().trim().isEmpty()) {
            UiUtility.mostraMessaggio(this, "Campi obbligatori mancanti", "Compila aula, docente, tipo e denominazione dell'attività.");
            return;
        }
        LocalDate termine = checkRicorrente.isSelected() ? termineRicorrenza.getValue() : null;
        if (checkRicorrente.isSelected() && (termine == null || termine.isBefore(inizio.toLocalDate()))) {
            UiUtility.mostraMessaggio(this, "Ricorrenza non valida", "Indica una data di termine della ricorrenza valida.");
            return;
        }
        if (termine != null && fine.isAfter(inizio.plusWeeks(1))) {
            UiUtility.mostraMessaggio(this, "Durata non valida", "Una prenotazione settimanale non può durare più di una settimana.");
            return;
        }

        Prenotazione p = new Prenotazione(
                sceltaAula.getValue().getCodice(),
                sceltaDocente.getValue().getEmail(),
                denominazione.getText().trim(),
                tipoAttivita.getText().trim(),
                inizio,
                fine,
                termine);

        if (originale != null) {
            p.setIdPrenotazione(originale.getIdPrenotazione());
            p.setIdRicorrenza(originale.getIdRicorrenza());
        }
        if (originale != null && originale.getIdRicorrenza() != null
                && originale.getIdRicorrenza() > 0 && termine == null) {
            confermaRimozioneRicorrenza(p);
        } else {
            UiUtility.chiudiDialog(btnSalva, p);
        }
    }

    /**
     * Mostra le occorrenze che saranno eliminate prima di confermare la modifica.
     * @param modificata Prenotazione modificata
     */
    private void confermaRimozioneRicorrenza(Prenotazione modificata) {
        if (Archivio.gestioneArchivio == null) {
            UiUtility.mostraMessaggio(this, "Errore", "Archivio non disponibile: impossibile verificare la ricorrenza.");
            return;
        }

        List<Prenotazione> successive = new ArrayList<>();
        try {
            for (Prenotazione p : Archivio.gestioneArchivio.getPrenotazioni()) {
                if (originale.getIdRicorrenza().equals(p.getIdRicorrenza())
                        && !originale.getIdPrenotazione().equals(p.getIdPrenotazione())
                        && !p.getInizio().isBefore(originale.getInizio())) {
                    successive.add(p);
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore caricamento", "Impossibile verificare le occorrenze della ricorrenza.");
            return;
        }
        successive.sort(Comparator.comparing(Prenotazione::getInizio));
        UiUtility.<Boolean>mostraDialog(this, new DialogConfermaEliminazione(successive), confermato -> {
            if (Boolean.TRUE.equals(confermato)) {
                UiUtility.chiudiDialog(btnSalva, modificata);
            }
        });
    }
}