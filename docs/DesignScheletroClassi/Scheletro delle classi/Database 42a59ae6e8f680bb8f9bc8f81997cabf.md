# Database

```sql
CREATE TABLE Aula (
	idAula INT AUTO_INCREMENT PRIMARY KEY
  codiceAula varchar(100) NOT NULL UNIQUE,
  nome VARCHAR(100) NOT NULL,
  edificio VARCHAR(100) NOT NULL,
  piano INT NOT NULL,
  capienza INT NOT NULL CHECK DEFAULT 1 (capienza > 0) 
);

CREATE TABLE Docente (
  idDocente INT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(150) NOT NULL UNIQUE,
  nome VARCHAR(30) NOT NULL,
  cognome VARCHAR(30) NOT NULL
);

CREATE TABLE Prenotazione (
  idPrenotazione INT AUTO_INCREMENT PRIMARY KEY,
  codiceAulaPrenotata INT NOT NULL,
  emailDocenteResponsabile INT NOT NULL,
  idPrimaPrenotazioneRicorrente INT,
  tipoAttivita VARCHAR(100) NOT NULL,
  denominazioneAttivita VARCHAR(100) NOT NULL,
  dataEOraInizio DATETIME NOT NULL,
  dataEOraFine DATETIME NOT NULL CHECK (dataEOraFine > dataEOraInizio) ,
  dataFineserie DATE ,

  CONSTRAINT fk_prenotazione_aula
    FOREIGN KEY (codiceAulaPrenotata) REFERENCES Aula(codiceAula),
    
  CONSTRAINT fk_prenotazione_docente
    FOREIGN KEY (emailDocenteResponsabile) REFERENCES Docente(email)
 
 );

```

premessa

Si è deciso che nel database tutte le chiavi primarie inizino con “id” e portino il nome della tabella a cui appartengono, le tabelle iniziano con lettera maiuscola e i loro nomi sono tutti al singolare. 

Descrizione tabelle

Aula contiene “idAula” chè è la primary key di tipo intero con clausola auto increment. Il campo “codice” è tipo varchar ed è “unique” per non creare record con la stessa occorrenza, rappresenta il codice identificativo dell’aula. Il campo “capienza” rappresenta la capienza massima dell’aula ed è di tipo intero con clausola che essa sia maggiore di 0. “Edificio” è un campo che indica il nome dell’edifcio in cui è ubicata l’aula, è varchar. “Piano” è un campo di tipo varchar che indica il piano dell’edificio in cui è ubicata l’aula. Ogni campo è NOT NULL per evitare di avere campi vuoti in accordo con il documento dei requisiti.

Docente contiene “idDocente” che è la primary key di tipo intero con clausola auto increment. Il campo “email” rappresenta l’email con cui vengono identificati i prof, per questo è resa un varchar con clausola “unique”. Il campo “nome” e “cognome” rappresentano rispettivamente nome e cognome del docente e sono entrambi varchar

Prenotazione dopo un’accurata analisi si è decisa di rappresentare come una maxi tabella dai molteplici campi perchè per decisioni progettuali non è possibile suddividerla in due tabelle “prenotazioneSingola” e “pivotPrenotazioneRicorrenti”(la proposta iniziale). Una maxi tabella aumenta la difficoltà ma con le giuste regole non porta problemi a chi deve implementarla. Il campo “idPrenotazione” è la primary key di tipo intero con clausola auto increment. Il campo “codiceAulaPrenotata” è la foreign key che si lega al campo “codiceAula” della tabella “Aula” e rappresenta l’aula interessata dalla prenotazione. Il campo “emailDocenteResponsabile” è la foreign key che collega la prenotazione al campo “email” della tabella “Docente”. I campi “DataEOraInizio” e “dataEOraFIne” indicano data e ora in cui la prenotazione è valida e di fatto quando sono impegnati l’aula e il docente. I campi “tipoAttivita”  e “denominazioneAttivita” sono dei varchar che indicano il tipo di attività(es. lezione) e la denominazione(es. Analisi II). Il campo “idPrimaPrenotazioneRicorrente” è un campo che viene utilizzato per indicare se una prenotazione appartiene a una serie oppure è una prenotazione singola, l’idea è di lasciare vuoto in caso di prenotazione singola e nel caso di prenotazione ricorrente, inserire l’id della prima prenotazione della serie in termini di tempo, il suo tipo è int in accordo con la chiave primaria “idPrenotazione”. Se la prenotazione fosse ricorrente il campo “dataFineSerie” sarebbe una data altrimenti il campo rimane null e indica implicitamente che la prenotazione sia singola.

Esempio semplificato

| idPrenotazione | idPrimaPrenotazioneRicorrente | dataEOraInizio |
| --- | --- | --- |
| 1 | NULL |  |
| 2 | 2 |  |
| 55 | 2 |  |

Prenotazione con id 1 è una prenotazione singola perche idPrenotazioneRicorrente è NULL

Prenotazione con id 2 è la prima di una serie perchè il campo idPrenotazioneRicorrente è diverso da NULL ed è identico alla primary key

Prenotazione id 55 è una ricorrente e appartiene alla serie di Prenotazione con id 2