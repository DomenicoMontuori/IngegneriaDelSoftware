package it.unisa.ui.dialogs;

import java.util.List;

import it.unisa.models.Aula;
import it.unisa.models.Docente;
import it.unisa.models.Prenotazione;
import it.unisa.ui.UiUtility;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

public class DialogConfermaEliminazione extends VBox {

    @FXML private Label titoloConferma;
    @FXML private Label testoConferma;
    @FXML private Label titoloElementi;
    @FXML private ListView<Prenotazione> listaElementi;
    @FXML private Label avvisoConferma;
    @FXML private Button btnAnnulla;
    @FXML private Button btnConferma;

    private final List<Prenotazione> prenotazioni;
    private final String titoloPersonalizzato;
    private final String testoPersonalizzato;
    private final String avvisoPersonalizzato;

    /**
     * Costruttore per confermare l'eliminazione di un'Aula (con eventuali prenotazioni associate).
     */
    public DialogConfermaEliminazione(Aula aula, List<Prenotazione> prenotazioni) {
        this(
            prenotazioni,
            "Conferma eliminazione aula",
            (prenotazioni == null || prenotazioni.isEmpty())
                ? "Vuoi davvero eliminare l'aula " + aula.getCodice() + " (" + aula.getNome() + ")?"
                : "Eliminando l'aula " + aula.getCodice() + " verranno eliminate anche le seguenti prenotazioni associate:",
            "L'operazione non può essere annullata."
        );
    }

    /**
     * Costruttore per confermare l'eliminazione di un Docente (con eventuali prenotazioni associate).
     */
    public DialogConfermaEliminazione(Docente docente, List<Prenotazione> prenotazioni) {
        this(
            prenotazioni,
            "Conferma eliminazione docente",
            (prenotazioni == null || prenotazioni.isEmpty())
                ? "Vuoi davvero eliminare il docente " + docente.getNome() + " " + docente.getCognome() + "?"
                : "Eliminando il docente " + docente.getNome() + " " + docente.getCognome() + " verranno eliminate anche le seguenti prenotazioni associate:",
            "L'operazione non può essere annullata."
        );
    }

    /**
     * Costruttore generico per lista di prenotazioni (es. eliminazione serie ricorrente).
     */
    public DialogConfermaEliminazione(List<Prenotazione> prenotazioni) {
        this(
            prenotazioni,
            "Conferma eliminazione",
            "Verranno eliminate anche le seguenti prenotazioni:",
            "L'operazione non può essere annullata."
        );
    }

    /**
     * Costruttore completo con testi personalizzabili.
     */
    public DialogConfermaEliminazione(List<Prenotazione> prenotazioni, String titolo, String testo, String avviso) {
        this.prenotazioni = prenotazioni;
        this.titoloPersonalizzato = titolo;
        this.testoPersonalizzato = testo;
        this.avvisoPersonalizzato = avviso;
        this.getChildren().add(UiUtility.load(this, "dialogConfermaEliminazione.fxml"));
    }

    @FXML
    private void initialize() {
        if (titoloPersonalizzato != null) {
            titoloConferma.setText(titoloPersonalizzato);
        }
        if (testoPersonalizzato != null) {
            testoConferma.setText(testoPersonalizzato);
        }
        if (avvisoPersonalizzato != null) {
            avvisoConferma.setText(avvisoPersonalizzato);
        }

        listaElementi.setCellFactory(lv -> new ListCell<Prenotazione>() {
            @Override
            protected void updateItem(Prenotazione p, boolean empty) {
                super.updateItem(p, empty);
                if (empty || p == null) {
                    setText(null);
                } else {
                    String inizio = UiUtility.DATA.format(p.getInizio());
                    String fine = UiUtility.DATA.format(p.getFine());
                    setText(p.getDenominazione() + " (" + p.getTipo() + ") — Aula: "
                            + p.getAulaCodice() + " | Docente: " + p.getDocenteEmail()
                            + " [" + inizio + " - " + fine + "]");
                }
            }
        });

        boolean ciSonoPrenotazioni = (prenotazioni != null && !prenotazioni.isEmpty());
        titoloElementi.setVisible(ciSonoPrenotazioni);
        titoloElementi.setManaged(ciSonoPrenotazioni);
        listaElementi.setVisible(ciSonoPrenotazioni);
        listaElementi.setManaged(ciSonoPrenotazioni);

        if (ciSonoPrenotazioni) {
            listaElementi.setItems(FXCollections.observableArrayList(prenotazioni));
            titoloElementi.setText("Prenotazioni coinvolte (" + prenotazioni.size() + ")");
        } else {
            setPrefHeight(240.0);
        }

        btnAnnulla.setOnAction(e -> UiUtility.chiudiDialog(btnAnnulla, false));
        btnConferma.setOnAction(e -> UiUtility.chiudiDialog(btnConferma, true));
    }
}