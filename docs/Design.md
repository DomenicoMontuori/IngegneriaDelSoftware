# Design

L'applicazione si compone in un'archittettura a due livelli: ui+controller e database. A descrizione del programma sono stati realizzati i diagrammi delle classi, i diagrammi di sequenza in uml e un mockup per l'interfaccia grafica in fxml. Inoltre è possibile accedere alla documentazione su doxygen attraverso githubPages.

## Diagrammi delle classi

![DiagrammaClassiUML](UMLclassi/diagrammaClassiUML/diagrammaClassiUML.png)

Il diagramma delle classi è stato realizza in UML usando l'applicazione StarUML. Essa fornisce una vista generale su l'intera applicazione, raggruppando le classi per i loro rispettivi package.

### it.unisa.database

Questo sub-package raggruppa le classi da implementare per interfacciarsi con le tabelle del database. Si struttrua in una classe `Archivio` che inizializza staticamente e rende a tutti accessibile globalmente una sua inizializzazione `gestioneArchivio`. L'inizializzazione della classe `Archivio` ha il compito di inizializzare le tre tabelle `aula`, `docente`, `prenotazione` chiamando le rispettive classi `AulaArchivio`, `DocenteArchivio` e `PrenotazioneArchivio`.

`Archivio` fa da maschera alle tre interfacce delle tabelle gestendo la logica applicativa legata al database. I metodi di questa classe si riassumono in due categorie: azioni e ottenimento. Le azioni ritornano un oggetto di tipo `boolean`: `true` per un azione eseguita con successo e ritorna `false` o lancia un eccezione al verificarsi di un errore che comporta una non modifica dei dati, nel primo caso trascurabile, nel secondo da gestire. I metodi di ottenimento ritornano invece una collezione di ciò per cui si fa richiesta.

`AulaArchivio`, `DocenteArchivio` e `PrenotazioneArchivio` implementano l'interfaccia `ArchivioSingolo` che fornisce uno scheletro generico dei metodi della classe.
`PrenotazioneArchivio` implementa anche i metodi per la gestione delle ricorrenze.

### it.unisa.models

Questo sub-package raggruppa le classi descrittive degli oggetti usati dall'applicazione: `Aula`, `Docente` e `Prenotazione`. Per ognuno di questi sono implementati i getter e setter dei vari attributi `privati`.
`Aula` si costituisce di un codice univoco di tipo `String` usata come `PRIMARY KEY` nella corrispettiva table del database. Possiede un campo `nome` (`String`), edificio (`String`), piano (`int`), capienza (`int`). I campi `String` di `Aula` devono essere non vuoti spazi esclusi. I campi `int` devono essere inizializzati. In particolare a `capienza` va attribuito un valore strettamente maggiore di zero.

`Docente` si costituisce di una email univoca di tipo `String` usata come `PRIMARY KEY` nella corrispettiva table del database. Possiede una campo `nome` (`String`) e `cognome` (`String`). I campi `String` di `Docente` devono essere non vuoti spazi esclusi.

`Prenotazione` si costituisce di un id di tipo `int` usato come `AUTOINCREMENT PRIMARY KEY` nella corrispettiva table del database. Possiede un campo `aulaCodice` (`String`) associato al campo codice di un `Aula` presente in archivio e `docenteEmail` (`String`) associato al campo email di `Docente` presente in archivio. Possiede un campo `denominazione` (`String`) e tipo (`String`). Possiede una specifica sull'intervallo di tempo coperto dalla prenotazione racchiuso dagli estremi `inizio` (`LocalDateTime`) e `fine` (`LocalDateTime`). Eventualmente si tratti di una prenotazione ricorrente possiede anche i campi `fineRicorrenza` (`LocalDateTime`) e `idRicorrenza` (`int`). I campi di tipo `String` devono essere non vuoti spazi esclusi. I campi `LocalDateTime` sono sempre considerati date incluse. Qualora la prenotazione non fosse ricorrente, i campi `fineRicorrenza` e `idRicorrenza` sono impostati a `null`.

### it.unisa.exception

Questo sub-package si occupa di gestire la definizione delle eccezioni che l'applicazione dovrà lanciare in caso di errore. `NotificaEccezione` è la classe più generale dalla quale viene esteso `ErroreEccezione`.

### it.unisa.ui

Questo sub-package si occupa dell'implementazione delle classi di JavaFx in particolare si articola nelle View principali (`HomeSezione`, `NavBar`, `AulaSezione`, `DocenteSezione`,`PrenotazioneSezione`), nel sub-package it.unisa.ui.dialogs (`dialogAula`,`dialogAuleDisponibili`,`dialogConfermaEliminazione`, `dialogConfermaElPrenotazioni`, `dialogDocente`,`dialogPrenotazione`) e nel sub-package it.unisa.ui.components (`TimePicker`,`DateTimePicker`)

<!-- img NavBar -->

La view NavBar è rappresentante del menù rapido di navigazione posto sul lato sinistro dell'interfaccia. Sarà affiancato dalle altre 4 sezioni e permetterà di muoversi tra di loro attraverso i suoi pulsanti, inoltre permette di cambiare aspetto all'applicazione.

<!-- img homesezione -->

La view HomeSezione è una view riassuntiva dello stato attuale delle prenotazioni, mostra il numero di aule libere e prenotate, il numero di docenti liberi e con prenotazioni e un sommario delle prenotazioni in corso.

<!-- img AulaSezione -->

La view AulaSezione mostra la lista delle aule presenti nel database e permette l'inserimento di una nuova o la modifica o l'eliminazione di una esistente.
L'inserimento e la modifica sono gestiti tramite il dialog `dialogAula`. L'eliminazione tramite un `dialogConfermaEliminazione` che ha il compito, qualora presenti, di segnalare eventuali prenotazioni associate all'aula da eliminare.

<!-- img DocenteSezione -->

La view DocenteSezione mostra la lista dei docenti presenti nel database e permette l'inserimento di un nuovo o la modifica o l'eliminazione di uno esistente.
L'inserimento e la modifica sono gestiti tramite il dialog `dialogDocente`. L'eliminazione tramite un `dialogConfermaEliminazione` che ha il compito, qualora presenti, di segnalare eventuali prenotazioni associate al docente da eliminare.

<!-- img PrenotazioneSezione -->

La view PrenotazioneSezione mostra la lista delle aule presenti nel database e permette l'inserimento di una nuova o la modifica o l'eliminazione di una esistente.
L'inserimento e la modifica avvengono tramite un `dialogPrenotazione`. Questa sezione fa uso anche del `dialogAuleDisponibili` che permette di cercare aule disponibili.L'eliminazione tramite un `dialogConfermaElPrenotazioni` che ha il compito di far scegliere all'operatore se eliminare una singola occorrenza o l'intera serie mostrando chiaramente quali occorrenze saranno eliminate.

#### it.unisa.ui.components

L'interfaccia in generale utilizza i componenti `TimePicker` e `DateTimePicker`. `TimePicker` si compone di due `TextField` validati per accettare solo numeri che formino correttamente un'orario. `DateTimePicker` si compone di un `DatePicker` (classe di JavaFx) e un `TimePicker`.

## Diagramma Sequenziale

I diagrammi Sequenziali sono stati realizzati utilizzando l'applicazione web PlantUML. Si possono raggruppare in base alle loro azioni in `Inizializzazione`,`Inserimento`, `Modifica`, `Eliminazione`

### Inizializzazione

#### Archivio

<!-- DiagrammaSequanzaInizializzaArchivio.PNG -->

Il diagramma descrive il processo per l'inizializzazione della classe Archivio e dunque delle tabelle del database. All'avvio dell'applicazione questa inizializza un'istanza statica globale per consertire l'accesso a tutti i metodi dell'applicazione. Il database SqlLite è inizializzato nella cartella della jar se esistente o altrimenti in `target/classes` se eseguito con un `IDE`. In caso di fallimento nel cercare di ottenere un determinato percorso, l'applicazione ripiega sull'opzione di default `WORKING_DIRECTORY`.

Si procede con l'aprire una connessione che verrà passata alle tre istanze singole nell'ordine di `AulaArchivio`, `DocenteArchivio`, `PrenotazioneArchivio`.
È necessario che `AulaArchivio` e `DocenteArchivio`.

### Inserimento

<!-- DiagrammaAulaInsert.png -->

Il diagramma descrive il processo per l'inserimento di una nuova aula. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta dell'aula corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

<!-- DiagrammaDocenteInsert  -->

Il diagramma descrive il processo per l'inserimento di un nuovo docente. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta del docente corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

<!-- DiagrammaPrenotazioneInsert  -->

Il diagramma descrive il processo per l'inserimento di una nuova prenotazione. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta della prenotazione corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

### Modifica

<!-- DiagrammaAulaModifica -->

Il diagramma descrive il processo per la modifica di una aula memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

<!-- DiagrammaDocenteModifica -->

Il diagramma descrive il processo per la modifica di un docente memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

<!-- DiagrammaPrenotazioneModifica -->

Il diagramma descrive il processo per la modifica di una prenotazione memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

### Eliminazione

<!-- DiagrammaAulaDelete -->

Il diagramma descrive il processo per l'eliminazione di una aula memorizzata nella rispettiva tabella del database. L'applicazione mostra un messaggio di conferma che avvisa l'operatore di eventuali prenotazioni associate. In caso di conferma sono eliminate anche quest'ultime.

<!-- DiagrammaDocenteDelete -->

Il diagramma descrive il processo per l'eliminazione di un docente memorizzata nella rispettiva tabella del database. L'applicazione mostra un messaggio di conferma che avvisa l'operatore di eventuali prenotazioni associate. In caso di conferma sono eliminate anche quest'ultime.

<!-- DiagrammaPrenotazioneDelete -->

Il diagramma descrive il processo per l'eliminazione di una prenotazione memorizzata nella rispettiva tabella del database. L'applicazione mostra quali sono le prenotazioni da eliminare e se eventualmente eliminare tutte le occorrenze o la singola prenotazione.
