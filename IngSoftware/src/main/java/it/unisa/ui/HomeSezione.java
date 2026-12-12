package it.unisa.ui;

import it.unisa.db.Archivio;
import it.unisa.models.Prenotazione;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.BorderPane;

public class HomeSezione extends BorderPane {
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra la data e l'ora attuale
	 */
	@FXML private Label dataOra; 
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule libere per l'attuale data e ora
	 */
	@FXML private Label aulelibere;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di aule prenotate per l'attuale data e ora
	 */
	@FXML private Label auleprenotate;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti libero per l'attuale data e ora
	 */
	@FXML private Label docentiliberi;
	/**
	 * [Riassunto] Bind {@link FXML} al {@link Label} che mostra il numero di docenti prenotati per l'attuale data e ora
	 */
	@FXML private Label docentiprenotati;
	/**
	 * [Tabella] Bind {@link FXML} al {@link TableView} dove sono listate le prenotazioni in corso
	 */
	@FXML private TableView<Prenotazione> table; 
	/**
	 * [Colonne Tabella] Bind {@link FXML} alle colonne della tabella.
	 */
	@FXML private TableColumn<Prenotazione, String> aula, attivita, docente, orario;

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
		UiUtility.colonna(aula, Prenotazione::getAulaCodice);
		UiUtility.colonna(attivita, Prenotazione::getDenominazione);
		UiUtility.colonna(docente, Prenotazione::getDocenteEmail);
		UiUtility.colonna(
			orario,
			p -> UiUtility.DATA.format(p.getInizio()) + " - " + UiUtility.DATA.format(p.getFine()));
		update();
	}

	/**
	 * Aggiorna i dati della sezione home.
	 */
	public void update() {
        dataOra.setText(UiUtility.DATA.format(LocalDateTime.now()));

        Archivio db = Archivio.gestioneArchivio;
        if (db == null) {
            aulelibere.setText("0");
            auleprenotate.setText("0");
            docentiliberi.setText("0");
            docentiprenotati.setText("0");
            table.getItems().clear();
            return;
        }

        int numAuleLibere = conta(db.getAuleLibere());
        int numAuleTotali = conta(db.getAule());
        int numDocentiLiberi = conta(db.getDocentiLiberi());
        int numDocentiTotali = conta(db.getDocente());

        aulelibere.setText(String.valueOf(numAuleLibere));
        auleprenotate.setText(String.valueOf(Math.max(0, numAuleTotali - numAuleLibere)));
        docentiliberi.setText(String.valueOf(numDocentiLiberi));
        docentiprenotati.setText(String.valueOf(Math.max(0, numDocentiTotali - numDocentiLiberi)));

        List<Prenotazione> attive = new ArrayList<>();
        Iterable<Prenotazione> inCorso = db.getPrenotazioniInCorso();
        if (inCorso != null) {
            for (Prenotazione p : inCorso) {
                attive.add(p);
            }
        }
        attive.sort(Comparator.comparing(Prenotazione::getFine)
                .thenComparing(Prenotazione::getAulaCodice, String.CASE_INSENSITIVE_ORDER));

        table.getItems().setAll(attive);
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