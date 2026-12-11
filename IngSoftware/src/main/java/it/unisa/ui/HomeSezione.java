package it.unisa.ui;

import it.unisa.db.Archivio;
import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;

import javafx.collections.FXCollections;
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
		setCenter(NavBar.load(this, "HomeSezione.fxml"));
		NavBar.colonna(aula, Prenotazione::getAulaCodice);
		NavBar.colonna(attivita, Prenotazione::getDenominazione);
		NavBar.colonna(docente, Prenotazione::getDocenteEmail);
		NavBar.colonna(
			orario,
			p -> NavBar.DATA.format(p.getInizio()) + " - " + NavBar.DATA.format(p.getFine()));
		update();
	}
	
	@FXML
	private void initialize() {
		
	}

	/**
	 * Aggiorna i dati della sezione home.
	 */
	public void update() {
		Archivio db = Archivio.gestioneArchivio;
		LocalDateTime now = LocalDateTime.now();

		Iterable<Aula> dbAuleLibere = db.getAuleLibere(now, now.plusSeconds(1));
		Iterable<Docente> dbDocentiLiberi = db.getDocentiLiberi(now, now.plusSeconds(1));
		int al = ((Collection<?>) dbAuleLibere).size();
		int dl = ((Collection<?>) dbDocentiLiberi).size();
		int ap = ((Collection<?>) db.getAule()).size() - al;
		int dp = ((Collection<?>) db.getDocente()).size() - dl;
		dataOra.setText(NavBar.DATA.format(now));
		aulelibere.setText("" + al);
		auleprenotate.setText("" + ap);
		docentiliberi.setText("" + dl);
		docentiprenotati.setText("" + dp);

		ArrayList<Prenotazione> active = new ArrayList<>();
		db.getPrenotazioni(now, now.plusSeconds(1)).forEach(active::add);
		table.setItems(FXCollections.observableArrayList(active));
	}
}