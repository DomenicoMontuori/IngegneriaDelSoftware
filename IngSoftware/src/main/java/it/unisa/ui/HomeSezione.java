package it.unisa.ui;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import it.unisa.db.Archivio;
import it.unisa.exception.ErroreEccezione;
import it.unisa.models.Prenotazione;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;

/**
 * Sezione per la visualizzazione della home
 */
public class HomeSezione extends BorderPane {
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra la data e l'ora attuale
	 */
	@FXML private Label lblDataOra; 
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule libere per l'attuale data e ora
	 */
	@FXML private Label lblAuleLibere;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule prenotate per l'attuale data e ora
	 */
	@FXML private Label lblAulePrenotate;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti libero per l'attuale data e ora
	 */
	@FXML private Label lblDocentiLiberi;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti prenotati per l'attuale data e ora
	 */
	@FXML private Label lblDocentiOccupati;
	/**
	 * [Tabella] Bind {@link FXML} al {@link TableView} dove sono listate le prenotazioni in corso
	 */
	@FXML private TableView<Prenotazione> tabellaInCorso; 
	/**
	 * [Colonne Tabella] Bind {@link FXML} alle colonne della tabella.
	 */
	@FXML private TableColumn<Prenotazione, String> colAula, colAttivita, colDocente, colOrario;

	/**
	 * Costruttore della sezione home.
	 */
	public HomeSezione() {
		setCenter(UiUtility.load(this, "HomeSezione.fxml"));
	}
	
	/**
	 * Inizializza la sezione home.
	 */
	@FXML
	private void initialize() {
		UiUtility.colonna(colAula, Prenotazione::getAulaCodice);
		UiUtility.colonna(colAttivita, Prenotazione::getDenominazione);
		UiUtility.colonna(colDocente, Prenotazione::getDocenteEmail);
		UiUtility.colonna(
			colOrario,
			p -> UiUtility.DATA.format(p.getInizio()) + " - " + UiUtility.DATA.format(p.getFine()));
		update();
	}

	/**
	 * Aggiorna i dati della sezione home.
	 */
	public void update() {
        lblDataOra.setText(UiUtility.DATA.format(LocalDateTime.now()));

        Archivio db = Archivio.gestioneArchivio;
        if (db == null) {
            azzera();
            return;
        }

        try {
            int numAuleLibere = conta(db.getAuleLibere());
            int numAuleTotali = conta(db.getAule());
            int numDocentiLiberi = conta(db.getDocentiLiberi());
            int numDocentiTotali = conta(db.getDocenti());

            lblAuleLibere.setText(String.valueOf(numAuleLibere));
            lblAulePrenotate.setText(String.valueOf(Math.max(0, numAuleTotali - numAuleLibere)));
            lblDocentiLiberi.setText(String.valueOf(numDocentiLiberi));
            lblDocentiOccupati.setText(String.valueOf(Math.max(0, numDocentiTotali - numDocentiLiberi)));

            List<Prenotazione> attive = new ArrayList<>();
            Iterable<Prenotazione> inCorso = db.getPrenotazioniInCorso();
            if (inCorso != null) {
                for (Prenotazione p : inCorso) {
                    attive.add(p);
                }
            }
            attive.sort(Comparator.comparing(Prenotazione::getFine)
                    .thenComparing(Prenotazione::getAulaCodice, String.CASE_INSENSITIVE_ORDER));

            tabellaInCorso.getItems().setAll(attive);
        } catch (ErroreEccezione ex) {
			azzera();
            UiUtility.mostraMessaggio(this, "Errore", ex.getMessage());
        }
    }

	/**
	 * Azzera i dati della sezione home.
	 */
	private void azzera() {
        lblAuleLibere.setText("0");
        lblAulePrenotate.setText("0");
        lblDocentiLiberi.setText("0");
        lblDocentiOccupati.setText("0");
        tabellaInCorso.getItems().clear();
    }

	/**
	 * Conta gli elementi in un iterable.
	 * @param elementi l'iterable da contare
	 * @return il numero di elementi
	 */
    @SuppressWarnings("unused")
	private static int conta(Iterable<?> elementi) {
        if (elementi == null) return 0;
        if (elementi instanceof Collection<?>) {
            return ((Collection<?>) elementi).size();
        }
        int count = 0;
        for (Object e : elementi) {
            count++;
        }
        return count;
    }
}