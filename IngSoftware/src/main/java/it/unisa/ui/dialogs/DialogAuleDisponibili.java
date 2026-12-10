package it.unisa.ui.dialogs;

import java.time.LocalDateTime;

import it.unisa.db.Archivio;
import it.unisa.models.Aula;
import it.unisa.ui.UiUtility;
import it.unisa.ui.components.DateTimePicker;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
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
    @FXML private TableColumn<Aula, Integer> colCapienza;

    @FXML private Label messaggioDisponibilita;

    private DateTimePicker pickerInizio;
    private DateTimePicker pickerFine;

    private ObservableList<Aula> listaAuleDisponibili = FXCollections.observableArrayList();

    public DialogAuleDisponibili() {
        this.getChildren().add(UiUtility.load(this, "dialogAuleDisponibili.fxml"));
    }

    @FXML
    private void initialize() {
        pickerInizio = new DateTimePicker(dataInizio, oreInizio, minutiInizio);
        pickerFine = new DateTimePicker(dataFine, oreFine, minutiFine);

        colCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));

        tabellaDisponibili.setItems(listaAuleDisponibili);

        btnChiudi.setOnAction(e -> chiudi());
        btnCerca.setOnAction(e -> cercaAuleDisponibili());
    }

    private void chiudi() {
        UiUtility.chiudiDialog(btnChiudi, null);
    }

    private void mostraMessaggio(String testo, boolean errore) {
        messaggioDisponibilita.setText(testo);
        messaggioDisponibilita.getStyleClass().removeAll("error-message", "muted");
        messaggioDisponibilita.getStyleClass().add(errore ? "error-message" : "muted");
        messaggioDisponibilita.setVisible(true);
        messaggioDisponibilita.setManaged(true);
    }

    private void nascondiMessaggio() {
        messaggioDisponibilita.setVisible(false);
        messaggioDisponibilita.setManaged(false);
    }

    private void cercaAuleDisponibili() {
        nascondiMessaggio();
        listaAuleDisponibili.clear();

        LocalDateTime inizio = pickerInizio.getData();
        LocalDateTime fine = pickerFine.getData();
        String capienzaStr = capienzaMinima.getText().trim();

        // 1. DateTimePicker restituisce null se data, ore (0-23) o minuti (0-59) mancano o non sono validi
        if (inizio == null || fine == null) {
            mostraMessaggio("Inserisci data e ora valide sia per l'inizio che per la fine (ore 0-23, minuti 0-59).", true);
            return;
        }

        // 2. Verifica che l'istante di inizio preceda quello di fine
        if (!inizio.isBefore(fine)) {
            mostraMessaggio("La data e l'ora di inizio devono precedere quelle di fine.", true);
            return;
        }

        // 3. Parsing opzionale della capienza minima
        Integer capienzaMin = null;
        if (!capienzaStr.isEmpty()) {
            try {
                capienzaMin = Integer.parseInt(capienzaStr);
                if (capienzaMin < 0) {
                    mostraMessaggio("La capienza minima deve essere un numero positivo.", true);
                    return;
                }
            } catch (NumberFormatException e) {
                mostraMessaggio("La capienza minima deve essere un numero intero.", true);
                return;
            }
        }

        // 4. Recupera le aule libere dall'archivio e filtra per capienza minima
        if (Archivio.gestioneArchivio != null) {
            Iterable<Aula> libere = Archivio.gestioneArchivio.getAuleLibere(inizio, fine);
            if (libere != null) {
                for (Aula a : libere) {
                    if (capienzaMin == null || a.getCapienza() >= capienzaMin) {
                        listaAuleDisponibili.add(a);
                    }
                }
            }
        }

        if (listaAuleDisponibili.isEmpty()) {
            mostraMessaggio("Nessuna aula disponibile per la fascia oraria e la capienza indicate.", false);
        }
    }
}