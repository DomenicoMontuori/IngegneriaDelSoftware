package it.unisa.ui.dialogs;

import it.unisa.models.Prenotazione;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;

public class DialogConfermaElPrenotazioni extends Dialog<Boolean> {
     /**
	 * [Form di Scelta] Bind {@link FXML} al {@link RadioButton} per la scelta tra l'eliminazione della occorrenza singola o ricorrente
	 */
	@FXML private RadioButton singolaORicorrenza;

    /**
	 * [Visualizzazione] Bind {@link FXML} al {@link ListView} per la visualizzazione delle prenotazioni che saranno eliminate
	 */
	@FXML private ListView<Prenotazione> prenotazioniDaEliminare;
    /**
	 * [Conferma Eliminazione] Bind {@link FXML} al {@link Button} per confermare l'eliminazione della/delle {@link Prenotazione}
	 */
	@FXML private Button conferma;
    /**
     * [Conferma Eliminazione] Bind {@link FXML} al {@link Button} per annullare l'eliminazione della/delle {@link Prenotazione}
     */
	@FXML private Button annulla;
	@FXML
	private void initialize() {

    }

}
