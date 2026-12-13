# Design

L'applicazione si compone in un'archittettura a due livelli: ui+controller e database. A descrizione del programma sono stati realizzati i diagrammi delle classi, i diagrammi di sequenza in uml e un mockup per l'interfaccia grafica in fxml. Inoltre è possibile accedere alla documentazione su doxygen attraverso githubPages.

## Diagrammi delle classi

![DiagrammaClassiUML](diagrammaClassi/DiagrammaDelleClassi_Full.png)
![DiagrammaClassiUML](diagrammaClassi/DiagrammaDelleClassi_Min.png)

Il diagramma delle classi è stato realizza in UML usando in un primo momento l'applicazione StarUML, poi convertendolo in puml. Essa fornisce una vista generale sull'intera applicazione, raggruppando le classi per i loro rispettivi package.

### it.unisa.db

Questo sub-package raggruppa le classi da implementare per interfacciarsi con le tabelle del database. Si struttrua in una classe `Archivio` che inizializza staticamente e rende a tutti accessibile globalmente una sua inizializzazione `gestioneArchivio`. L'inizializzazione della classe `Archivio` ha il compito di inizializzare le tre tabelle `Aula`, `Docente`, `Prenotazione` chiamando le rispettive classi `AulaArchivio`, `DocenteArchivio` e `PrenotazioneArchivio`.

`Archivio` fa da maschera alle tre interfacce delle tabelle gestendo la logica applicativa legata al database.
I metodi ritornano un oggetto, rispettivamente di tipo `Aula`,`Docente` e `Prenotazione`, per gli inserimenti, le modifiche, e gli ottenimenti ritornano il corrispettivo oggetto così come è salvato in memoria dopo l'esecuzione del metodo e invece per l'eliminazione ritorna l'oggetto com'era salvato in memoria prima dell'esecuzione del metodo. Ogni metodo lancia un eccezione al verificarsi di un errore che comporta una non modifica dei dati, eventualmente trascurabile o da gestire. Alcuni metodi di ottenimento ritornano una collezione degli elementi su cui si è fatta richiesta di operare.

`AulaArchivio`, `DocenteArchivio` e `PrenotazioneArchivio` implementano l'interfaccia `ArchivioSingolo` che fornisce uno scheletro generico dei metodi della classe.
`PrenotazioneArchivio` implementa anche i metodi per la gestione delle ricorrenze.

### it.unisa.models

Questo sub-package raggruppa le classi descrittive degli oggetti usati dall'applicazione: `Aula`, `Docente` e `Prenotazione`. Per ognuno di questi sono implementati i getter e setter dei vari attributi `privati`.
`Aula` si costituisce di un codice univoco di tipo `String` usata come `PRIMARY KEY` nella corrispettiva table del database. Possiede un campo `nome` (`String`), edificio (`String`), piano (`int`), capienza (`int`). I campi `String` di `Aula` devono essere non vuoti spazi esclusi. I campi `int` devono essere inizializzati. In particolare a `capienza` va attribuito un valore strettamente maggiore di zero.

`Docente` si costituisce di una email univoca di tipo `String` usata come `PRIMARY KEY` nella corrispettiva table del database. Possiede una campo `nome` (`String`) e `cognome` (`String`). I campi `String` di `Docente` devono essere non vuoti spazi esclusi.

`Prenotazione` si costituisce di un id di tipo `Integer` usato come `AUTOINCREMENT PRIMARY KEY` nella corrispettiva table del database. Possiede un campo `aulaCodice` (`String`) associato al campo codice di un `Aula` presente in archivio e `docenteEmail` (`String`) associato al campo email di `Docente` presente in archivio. Possiede un campo `denominazione` (`String`) e tipo (`String`). Possiede una specifica sull'intervallo di tempo coperto dalla prenotazione racchiuso dagli estremi `inizio` (`LocalDateTime`) e `fine` (`LocalDateTime`). Eventualmente si tratti di una prenotazione ricorrente possiede anche i campi `fineRicorrenza` (`LocalDateTime`) e `idRicorrenza` (`Integer`). I campi di tipo `String` devono essere non vuoti spazi esclusi. I campi `LocalDateTime` sono sempre considerati date incluse. Qualora la prenotazione non fosse ricorrente, i campi `fineRicorrenza` e `idRicorrenza` sono impostati a `null`.

La scelta di usare `Integer` e non `int` per `Prenotazione` è data dal fatto che è necessario per una `Prenotazione` non ancora inserita nell'archivio possedere `idPrenotazione` `null` e per una `Prenotazione` singola (dunque non ricorrente), possedere `idRicorrenza` `null`.

### it.unisa.exception

Questo sub-package si occupa di gestire la definizione delle eccezioni che l'applicazione dovrà lanciare in caso di errore. `ErroreEccezione` è la classe più generale dalla quale viene estesa `ConflictsEccezione` che possiede un campo per passare un eventuale `Set<Integer>` come parametro, usata come lista dei conflitti avvenuti.

### it.unisa.ui

Questo sub-package si occupa dell'implementazione delle classi di JavaFx in particolare si articola nelle View principali (`NavBar`, `HomeSezione`, `AulaSezione`, `DocenteSezione`,`PrenotazioneSezione`), nel sub-package it.unisa.ui.dialogs (`dialogAula`,`dialogAuleDisponibili`,`dialogConfermaEliminazione`, `dialogConfermaElPrenotazioni`, `dialogDocente`,`dialogPrenotazione`) e nel sub-package it.unisa.ui.components (`TimePicker`,`DateTimePicker`)

L'ui utilizza un ulteriore classe denominata `UiUtility` che fornisce i metodi di supporto alle sue varie classi.

#### NavBar

![NavBar ~ Tema chiaro](./design/screen/light/NavBar.png)
![NavBar ~ Tema scuro](./design/screen/dark/NavBar.png)

La view NavBar è rappresentante del menù rapido di navigazione posto sul lato sinistro dell'interfaccia. Sarà affiancato dalle altre 4 sezioni e permetterà di muoversi tra di loro attraverso i suoi pulsanti, inoltre permette di cambiare aspetto all'applicazione.

#### Home

![Home ~ Tema chiaro](./design/screen/light/HomeSezione.png)
![Home ~ Tema scuro](./design/screen/dark/HomeSezione.png)

La view HomeSezione è una view riassuntiva dello stato attuale delle prenotazioni, mostra il numero di aule libere e prenotate, il numero di docenti liberi e con prenotazioni e un sommario delle prenotazioni in corso.

#### Aula

![Aula ~ Tema chiaro](./design/screen/light/AulaSezione.png)
![Aula ~ Tema scuro](./design/screen/dark/AulaSezione.png)

La view AulaSezione mostra la lista delle aule presenti nel database e permette l'inserimento di una nuova o la modifica o l'eliminazione di una esistente.

L'inserimento e la modifica sono gestiti tramite il dialog `dialogAula`.

![dialogAula ~ Tema chiaro](./design/screen/light/DialogAula.png)
![dialogAula ~ Tema scuro](./design/screen/dark/DialogAula.png)

L'eliminazione tramite un `dialogConfermaEliminazione` che ha il compito, qualora presenti, di segnalare eventuali prenotazioni associate all'aula da eliminare.

![dialog Conferma Eliminazione ~ Tema chiaro](./design/screen/light/DialogConfermaEliminazione.png)
![dialog Conferma Eliminazione ~ Tema scuro](./design/screen/dark/DialogConfermaEliminazione.png)

### Docente

![Docente ~ Tema chiaro](./design/screen/light/DocenteSezione.png)
![Docente ~ Tema scuro](./design/screen/dark/DocenteSezione.png)

La view DocenteSezione mostra la lista dei docenti presenti nel database e permette l'inserimento di un nuovo o la modifica o l'eliminazione di uno esistente.

L'inserimento e la modifica sono gestiti tramite il dialog `dialogDocente`. L'eliminazione tramite un `dialogConfermaEliminazione` che ha il compito, qualora presenti, di segnalare eventuali prenotazioni associate al docente da eliminare.

![dialogDocente ~ Tema chiaro](./design/screen/light/DialogDocente.png)
![dialogDocente ~ Tema scuro](./design/screen/dark/DialogDocente.png)

### Prenotazione

![Prenotazione ~ Tema chiaro](./design/screen/light/PrenotazioneSezione.png)
![Prenotazione ~ Tema scuro](./design/screen/dark/PrenotazioneSezione.png)

La view PrenotazioneSezione mostra la lista delle aule presenti nel database e permette l'inserimento di una nuova o la modifica o l'eliminazione di una esistente.

L'inserimento e la modifica avvengono tramite un `dialogPrenotazione`.

![dialog Prenotazione ~ Tema chiaro](./design/screen/light/DialogPrenotazione.png)
![dialog Prenotazione ~ Tema scuro](./design/screen/dark/DialogPrenotazione.png)

Questa sezione fa uso anche del `dialogAuleDisponibili` che permette di cercare aule disponibili.

![dialog Aule Disponibili ~ Tema chiaro](./design/screen/light/DialogAuleDisponibili.png)
![dialog Aule Disponibili ~ Tema scuro](./design/screen/dark/DialogAuleDisponibili.png)

L'eliminazione tramite un `dialogConfermaElPrenotazioni` che ha il compito di far scegliere all'operatore se eliminare una singola occorrenza o l'intera serie mostrando chiaramente quali occorrenze saranno eliminate.

![dialog Conferma Elimina Prenotazione ~ Tema chiaro](./design/screen/light/DialogConfermaElPrenotazioni.png)
![dialog Conferma Elimina Prenotazione ~ Tema scuro](./design/screen/dark/DialogConfermaElPrenotazioni.png)

#### it.unisa.ui.components

L'interfaccia in generale utilizza i componenti `TimePicker` e `DateTimePicker`. `TimePicker` si compone di due `TextField` validati per accettare solo numeri che formino correttamente un'orario. `DateTimePicker` si compone di un `DatePicker` (classe di JavaFx) e un `TimePicker`.

## Diagramma Sequenziale

I diagrammi Sequenziali sono stati realizzati utilizzando l'applicazione web PlantUML. Si possono raggruppare in base alle loro azioni in `Inizializzazione`,`Inserimento`, `Modifica`, `Eliminazione`

### Inizializzazione

#### Archivio

![DiagrammaSequenzaInizializzaArchivio](./diagrammaSequenziale/DiagrammaSequenzaInizializzaArchivio.png)

Il diagramma descrive il processo per l'inizializzazione della classe Archivio e dunque delle tabelle del database. All'avvio dell'applicazione questa inizializza un'istanza statica globale per consertire l'accesso a tutti i metodi dell'applicazione. Il database SqlLite è inizializzato nella cartella della jar se esistente o altrimenti in `target/classes` se eseguito con un `IDE`. In caso di fallimento nel cercare di ottenere un determinato percorso, l'applicazione ripiega sull'opzione di default `WORKING_DIRECTORY`.

Si procede con l'aprire una connessione che verrà passata alle tre istanze singole nell'ordine di `AulaArchivio`, `DocenteArchivio`, `PrenotazioneArchivio`.
È necessario che `AulaArchivio` e `DocenteArchivio`.

### Inserimento

![Diagramma di Sequenza: Inserimento Aula](./diagrammaSequenziale/DiagrammaSequenzaAulaInserimento.png)

Il diagramma descrive il processo per l'inserimento di una nuova aula. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta dell'aula corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

![Diagramma di Sequenza: Inserimento Docente](./diagrammaSequenziale/DiagrammaSequenzaDocenteInserimento.png)

Il diagramma descrive il processo per l'inserimento di un nuovo docente. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta del docente corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

![Diagramma di Sequenza: Inserimento Prenotazione](./diagrammaSequenziale/DiagrammaSequenzaPrenotazioneInserimento.png)

Il diagramma descrive il processo per l'inserimento di una nuova prenotazione. L'applicazione mostra un form nel quale l'operatore deve inserire i campi richiesti, dunque può confermare o annullare l'inserimento. In caso di conferma si procede con l'aggiunta della prenotazione corrispondente in archivio. L'inserimento può fallire in caso si verifichi una sovrapposizione.

### Modifica

![Diagramma di Sequenza: Modifica Aula](./diagrammaSequenziale/DiagrammaSequenzaAulaModifica.png)

Il diagramma descrive il processo per la modifica di una aula memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

![Diagramma di Sequenza: Modifica Docente](./diagrammaSequenziale/DiagrammaSequenzaDocenteModifica.png)

Il diagramma descrive il processo per la modifica di un docente memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

![Diagramma di Sequenza: Modifica Prenotazione](./diagrammaSequenziale/DiagrammaSequenzaPrenotazioneModifica.png)

Il diagramma descrive il processo per la modifica di una prenotazione memorizzata nella rispettiva tabella del database. L'applicazione mostra un form precompilato dai dati attuali del database i quali possono essere modificati dall'operatore. Dunque l'operatore può confermare o annullare l'inserimento. In caso di conferma si procede con la validazione e modifica dei dati.

### Eliminazione

![Diagramma di Sequenza: Eliminazione Aula](./diagrammaSequenziale/DiagrammaSequenzaAulaDelete.png)

Il diagramma descrive il processo per l'eliminazione di una aula memorizzata nella rispettiva tabella del database. L'applicazione mostra un messaggio di conferma che avvisa l'operatore di eventuali prenotazioni associate. In caso di conferma sono eliminate anche quest'ultime.

![Diagramma di Sequenza: Eliminazione Docente](./diagrammaSequenziale/DiagrammaSequenzaDocenteDelete.png)

Il diagramma descrive il processo per l'eliminazione di un docente memorizzata nella rispettiva tabella del database. L'applicazione mostra un messaggio di conferma che avvisa l'operatore di eventuali prenotazioni associate. In caso di conferma sono eliminate anche quest'ultime.

![Diagramma di Sequenza: Eliminazione Prenotazione](./diagrammaSequenziale/DiagrammaSequenzaPrenotazioneDelete.png)

Il diagramma descrive il processo per l'eliminazione di una prenotazione memorizzata nella rispettiva tabella del database. L'applicazione mostra quali sono le prenotazioni da eliminare e se eventualmente eliminare tutte le occorrenze o la singola prenotazione.

## Struttura del database

Il database inizializzato dal costruttore di Archivio nel codice Java è un database SqlLite salvato su file nella stessa cartella della `.jar` o, nel caso sia avviato con un IDE o maven, nella cartella `target/classes`.

### Aula

La tabella di Aula ha la seguente struttura:

```sql
CREATE TABLE IF NOT EXISTS Aula (
    codiceAula VARCHAR(100) NOT NULL PRIMARY KEY,
    nome       VARCHAR(100),
    edificio   VARCHAR(100),
    piano      INT,
    capienza   INT NOT NULL DEFAULT 1 CHECK (capienza > 0)
)
```

Il seguente codice mostra che i campi salvati in memoria di Aula sono `codiceAula`, una stringa limitata a 100 caratteri usata come PRIMARY KEY, `nome` e `edificio` anche questi sono rappresentati da una stringa di 100 caratteri. `piano` un intero e `capienza` un intero maggiore di 0, non nullo.
L'inserimento di `nome` e `edificio` è gestito tramite codice Java per evitare l'inserimento di una stringa vuota spazi esclusi. È stata presa la scelta di non limitare nella tabella con `NOT NULL` in quanto non si verificherebbe alcun problema di integrità qualora venisse omesso, al contrario di come accade con il campo `codiceAula` che viene associato a un campo di Prenotazione. Vale lo stesso per `piano` come intero, ma non per `capienza` il cui parametro può essere filtrante nella ricerca delle aule disponibili per una prenotazione.

### Docente

La tabella di Docente ha la seguente struttura:

```sql
CREATE TABLE IF NOT EXISTS Docente (
    email   VARCHAR(254) NOT NULL PRIMARY KEY,
    nome    VARCHAR(30),
    cognome VARCHAR(30)
);
```

Il seguente codice mostra che i campi salvati in memoria di Docente sono `email`, una stringa di 254 caratteri in accordo a RFC 5321 (Sez. 4.5.3.1.1–4.5.3.1.2) usata come `PRIMARY KEY`, una stringa `nome` e una stringa `cognome` da massimo 30 caratteri.
L'inserimento dei campi `nome` e `cognome` è gestito tramite codice Java per evitare l'inserimento di una stringa vuota spazi esclusi. È stata presa la scelta di non limitare nella tabella con `NOT NULL` in quanto non si verificherebbe alcun problema di integrità qualora venisse omesso, al contrario di come accade con il campo `email` che viene associato a un campo di Prenotazione.

### Prenotazione

La tabella di Docente ha la seguente struttura:

```sql
CREATE TABLE IF NOT EXISTS Prenotazione (
    idPrenotazione                INTEGER PRIMARY KEY AUTOINCREMENT,
    codiceAulaPrenotata           VARCHAR(100) NOT NULL,
    emailDocenteResponsabile      VARCHAR(254) NOT NULL,
    tipoAttivita                  VARCHAR(100) NOT NULL,
    denominazioneAttivita         VARCHAR(256) NOT NULL,
    dataEOraInizio                DATETIME NOT NULL,
    dataEOraFine                  DATETIME NOT NULL,
    idRicorrenza                  INTEGER DEFAULT NULL,
    dataFineSerie                 DATE DEFAULT NULL,
    CONSTRAINT ck_prenotazione_date
        CHECK (dataEOraFine > dataEOraInizio),
    CONSTRAINT fk_prenotazione_aula
        FOREIGN KEY (codiceAulaPrenotata) REFERENCES Aula(codiceAula)
        ON DELETE CASCADE,
    CONSTRAINT fk_prenotazione_docente
        FOREIGN KEY (emailDocenteResponsabile) REFERENCES Docente(email)
        ON DELETE CASCADE
)
```

Il seguente codice mostra che i campi salvati in memoria di Prenotazione sono `idPrenotazione`, un intero autoincrementale generato all'inserimento della prenotazione, `codiceAulaPrenotata` e `emailDocenteResponsabile` rispettivamente associati ai campi `codiceAula` di un `Aula` presente in memoria e `email` di un `Docente` presente in memoria, `tipoAttivita` e `denominazioneAttivita` di tipo stringa rispettivamente di 100 e 256 caratteri massimo, `dataEOraInizio` e `dataEOraFine` di tipo `DATETIME`. Qualora la prenotazione fosse ricorrente possederebbe anche le colonne `idRicorrenza` definito come intero e `dataFineSerie` definita come `DATE` inclusa nella generazione delle prenotazioni, altrimenti questi campi sono impostati a `NULL`.

Sono implementate 3 vincoli nella tabella che violerebbero l'integrità del database:

- `dataEOraFine` deve essere sempre maggiore, dunque successiva a `dataEOraInizio`.
- `codiceAulaPrenotata` fa riferimento ad un `Aula(codiceAula)` presente in memoria. Questo legame è rafforzato dall'uso di una connessione con `PRAGMA foreign_keys = ON` che evita che si possano inserire valori che non trovano alcun corrispettivo in memoria. Inoltre è presente la funzione `ON DELETE CASCADE` che cancella la prenotazione inserita qualora il campo a cui è associato smettesse di esistere in memoria.
- `emailDocente` fa riferimento ad un `Docente(email)` presente in memoria. Questo legame è rafforzato dall'uso di una connessione con `PRAGMA foreign_keys = ON` che evita che si possano inserire valori che non trovano alcun corrispettivo in memoria. Inoltre è presente la funzione `ON DELETE CASCADE` che cancella la prenotazione inserita qualora il campo a cui è associato smettesse di esistere in memoria.

### Gestione delle eliminazioni

L'applicazione non esegue mai una `VACUUM` in automatico, nè verrà utilizzata l'opzione `auto_vacuum=FULL`. Come la documentazione di [SqlLite Vacuum](https://sqlite.org/lang_vacuum.html) sottolinea:

> - Unless SQLite is running in "auto_vacuum=FULL" mode, when a large amount of data is deleted from the database file it leaves behind empty space, or "free" database pages. This means the database file might be larger than strictly necessary. Running VACUUM to rebuild the database reclaims this space and reduces the size of the database file.
> - Frequent inserts, updates, and deletes can cause the database file to become fragmented - where data for a single table or index is scattered around the database file. Running VACUUM ensures that each table and index is largely stored contiguously within the database file. In some cases, VACUUM may also reduce the number of partially filled pages in the database, reducing the size of the database file further.

Per default l'applicazione utilizza solo `DELETE` che elimina i dati dalla tabella senza però sovrascrivere i suoi campi in questo modo è possibile recuperare eventuali dati eliminati attraverso un intervento esterno all'applicazione. Qualora a una `DELETE` seguisse un inserimento, questo andrebbe a sovrascrivere prima i campi eliminati da `DELETE` e qualora non ce ne fossero, andrebbe a creare nuove righe e dunque ad espandere il file.

Abbiamo preso in considerazione il rischio di avere un file molto grande dovuto a continui inserimenti, seguiti da una eliminazione in massa dei dati che però lascerebbe il file di dimensioni invariate pensando al voler mantenere memoria, seppur breve, delle cancellazioni. In futuro l'applicazione potrebbe avere una funzione di cancellazione permanente dei dati dell'archivio.
