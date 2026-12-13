package it.unisa.ui;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.StringConverter;

/**
 * Classe di utility per l'interfaccia utente
 */
public class UiUtility {
    /**
     * Formattatore per le date e ore
     */
    public static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm");

    /**
     * Carica uno degli FXML esistenti collegando il relativo controller.
     * @param controller Il controller da collegare all'FXML.
     * @param nome Il nome del file FXML da caricare.
     * @return Il nodo radice del FXML caricato.
     * @throws IllegalStateException se si verifica un errore durante il caricamento
     */
    public static Parent load(Object controller, String nome) {
        FXMLLoader loader = new FXMLLoader(UiUtility.class.getResource("/fxml/" + nome));
        loader.setController(controller);
        try {
            return loader.load();
        } catch (IOException e) {
            throw new IllegalStateException("Errore nel caricamento di " + nome, e);
        }
    }


    /**
     * Crea una colonna per una {@link TableView} che mostra una stringa.
     * @param column La colonna da configurare.
     * @param valore La funzione che restituisce la stringa da mostrare.
     * @param <T> Il tipo di oggetto nella tabella.
     */
    public static <T> void colonna(TableColumn<T, String> column, Function<T, String> valore) {
        column.setCellValueFactory(c -> new ReadOnlyStringWrapper(valore.apply(c.getValue())));
    }

    /**
     * Crea una colonna per una {@link TableView} che mostra una data con ordinamento cronologico.
     * @param column La colonna da configurare.
     * @param valore La funzione che restituisce la data da mostrare.
     * @param <T> Il tipo di oggetto nella tabella.
     */
    public static <T> void colonnaData(TableColumn<T, LocalDateTime> column, Function<T, LocalDateTime> valore) {
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<LocalDateTime>(valore.apply(c.getValue())));
        column.setCellFactory(c -> new TableCell<T, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DATA.format(item));
            }
        });
    }

    /**
     * Crea una colonna per una {@link TableView} che mostra un menu di azioni.
     * @param column La colonna da configurare.
     * @param modifica La funzione da eseguire quando viene selezionata l'opzione "Modifica".
     * @param elimina La funzione da eseguire quando viene selezionata l'opzione "Elimina".
     * @param <T> Il tipo di oggetto nella tabella.
     */
    public static <T> void azioni(TableColumn<T, Void> column, Consumer<T> modifica, Consumer<T> elimina) {
        column.setSortable(false);
        column.setResizable(false);
        column.setMinWidth(70);
        column.setMaxWidth(70);
        column.setPrefWidth(70);

        column.setCellFactory(c -> new TableCell<T, Void>() {
            private final Button button = new Button("•••");
            private final MenuItem edit = new MenuItem("Modifica");
            private final MenuItem delete = new MenuItem("Elimina");
            private final ContextMenu menu = new ContextMenu(edit, delete);

            {
                setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
                menu.getStyleClass().add("action-menu");
                menu.setOnShowing(e -> {
                    if (menu.getScene() != null && menu.getScene().getRoot() != null) {
                        menu.getScene().getRoot().getStyleClass().add("action-popup");
                    }
                });
                edit.getStyleClass().add("action-first");
                delete.getStyleClass().add("action-last");
                button.getStyleClass().addAll("quiet", "action-button");
                button.setAccessibleText("Azioni per questa riga");

                button.setOnAction(e -> {
                    if (menu.isShowing()) {
                        menu.hide();
                    } else if (riga() != null) {
                        menu.show(button, Side.BOTTOM, 0, 0);
                    }
                });

                edit.setOnAction(e -> esegui(modifica));
                delete.setOnAction(e -> esegui(elimina));
            }

            private T riga() {
                int i = getIndex();
                return isEmpty() || i < 0 || i >= getTableView().getItems().size()
                    ? null
                    : getTableView().getItems().get(i);
            }

            private void esegui(Consumer<T> azione) {
                T item = riga();
                menu.hide();
                if (item != null && azione != null) {
                    azione.accept(item);
                }
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                menu.hide();
                setGraphic(empty ? null : button);
            }
        });
    }

    /**
     * Configura come una {@link ComboBox} visualizza i propri elementi.
     * @param combo La ComboBox da configurare.
     * @param etichetta La funzione che converte ogni elemento nella stringa da mostrare.
     * @param <T> Il tipo degli elementi nella ComboBox.
     */
    public static <T> void scelta(ComboBox<T> combo, Function<T, String> etichetta) {
        combo.setConverter(new StringConverter<T>() {
            @Override
            public String toString(T valore) {
                return valore == null ? "" : etichetta.apply(valore);
            }

            @Override
            public T fromString(String testo) {
                return null;
            }
        });
        arrotondaPopup(combo);
    }

    /**
     * Mantiene le celle visibili entro gli angoli arrotondati del popup.
     * @param combo La ComboBox da arrotondare.
     * @param <T> Il tipo degli elementi nella ComboBox.
     */
    public static <T> void arrotondaPopup(ComboBox<T> combo) {
        combo.setCellFactory(lista -> {
            arrotondaLista(lista);
            return new ListCell<T>() {
                @Override
                protected void updateItem(T valore, boolean vuota) {
                    super.updateItem(valore, vuota);
                    if (vuota || valore == null) {
                        setText(null);
                    } else if (combo.getConverter() != null) {
                        setText(combo.getConverter().toString(valore));
                    } else {
                        setText(valore.toString());
                    }
                }
            };
        });
    }

    /**
     * Arrotonda la lista delle celle del popup.
     * @param lista La lista da arrotondare.
     */
    private static void arrotondaLista(ListView<?> lista) {
        Node contenuto = lista.lookup(".virtual-flow");
        if (!(contenuto instanceof Region) || contenuto.getClip() != null) return;
        Region flusso = (Region) contenuto;
        Rectangle clip = new Rectangle();
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        clip.widthProperty().bind(flusso.widthProperty());
        clip.heightProperty().bind(flusso.heightProperty());
        flusso.setClip(clip);
    }

    /**
     * Mostra un pannello modale sovrapposto alla finestra principale.
     * 
     * @param chiamante   il nodo che richiede l'apertura del dialog
     * @param contenuto   il contenuto del dialog
     * @param onClose     callback chiamata quando il dialog viene chiuso
     * @param <T>         tipo del risultato
     */
    public static <T> void mostraDialog(Node chiamante, Parent contenuto, Consumer<T> onClose) {
        if (chiamante.getScene() == null) {
            Platform.runLater(() -> {
                if (chiamante.getScene() != null) {
                    mostraDialog(chiamante, contenuto, onClose);
                }
            });
            return;
        }
        if (!(chiamante.getScene().getRoot() instanceof StackPane)) {
            throw new IllegalStateException("La finestra deve avere uno StackPane come radice");
        }
        
        Scene scena = chiamante.getScene();
        StackPane livelli = (StackPane) scena.getRoot();
        Node precedente = livelli.getChildren().get(livelli.getChildren().size() - 1);
        boolean eraDisabilitato = precedente.isDisable();
        Node focus = scena.getFocusOwner();

        VBox pannello = new VBox(contenuto);
        pannello.getStyleClass().add("overlay-dialog");
        pannello.setMaxWidth(Region.USE_PREF_SIZE);
        pannello.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane centro = new StackPane(pannello);
        centro.setPadding(new Insets(24));

        ScrollPane scroll = new ScrollPane(centro);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("overlay-scroll");

        StackPane overlay = new StackPane(scroll);
        overlay.getStyleClass().add("modal-overlay");

        Consumer<T> chiudi = new Consumer<T>() {
            private boolean chiuso = false;

            @Override
            public void accept(T risultato) {
                int ultimo = livelli.getChildren().size() - 1;
                if (chiuso || ultimo < 1 || livelli.getChildren().get(ultimo) != overlay) return;
                chiuso = true;
                livelli.getChildren().remove(overlay);
                precedente.setDisable(eraDisabilitato);
                if (focus != null && focus.getScene() == scena && !focus.isDisabled()) {
                    focus.requestFocus();
                }
                if (onClose != null) {
                    onClose.accept(risultato);
                }
            }
        };

        overlay.getProperties().put("chiudi", chiudi);
        overlay.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                chiudi.accept(null);
                e.consume();
            }
        });

        precedente.setDisable(true);
        livelli.getChildren().add(overlay);
        Platform.runLater(() -> {
            if (overlay.getScene() != null) contenuto.requestFocus();
        });
    }

    /**
     * Chiude l'overlay corrente restituendo un risultato (oppure null se annullato).
     * 
     * @param pulsante il nodo che ha triggerato la chiusura
     * @param risultato il risultato da restituire al callback
     * @param <T> tipo del risultato
     */
    @SuppressWarnings("unchecked")
    public static <T> void chiudiDialog(Node pulsante, T risultato) {
        for (Node nodo = pulsante; nodo != null; nodo = nodo.getParent()) {
            Object handler = nodo.getProperties().get("chiudi");
            if (handler instanceof Consumer) {
                ((Consumer<T>) handler).accept(risultato);
                return;
            }
        }
    }

    /**
     * Mostra un messaggio modale in una finestra di dialogo.
     * 
     * @param chiamante il nodo che richiede l'apertura del dialog
     * @param titolo il titolo del messaggio
     * @param messaggio il testo del messaggio
     */
    public static void mostraMessaggio(Node chiamante, String titolo, String messaggio) {
        Label titoloLabel = new Label(titolo);
        titoloLabel.getStyleClass().add("dialog-title");

        Label testo = new Label(messaggio);
        testo.setWrapText(true);

        Button ok = new Button("OK");
        ok.getStyleClass().add("primary");
        ok.setOnAction(e -> chiudiDialog(ok, null));

        HBox barraAzioni = new HBox(ok);
        barraAzioni.setAlignment(Pos.CENTER_RIGHT);

        VBox contenuto = new VBox(16, titoloLabel, testo, barraAzioni);
        contenuto.getStyleClass().add("dialog-page");
        contenuto.setPadding(new Insets(22, 30, 28, 30));
        contenuto.setPrefWidth(480);

        mostraDialog(chiamante, contenuto, null);
    }
}