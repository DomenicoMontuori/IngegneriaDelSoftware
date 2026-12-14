package it.unisa.ui.dialogs;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import it.unisa.models.Prenotazione;
import it.unisa.ui.UiUtility;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.layout.VBox;

/**
 * Dialog per la conferma dell'eliminazione di una o più prenotazioni
 */
public class DialogConfermaElPrenotazioni extends VBox {
	/**
	 * [Form di Scelta] Bind {@link FXML} al {@link RadioButton} per la scelta tra l'eliminazione della occorrenza singola o ricorrente
	 */
    @FXML private RadioButton radioSingola, radioSerie;
	/**
	 * [Visualizzazione] Bind {@link FXML} al {@link ListView} per la visualizzazione delle prenotazioni che saranno eliminate
	 */
    @FXML private ListView<Prenotazione> listaOccorrenze;
	/**
	 * [Conferma Eliminazione] Bind {@link FXML} al {@link Button} per confermare l'eliminazione della/delle {@link Prenotazione}
	 */
    @FXML private Button btnConferma, btnAnnulla;

	/**
	 * [Prenotazione Selezionata] Rappresenta la prenotazione selezionata per l'eliminazione
	 */
    private final Prenotazione selezionata;
	/**
	 * [Lista Successive] Rappresenta le prenotazioni successive a quella selezionata
	 */
    private final List<Prenotazione> successive = new ArrayList<>();

    /**
	 * Costruttore della classe
     * @param selezionata La prenotazione selezionata per l'eliminazione
	 * @param prenotazioni Le prenotazioni successive a quella selezionata
     */
    public DialogConfermaElPrenotazioni(Prenotazione selezionata, Iterable<Prenotazione> prenotazioni) {
        getChildren().setAll(UiUtility.load(this, "dialogConfermaElPrenotazione.fxml"));
        this.selezionata = selezionata;
        if (selezionata == null) return;

        boolean ricorrente = selezionata.getIdRicorrenza() != null && selezionata.getIdRicorrenza() > 0;
        radioSingola.setSelected(true);
        radioSerie.setDisable(!ricorrente);

        if (ricorrente && prenotazioni != null) {
            for (Prenotazione p : prenotazioni) {
                if (selezionata.getIdRicorrenza().equals(p.getIdRicorrenza())
                        && !p.getInizio().isBefore(selezionata.getInizio())) {
                    successive.add(p);
                }
            }
            successive.sort(Comparator.comparing(Prenotazione::getInizio));
        }
        aggiornaLista();
    }

    /**
	 * Inizializza il dialog
     */
    @FXML
    private void initialize() {
        listaOccorrenze.setCellFactory(v -> new ListCell<Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean vuota) {
                super.updateItem(p, vuota);
                setText(vuota || p == null ? null : p.getDenominazione() + " - " + UiUtility.DATA.format(p.getInizio()));
            }
        });

        radioSerie.selectedProperty().addListener((o, vecchio, nuovo) -> aggiornaLista());
        btnAnnulla.setOnAction(e -> UiUtility.chiudiDialog(btnAnnulla, null));
        btnConferma.setOnAction(e -> UiUtility.chiudiDialog(btnConferma, radioSerie.isSelected()));
    }

    /**
	 * Aggiorna la lista delle prenotazioni
     */
    private void aggiornaLista() {
        if (selezionata == null) return;
        if (radioSerie.isSelected()) {
            listaOccorrenze.getItems().setAll(successive);
        } else {
            listaOccorrenze.getItems().setAll(selezionata);
        }
    }
}