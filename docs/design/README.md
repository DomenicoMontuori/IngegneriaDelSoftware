# JavaFX UI

Interfacce grafiche per un'applicazione desktop di gestione di **aule**, **docenti** e **prenotazioni**, sviluppate in **FXML** e personalizzate tramite **JavaFX CSS** con supporto nativo per tema chiaro e tema scuro.

## Indice

- [Struttura delle risorse](#struttura-delle-risorse)
- [Architettura delle View principali](#architettura-delle-view-principali)
- [Finestre di dialogo modali](#finestre-di-dialogo-modali)
- [Gestione della colonna Azioni](#gestione-della-colonna-azioni)
- [Fogli di stile e theming](#fogli-di-stile-e-theming)
- [Responsabilità del Controller e Business Logic](#responsabilità-del-controller-e-business-logic)

---

## Struttura delle risorse

```text
resources/
├── css/
│   ├── base.css
│   ├── chiaro.css
│   └── scuro.css
└── fxml/
    ├── Main.fxml
    ├── Home.fxml
    ├── Aule.fxml
    ├── Docenti.fxml
    ├── Prenotazioni.fxml
    ├── Disponibilita.fxml
    ├── DialogAula.fxml
    ├── DialogDocente.fxml
    ├── DialogPrenotazione.fxml
    ├── DialogConferma.fxml
    └── DialogEliminaPrenotazione.fxml
```

I file **FXML** definiscono la gerarchia dei nodi (*Scene Graph*) e i controlli UI, mentre i fogli **CSS** ne regolano lo stile visivo. `Main.fxml` funge da *shell* applicativa: la sidebar gestisce la navigazione laterale, mentre il contenitore `areaContenuto` ospita dinamicamente le sotto-viste.

---

## Architettura delle View principali

### Main - Shell di navigazione

**File:** [`fxml/Main.fxml`](https://www.google.com/search?q=fxml/Main.fxml) · **Root Node:** `BorderPane`

Contiene i controlli di navigazione `btnHome`, `btnAule`, `btnDocenti` e `btnPrenotazioni`, il selettore del tema `comboTema` (`ComboBox`) e il contenitore dinamico `areaContenuto` (`StackPane`).

Il caricamento delle sotto-viste tramite `FXMLLoader`, l'aggiornamento dello stato attivo nella sidebar e lo switch dei fogli di stile sulla `Scene` devono essere gestiti nel relativo Controller Java.

### Home - Dashboard e panoramica

**File:** [`fxml/Home.fxml`](https://www.google.com/search?q=fxml/Home.fxml) · **Root Node:** `ScrollPane`

| Componente / Funzione | `fx:id` | Tipo controllo |
| --- | --- | --- |
| Data e ora correnti | `lblDataOra` | `Label` |
| Contatori stato aule | `lblAuleLibere`, `lblAuleOccupate` | `Label` |
| Contatori stato docenti | `lblDocentiLiberi`, `lblDocentiOccupati` | `Label` |
| Tabella attività in corso | `tabellaInCorso` | `TableView` |
| Colonne tabella | `colInCorsoAula`, `colInCorsoAttivita`, `colInCorsoDocente`, `colInCorsoOrario` | `TableColumn` |

> **Nota:** I valori `10`, `10` e `—` presenti nel markup FXML sono semplici *placeholder* di anteprima da sovrascrivere a runtime.

### Aule - Anagrafica e ricerca

**File:** [`fxml/Aule.fxml`](https://www.google.com/search?q=fxml/Aule.fxml) · **Root Node:** `VBox`

Supporta il filtraggio per codice, nome, capienza minima, edificio e piano, oltre alla visualizzazione tabellare delle aule registrate.

| Componente / Funzione | `fx:id` | Tipo controllo |
| --- | --- | --- |
| Campi di filtro | `txtCodiceAula`, `txtNomeAula`, `txtCapienzaMinima`, `txtEdificio`, `txtPiano` | `TextField` |
| Comandi di ricerca | `btnCercaAule`, `btnTutteAule` | `Button` |
| Creazione e contatore | `btnNuovaAula`, `lblConteggioAule` | `Button`, `Label` |
| Tabella aule | `tabellaAule` | `TableView` |
| Colonne tabella | `colCodiceAula`, `colNomeAula`, `colEdificioAula`, `colPianoAula`, `colCapienzaAula`, `colAzioniAula` | `TableColumn` |

### Docenti - Anagrafica e ricerca

**File:** [`fxml/Docenti.fxml`](https://www.google.com/search?q=fxml/Docenti.fxml) · **Root Node:** `VBox`

Supporta il filtraggio per cognome, nome ed email e la visualizzazione dell'anagrafica docenti.

| Componente / Funzione | `fx:id` | Tipo controllo |
| --- | --- | --- |
| Campi di filtro | `txtCognomeDocente`, `txtNomeDocente`, `txtEmailDocente` | `TextField` |
| Comandi di ricerca | `btnCercaDocenti`, `btnTuttiDocenti` | `Button` |
| Creazione docente | `btnNuovoDocente` | `Button` |
| Tabella docenti | `tabellaDocenti` | `TableView` |
| Colonne tabella | `colCognomeDocente`, `colNomeDocente`, `colEmailDocente`, `colAzioniDocente` | `TableColumn` |

> **Nota:** La UI indica l'ordinamento per cognome e nome; l'ordinamento effettivo va gestito tramite `Comparator` o `SortedList` nel Controller/Model.

### Prenotazioni - Pianificazione

**File:** [`fxml/Prenotazioni.fxml`](https://www.google.com/search?q=fxml/Prenotazioni.fxml) · **Root Node:** `VBox`

| Componente / Funzione | `fx:id` | Tipo controllo |
| --- | --- | --- |
| Filtri di ricerca | `filtroAula`, `filtroDocente`, `txtAttivita` | `ComboBox` / `TextField` |
| Comandi di filtro | `btnFiltraPrenotazioni`, `btnAzzeraFiltri` | `Button` |
| Azioni principali | `btnDisponibilita`, `btnNuovaPrenotazione` | `Button` |
| Tabella prenotazioni | `tabellaPrenotazioni` | `TableView` |
| Colonne tabella | `colInizio`, `colFine`, `colAulaPrenotazione`, `colDocentePrenotazione`, `colTipoAttivita`, `colDenominazione`, `colRicorrenza`, `colAzioniPrenotazione` | `TableColumn` |

> **Nota:** L'interfaccia prevede l'ordinamento cronologico per data e ora di inizio; il filtraggio (`FilteredList`) e l'ordinamento (`SortedList`) devono essere implementati lato Java.

### Disponibilità - Ricerca aule libere

**File:** [`fxml/Disponibilita.fxml`](https://www.google.com/search?q=fxml/Disponibilita.fxml) · **Root Node:** `VBox`

Permette di interrogare la disponibilità delle aule in un intervallo temporale specificato, con filtro opzionale sulla capienza minima.

| Componente / Funzione | `fx:id` | Tipo controllo |
| --- | --- | --- |
| Selezione date | `dataInizio`, `dataFine` | `DatePicker` |
| Selezione fascia oraria | `oreInizio`, `minutiInizio`, `oreFine`, `minutiFine` | `ComboBox` / `Spinner` |
| Capienza e avvio ricerca | `capienzaMinima`, `btnCerca` | `TextField`, `Button` |
| Tabella risultati | `tabellaDisponibili`, `colCodice`, `colNome`, `colEdificio`, `colCapienza` | `TableView`, `TableColumn` |
| Feedback utente | `messaggioDisponibilita` | `Label` |

La vista non include pulsanti di conferma o chiusura: il listener sulla selezione della riga (`SelectionModel`) e il passaggio dell'aula selezionata al dialog di prenotazione devono essere gestiti nel codice Java.

---

## Finestre di dialogo modali

I campi contrassegnati con `*` indicano i vincoli di obbligatorietà a livello di UI. La validazione sintattica e semantica degli input deve essere eseguita dai rispettivi Controller prima del salvataggio.

### Dialog Aula

**File:** [`fxml/DialogAula.fxml`](https://www.google.com/search?q=fxml/DialogAula.fxml)

* **Intestazione:** `titoloDialogAula`
* **Campi input:** `campoCodice`, `campoNome`, `campoEdificio`, `campoPiano`, `campoCapienza`
* **Feedback validazione:** `messaggioAula`
* **Pulsanti azione:** `btnAnnulla`, `btnSalva`

### Dialog Docente

**File:** [`fxml/DialogDocente.fxml`](https://www.google.com/search?q=fxml/DialogDocente.fxml)

* **Intestazione:** `titoloDialogDocente`
* **Campi input:** `campoNome`, `campoCognome`, `campoEmail`
* **Feedback validazione:** `messaggioDocente`
* **Pulsanti azione:** `btnAnnulla`, `btnSalva`

### Dialog Prenotazione

**File:** [`fxml/DialogPrenotazione.fxml`](https://www.google.com/search?q=fxml/DialogPrenotazione.fxml)

| Sezione | `fx:id` |
| --- | --- |
| Intestazione | `titoloDialogPrenotazione` |
| Intervallo temporale | `dataInizio`, `oreInizio`, `minutiInizio`, `dataFine`, `oreFine`, `minutiFine` |
| Risorse associate | `sceltaAula`, `btnCercaDisponibili`, `sceltaDocente` |
| Dettagli attività | `tipoAttivita`, `denominazione` |
| Gestione ricorrenza | `checkRicorrente`, `termineRicorrenza` |
| Feedback e azioni | `messaggioPrenotazione`, `btnAnnulla`, `btnSalva` |

L'interfaccia prevede la ricorrenza settimanale fino alla data `termineRicorrenza` (inclusa). Il controllo `termineRicorrenza` è disabilitato di default (`disable="true"`): il binding con `checkRicorrente.selectedProperty()`, la generazione delle occorrenze e la verifica dei conflitti devono essere implementati nel Controller/Service.

### Dialog Conferma

**File:** [`fxml/DialogConferma.fxml`](https://www.google.com/search?q=fxml/DialogConferma.fxml)

Dialogo riutilizzabile composto da intestazione e messaggio (`titoloConferma`, `testoConferma`), riepilogo degli elementi impattati (`titoloElementi`, `listaElementi` di tipo `ListView`), etichetta di avviso (`avvisoConferma`) e pulsanti `btnAnnulla` e `btnConferma`.

### Dialog Eliminazione Prenotazione

**File:** [`fxml/DialogEliminaPrenotazione.fxml`](https://www.google.com/search?q=fxml/DialogEliminaPrenotazione.fxml)

Include i `RadioButton` `radioSingola` (selezionato di default) e `radioSerie` associati al `ToggleGroup` `gruppoEliminazione`, la `ListView` `listaOccorrenze` e i pulsanti `btnAnnulla` e `btnConferma`. Il popolamento della lista e l'esecuzione dell'eliminazione singola o a cascata sulla serie sono demandati al codice Java.

---

## Gestione della colonna Azioni

Le `TableView` di Aule, Docenti e Prenotazioni definiscono rispettivamente le colonne `colAzioniAula`, `colAzioniDocente` e `colAzioniPrenotazione`. I file FXML dichiarano **esclusivamente** la `TableColumn`, senza istanziare controlli interni.

Presenta un pulsante contestuale (`MenuButton` / `Button`) con `ContextMenu` per le azioni *Modifica* ed *Elimina*, che è necessario implementare in Java per associare gli event handler all'item della riga corrente (`getTableView().getItems().get(getIndex())`).

---

## Fogli di stile e theming

| File | Responsabilità |
| --- | --- |
| [`css/base.css`](https://www.google.com/search?q=css/base.css) | Regole strutturali di layout, tipografia, spaziature e stili base dei controlli JavaFX. |
| [`css/chiaro.css`](https://www.google.com/search?q=css/chiaro.css) | Definizione dei *looked-up colors* per il tema chiaro (*Light Mode*). |
| [`css/scuro.css`](https://www.google.com/search?q=css/scuro.css) | Definizione dei *looked-up colors* per il tema scuro (*Dark Mode*). |

Caricare sempre **`base.css` seguito da un solo foglio tema** nella lista `scene.getStylesheets()` (ordine obbligatorio: `base.css` → tema). I fogli tema valorizzano variabili CSS JavaFX (*looked-up colors*) come `-app-bg`, `-surface-bg`, `-accent` e `-danger-bg`.

**Style class principali disponibili:** `page`, `sidebar`, `surface-card`, `stat-card`, `dialog-page`, `page-title`, `section-title`, `primary`, `quiet`, `danger`, `nav-button`, `nav-active`. L'aggiunta/rimozione dinamica della classe `nav-active` tramite `getStyleClass()` è a carico del Controller.

---

## Responsabilità del Controller e Business Logic

Per completare l'integrazione applicativa lato Java è necessario implementare:

1. **Navigazione e stato UI:** Caricamento dinamico delle viste in `areaContenuto`, gestione della classe CSS `nav-active` sulla sidebar e switch dei fogli di stile per il cambio tema.
2. **Data Binding e tabelle:** Popolamento delle `TableView` tramite `ObservableList`, configurazione delle `PropertyValueFactory` (o lambda `cellValueFactory`), filtraggio con `FilteredList`, ordinamento con `SortedList` e aggiornamento dei contatori.
3. **Azioni contestuali e dialoghi:** Configurazione delle `cellFactory` per le colonne azioni, apertura degli `Stage` modali e precompilazione dei form in modalità modifica.
4. **Validazione e feedback:** Controllo dei campi obbligatori e dei formati (es. email, capienza positiva, coerenza intervalli data/ora) con attivazione delle etichette di errore.
5. **Ricerca disponibilità:** Interrogazione delle aule libere nella fascia selezionata e trasferimento dell'aula scelta verso `DialogPrenotazione`.
6. **Gestione prenotazioni e ricorrenze:** Rilevamento dei conflitti temporali (su aula e docente), generazione delle occorrenze settimanali ricorrenti e supporto all'eliminazione della singola occorrenza o dell'intera serie.
7. **Persistenza:** Implementazione dello strato di salvataggio/caricamento dati (l'indicazione *«Archivio locale»* nella sidebar è puramente grafica e non include logica di I/O).