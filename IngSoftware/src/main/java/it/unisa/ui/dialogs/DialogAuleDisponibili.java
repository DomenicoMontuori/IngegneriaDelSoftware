package it.unisa.ui.dialogs;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Aula;
import it.unisa.ui.UiUtility;
import it.unisa.ui.components.DateTimePicker;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;

public class DialogAuleDisponibili extends VBox {

    @FXML private Button btnChiudi;

    @FXML private DatePicker dataInizio;
    @FXML private TextField oreInizio;
    @FXML private TextField minutiInizio;

    @FXML private DatePicker dataFine;
    @FXML private TextField oreFine;
    @FXML private TextField minutiFine;

    @FXML private TextField capienzaMinima;
    @FXML private Button btnCerca;

    @FXML private TableView<Aula> tabellaDisponibili;
    @FXML private TableColumn<Aula, String> colCodice;
    @FXML private TableColumn<Aula, String> colNome;
    @FXML private TableColumn<Aula, String> colEdificio;
    @FXML private TableColumn<Aula, String> colCapienza;

    private DateTimePicker pickerInizio;
    private DateTimePicker pickerFine;
    private LocalDateTime inizioRicerca;
    private LocalDateTime fineRicerca;

    private final ObservableList<Aula> listaAuleDisponibili = FXCollections.observableArrayList();

    public DialogAuleDisponibili() {
        getChildren().setAll(UiUtility.load(this, "dialogAuleDisponibili.fxml"));
    }

    public DialogAuleDisponibili(LocalDateTime inizio, LocalDateTime fine) {
        this();
        if (inizio != null) pickerInizio.setData(inizio);
        if (fine != null) pickerFine.setData(fine);
        if (inizio != null && fine != null && inizio.isBefore(fine)) {
            cercaAuleDisponibili();
        }
    }

    @FXML
    private void initialize() {
        pickerInizio = new DateTimePicker(dataInizio, oreInizio, minutiInizio);
        pickerFine = new DateTimePicker(dataFine, oreFine, minutiFine);

        LocalDateTime oraCorrente = LocalDateTime.now();
        pickerInizio.setData(oraCorrente.withMinute(0));
        pickerFine.setData(oraCorrente.plusHours(1).withMinute(0));

        capienzaMinima.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches("[0-9]*") ? change : null));

        UiUtility.colonna(colCodice, Aula::getCodice);
        UiUtility.colonna(colNome, Aula::getNome);
        UiUtility.colonna(colEdificio, Aula::getEdificio);
        UiUtility.colonna(colCapienza, a -> String.valueOf(a.getCapienza()));

        tabellaDisponibili.setItems(listaAuleDisponibili);
        tabellaDisponibili.setTooltip(new Tooltip("Doppio clic su un'aula per selezionarla."));
        tabellaDisponibili.setRowFactory(tabella -> {
            TableRow<Aula> riga = new TableRow<>();
            riga.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2 && !riga.isEmpty()) {
                    UiUtility.chiudiDialog(riga, riga.getItem());
                }
            });
            return riga;
        });

        btnChiudi.setOnAction(e -> UiUtility.chiudiDialog(btnChiudi, null));
        btnCerca.setOnAction(e -> cercaAuleDisponibili());
    }

    /** Restituisce l'inizio dell'ultima ricerca completata. */
    public LocalDateTime getInizioRicerca() {
        return inizioRicerca;
    }

    /** Restituisce la fine dell'ultima ricerca completata. */
    public LocalDateTime getFineRicerca() {
        return fineRicerca;
    }

    private void cercaAuleDisponibili() {
        listaAuleDisponibili.clear();

        LocalDateTime inizio = pickerInizio.getData();
        LocalDateTime fine = pickerFine.getData();
        String capienzaStr = capienzaMinima.getText().trim();

        if (inizio == null || fine == null) {
            UiUtility.mostraMessaggio(this, "Intervallo non valido",
                    "Inserisci data e ora valide sia per l'inizio che per la fine (ore 0-23, minuti 0-59).");
            return;
        }

        if (!inizio.isBefore(fine)) {
            UiUtility.mostraMessaggio(this, "Intervallo non valido",
                    "La data e l'ora di inizio devono precedere quelle di fine.");
            return;
        }

        Integer capienzaMin = null;
        if (!capienzaStr.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capienzaStr);
            } catch (NumberFormatException e) {
                UiUtility.mostraMessaggio(this, "Criterio non valido",
                        "La capienza minima deve essere un numero intero positivo.");
                return;
            }
        }

        if (Archivio.gestioneArchivio == null) return;

        List<Aula> trovate = new ArrayList<>();
        try {
            Iterable<Aula> libere = Archivio.gestioneArchivio.getAuleLibere(inizio, fine);
            if (libere != null) {
                for (Aula aula : libere) {
                    if (capienzaMin == null || aula.getCapienza() >= capienzaMin) {
                        trovate.add(aula);
                    }
                }
            }
        } catch (ErroreEccezione ex) {
            UiUtility.mostraMessaggio(this, "Errore ricerca",
                    ex.getMessage() != null ? ex.getMessage() : "Impossibile cercare le aule disponibili.");
            return;
        }

        inizioRicerca = inizio;
        fineRicerca = fine;
        trovate.sort(Comparator.comparing(Aula::getCodice, String.CASE_INSENSITIVE_ORDER));
        listaAuleDisponibili.setAll(trovate);

        if (listaAuleDisponibili.isEmpty()) {
            UiUtility.mostraMessaggio(this, "Nessuna aula disponibile",
                    "Non ci sono aule libere con i criteri selezionati.");
        }
    }
}