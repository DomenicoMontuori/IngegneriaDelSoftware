# Vista generale e Glossario

Il sistema è un'applicazione desktop dotata di un'interfaccia grafica che non prevede accesso remoto o integrazioni con sistemi esterni. L'unico ad interfacciarsi con l'applicazione è l'Operatore che si occupa di inserire sull'applicazione le informazioni relative ai docenti, le aule e le prenotazioni.

| Termine                     | Definizione                                                                                   |
| --------------------------- | --------------------------------------------------------------------------------------------- |
| Archivio                    | Insieme persistente di aule, docenti e prenotazioni.                                          |
| Aula                        | Luogo fisico soggetto alla prenotazione identificato da un codice univoco.                    |
| Aula Libera                 | Aula non soggetta a prenotazione                                                              |
| Campo o Criterio non valido | Il dato inserito non è logicamente sensato                                                    |
| Conflitto                   | Sovrapposizione temporale con un'altra prenotazione della stessa aula o dello stesso docente. |
| Docente                     | Colui che richiede la prenotazione. Identificato da un'email univoca                          |
| Fascia oraria               | Intervallo di tempo compreso tra una data e ora di inizio e una data e ora di fine.           |
| Operatore                   | Utente che gestisce aule, docenti e prenotazioni attraverso l'interfaccia.                    |
| Prenotazione                | Occupazione di un'aula per un tempo definito.                                                 |
| Prenotazione ricorrente     | Prenotazione che si ripete ad intervalli settimanali fino a una data di termine.              |

# Business Flow

| ID    | Business Flow                                    | Descrizione                                                                                                                                                                                                                                 | Priorità   | Casi d'uso coinvolti         |
| ----- | ------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- | ---------------------------- |
| BF-01 | Gestione anagrafica delle aule                   | L'Operatore consulta o cerca un'aula. Se mancante può inserirla altrimenti può modificarla o cancellarla.                                                                                                                                   | MustHave   | UC01, UC02, UC03, UC04, UC05 |
| BF-02 | Gestione anagrafica dei docenti                  | L'Operatore consulta o cerca un docente. Se mancante può inserirlo altrimenti può modificarlo o cancellarlo.                                                                                                                                | MustHave   | UC06, UC07, UC08, UC09, UC10 |
| BF-03 | Prenotazione                                     | L'Operatore può inserire una prenotazione singola o ricorrente per un'aula e per un docente presenti nel sistema; non sono ammesse sovrapposizioni dal sistema pertanto la prenotazione sarà valida soltanto qualora non se ne verifichino. | MustHave   | UC11, UC12, UC13             |
| BF-04 | Consultazione e cancellazione delle prenotazioni | L'Operatore visualizza e filtra le prenotazioni, poi può cancellare una singola occorrenza o le prenotazioni future di una serie.                                                                                                           | MustHave   | UC14, UC15, UC20             |
| BF-05 | Modifica di una prenotazione                     | L'Operatore seleziona una prenotazione singola o ricorrente e può modificarne le informazioni o riprogrammarla.                                                                                                                             | ShouldHave | UC14, UC16, UC18             |
| BF-06 | Conversione della ricorrenza                     | L'Operatore modifica una prenotazione singola rendendola ricorrente oppure converte una prenotazione ricorrente in singola.                                                                                                                 | NiceToHave | UC14, UC17, UC19             |

# Casi d'uso (UC)

## 1. Gestione aula

### UC01 - Inserire aula

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore sceglie 'nuova aula'.
2. Il sistema mostra il form di creazione.
3. L'Operatore inserisce il codice univoco, nome, edificio, piano e capienza.
4. L'Operatore invia il form.
5. Il sistema convalida i dati.
6. Il sistema crea l'aula.
7. Il sistema salva l'archivio.
8. Il sistema mostra la lista aggiornata.

Flussi alternativi:<br />

- 4a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio.
    - L'esecuzione riprende dal passo 1
- 5a. Il codice è già stato utilizzato
    - Il sistema segnala l'errore e non salva l'operazione.
    - L'esecuzione riprende dal passo 2
- 5b. Uno dei campi è mancante o non valido
    - Il sistema segnala l'errore e non salva l'operazione.
    - L'esecuzione riprende dal passo 2

Postcondizioni: Esiste una nuova aula<br />

### UC02 - Modifica aula

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste un'aula.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona un'aula dalla lista
2. L'Operatore seleziona l'opzione 'Modifica'
3. Il sistema mostra i dati correnti
4. L'Operatore modifica uno o più campi.
5. L'Operatore conferma.
6. Il sistema convalida i nuovi campi.
7. Il sistema aggiorna l'archivio.
8. Il sistema mostra la lista aggiornata.

Flussi alternativi:<br />

- 5a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio
    - L'esecuzione riprende dal passo 1
- 6a. Uno dei campi è mancante o non valido
    - Il sistema segnala l'errore e non salva l'operazione
    - L'esecuzione riprende dal passo 4
- 6b. Tutti i campi rimangono immutati
    - Il sistema non aggiorna i dati.
    - L'esecuzione riprende dal passo 4

Postcondizioni: I dati dell'aula sono aggiornati<br />

### UC03 - Cancellare un'aula

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno un'aula.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona un'aula
2. L'Operatore seleziona l'opzione 'Cancella'
3. Il sistema chiede conferma
4. L'Operatore conferma
5. Il sistema verifica l'esistenza di prenotazioni associate. Se non ne trova prosegue.
6. Il sistema elimina l'aula
7. Il sistema salva
8. Il sistema mostra la lista aggiornata

Flussi alternativi:<br />

- 4a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio
    - L'esecuzione riprende dal passo 1
- 5a. Il sistema trova prenotazioni associate
    - Il sistema visualizza le prenotazioni.
    - Il sistema chiede conferma.
    - L'Operatore conferma
    - Il sistema elimina le prenotazioni associate all'aula.
    - L'esecuzione riprende dal passo 6
- 5b. Il sistema trova prenotazioni associate
    - Il sistema visualizza le prenotazioni.
    - Il sistema chiede conferma.
    - L'Operatore annulla
    - L'esecuzione riprende dal passo 1

Postcondizioni: L'aula non è più presente nell'archivio<br />

### UC04 - Visualizzare la lista delle aule

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore apre la sezione Aule
2. Il sistema mostra tutte le aule con codice, nome, edificio, piano e capienza

Flussi alternativi:<br />

- 2a. Nessuna aula è presente nell'archivio
    - Il sistema mostra un messaggio di notifica.

Postcondizioni: Nessuna modifica ai dati effettuata. Il sistema mostra la lista delle aule.<br />

### UC05 - Cercare un'aula

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore inserisce uno o più criteri di ricerca
2. Il sistema mostra le aule che soddisfano tutti i criteri inseriti

Flussi alternativi:<br />

- 1a. Nessun criterio
    - L'esecuzione riprende da UC04
- 1b. Criteri non validi
    - Messaggio di errore che segnala il criterio non valido
- 2a. Nessun risultato
    - Messaggio di notifica 'nessuna aula trovata'

Postcondizioni: Nessuna modifica ai dati effettuata. Il sistema mostra l'elenco delle aule filtrato secondo i criteri di ricerca.<br />

## 2. Gestione docente

### UC06 - Inserire un docente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore sceglie 'nuovo docente'.
2. Il sistema mostra il form di creazione.
3. L'Operatore inserisce l'email istituzionale univoca, nome e cognome.
4. L'Operatore invia il form.
5. Il sistema convalida i dati.
6. Il sistema crea il docente.
7. Il sistema salva l'archivio.
8. Il sistema mostra la lista aggiornata.

Flussi alternativi:<br />

- 4a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio.
    - L'esecuzione riprende dal passo 1
- 5a. L'email è già stata utilizzata
    - Il sistema segnala l'errore e non salva l'operazione.
    - L'esecuzione riprende dal passo 3
- 5b. Uno dei campi è mancante o non valido
    - Il sistema segnala l'errore e non salva l'operazione.
    - L'esecuzione riprende dal passo 3

Postcondizioni: Esiste un nuovo docente<br />

### UC07 - Modificare un docente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste un docente.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona un docente dalla lista
2. L'Operatore seleziona l'opzione 'Modifica'
3. Il sistema mostra i dati correnti
4. L'Operatore modifica uno o più campi.
5. L'Operatore conferma.
6. Il sistema convalida i nuovi campi.
7. Il sistema aggiorna l'archivio.
8. Il sistema mostra la lista aggiornata.

Flussi alternativi:<br />

- 5a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio
    - L'esecuzione riprende dal passo 1
- 6a. Uno dei campi è mancante o non valido
    - Il sistema segnala l'errore e non salva l'operazione
    - L'esecuzione riprende dal passo 4
- 6b. Tutti i campi rimangono immutati
    - Il sistema non aggiorna i dati.
    - L'esecuzione riprende dal passo 4

Postcondizioni: I dati del docente sono aggiornati<br />

### UC08 - Cancellare un docente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno un docente.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona un docente.
2. L'Operatore seleziona l'opzione 'Cancella'.
3. Il sistema chiede conferma
4. L'Operatore conferma
5. Il sistema verifica l'esistenza di prenotazioni associate. Se non ne trova prosegue.
6. Il sistema elimina il docente
7. Il sistema salva
8. Il sistema mostra la lista aggiornata

Flussi alternativi:<br />

- 4a. L'Operatore annulla l'operazione
    - Nessuna modifica effettuata all'archivio
    - L'esecuzione riprende dal passo 1
- 5a. Il sistema trova prenotazioni associate
    - Il sistema visualizza le prenotazioni.
    - Il sistema chiede conferma.
    - L'Operatore conferma
    - Il sistema elimina le prenotazioni associate al docente.
    - L'esecuzione riprende dal passo 6
- 5b. Il sistema trova prenotazioni associate
    - Il sistema visualizza le prenotazioni.
    - Il sistema chiede conferma.
    - L'Operatore annulla
    - L'esecuzione riprende dal passo 1

Postcondizioni: Il docente non è più presente nell'archivio<br />

### UC09 - Visualizzare la lista dei docenti

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore apre la sezione Docenti
2. Il sistema mostra tutti i docenti con email istituzionale, cognome e nome.

Flussi alternativi:<br />

- 2a. Nessun docente è presente nell'archivio
    - Il sistema mostra un messaggio di notifica.

Postcondizioni: Nessuna modifica ai dati effettuata. Il sistema mostra la lista dei docenti.<br />

### UC10 - Cercare un docente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore inserisce uno o più criteri di ricerca
2. Il sistema mostra i docenti che soddisfano tutti i criteri inseriti

Flussi alternativi:<br />

- 1a. Nessun criterio
    - L'esecuzione riprende da UC09
- 1b. Criteri non validi
    - Messaggio di errore che segnala il criterio non valido
    - L'esecuzione riprende dal passo 1
- 2a. Nessun risultato
    - Messaggio di notifica 'nessun docente trovato'

Postcondizioni: Nessuna modifica ai dati effettuata. Il sistema mostra l'elenco dei docenti filtrato secondo i criteri di ricerca.<br />

## 3. Gestione prenotazioni

### UC11 - Cercare aule disponibili

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno un'aula.<br />
Flusso di eventi:<br />

1. L'Operatore inserisce i criteri di ricerca quali data, ora di inizio e ora di fine e/o capienza.
2. Il sistema calcola le aule libere secondo i criteri inseriti.
3. Il sistema mostra l'elenco delle aule libere

Flussi alternativi:<br />

- 1a. Criteri non validi
    - Visualizza un messaggio di errore
    - L'esecuzione riprende dal passo 1
- 3a. Nessuna aula libera
    - Visualizza un messaggio di notifica

Postcondizioni: Il sistema mostra l'elenco delle aule libere<br />

### UC12 - Inserire una prenotazione singola

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esistono almeno un'aula e un docente. <br />
Flusso di eventi:<br />

1. L'Operatore sceglie 'Nuova prenotazione'
2. Il sistema mostra il form.
3. L'Operatore compila il form inserendo data e ora di inizio e fine attività, tipo di attività e denominazione, l'aula e il docente responsabile.
4. Il sistema convalida i dati e verifica le sovrapposizioni
5. Se non ci sono conflitti, il sistema crea la prenotazione e salva

Flussi alternativi:<br />

- 3a. Campi inseriti non validi
    - Visualizza un messaggio di errore
    - Non crea alcuna prenotazione
    - L'esecuzione riprende dal passo 2
- 3b. L'Operatore seleziona 'prenotazione ricorrente'
    - L'esecuzione riprende da UC13
- 4a. Si verifica un conflitto
    - La prenotazione non è salvata
    - Viene visualizzato un messaggio di errore
    - L'esecuzione riprende dal passo 2

Postcondizioni: La prenotazione singola è stata creata.<br />

### UC13 - Inserire una prenotazione ricorrente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esistono almeno un'aula e un docente. L'Operatore seleziona 'prenotazione ricorrente' in UC12<br />
Flusso di eventi:<br />

1. L'Operatore indica la data di termine
2. Il sistema genera le occorrenze: stesso giorno della settimana e stessa fascia oraria, dalla data di inizio alla data di termine inclusa.
3. Il sistema verifica le sovrapposizioni per ogni occorrenza
4. Se nessuna occorrenza è in conflitto il sistema crea l'intera serie e salva

Flussi alternativi:<br />

- 1a. Campi inseriti non validi in UC12 o UC13
    - Visualizza un messaggio di errore
    - L'esecuzione riprende dal passo UC12.2
- 3a. Il sistema rileva delle sovrapposizioni
    - Visualizza un messaggio di notifica elencando le date in conflitto
    - Non effettua la creazione della serie di eventi
    - L'esecuzione riprende dal passo UC12.2

Postcondizioni: La prenotazione ricorrente è stata creata.<br />

### UC14 - Visualizzare le prenotazioni

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore apre la sezione 'Prenotazioni'
2. Il sistema mostra le prenotazioni ordinate per data e ora
3. L'Operatore può filtrare per aula e per docente
4. Il sistema aggiorna la lista

Flussi alternativi:<br />

- 3a. La visualizzazione filtrata non trova alcuna corrispondenza
    - Visualizza un messaggio di notifica

Postcondizioni: Il sistema mostra la lista delle prenotazioni.<br />

### UC15 - Cancellare la prenotazione singola

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno una prenotazione.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona una prenotazione (**UC14**)
2. L'Operatore seleziona l'opzione 'Cancella'
3. Il sistema chiede conferma
4. L'Operatore conferma
5. Il sistema elimina solo quella occorrenza e salva.

Flussi alternativi:<br />

- 2a. La prenotazione appartiene a una serie
    - Il sistema mostra la scelta 'elimina prenotazione singola' o 'elimina serie'
    - L'Operatore sceglie 'elimina prenotazione singola'
    - L'esecuzione riprende dal passo 3
- 2b. La prenotazione appartiene a una serie
    - Il sistema mostra la scelta 'elimina prenotazione singola' o 'elimina serie'
    - L'Operatore sceglie 'elimina serie'
    - L'esecuzione riprende dal passo UC20.4
- 4a. L'Operatore annulla
    - L'esecuzione riprende dal passo 1

Postcondizioni: La prenotazione non è più presente; le altre occorrenze della serie restano.<br />

### UC16 - Modificare la prenotazione singola

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno una prenotazione singola.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona una prenotazione singola (**UC14**)
2. L'Operatore seleziona l'opzione 'Modifica'
3. Il sistema mostra i dati correnti
4. L'Operatore modifica i campi
5. L'Operatore conferma
6. Il sistema verifica la validità dei dati inseriti
7. Il sistema aggiorna i dati

Flussi alternativi:<br />

- 4a. L'Operatore modifica la prenotazione da singola a ricorrente
    - L'esecuzione riprende da UC17
- 5a. L'Operatore annulla
    - L'esecuzione riprende dal passo 1

Postcondizioni: La prenotazione è stata modificata<br />

### UC17 - Modificare la prenotazione da singola a ricorrente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno una prenotazione singola. L'Operatore sta modificando una prenotazione singola in UC16.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona 'prenotazione ricorrente'.
2. L'Operatore indica la data di termine
3. Il sistema genera le occorrenze: stesso giorno della settimana e stessa fascia oraria, dalla data di inizio alla data di termine inclusa.
4. Il sistema verifica le sovrapposizioni per ogni occorrenza
5. Se nessuna occorrenza è in conflitto il sistema crea l'intera serie e salva

Flussi alternativi:<br />

- 1a. Campi inseriti non validi
    - Visualizza un messaggio di errore
    - L'esecuzione riprende dal passo 1
- 1b. L'Operatore deseleziona 'prenotazione ricorrente'
    - Nessuna modifica effettuata da UC17
    - L'esecuzione riprende da UC16
- 2a. Campi non validi
    - Visualizza un messaggio di errore
    - L'esecuzione riprende dal passo 1
- 4a. Il sistema rileva delle sovrapposizioni
    - Visualizza un messaggio di errore elencando le date in conflitto
    - Non effettua la creazione della serie di eventi
    - L'esecuzione riprende dal passo 1

Postcondizioni: Modificata la prenotazione da singola a ricorrente.<br />

### UC18 - Modificare la prenotazione ricorrente

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno una prenotazione ricorrente.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona una prenotazione ricorrente (**UC14**)
2. L'Operatore seleziona l'opzione 'Modifica'
3. Il sistema mostra i dati correnti
4. L'Operatore modifica i campi
5. L'Operatore conferma
6. Il sistema verifica la validità dei dati inseriti
7. Il sistema aggiorna i dati

Flussi alternativi:<br />

- 4a. L'Operatore modifica la prenotazione da ricorrente a singola
    - L'esecuzione riprende da UC19
- 5a. L'Operatore annulla
    - L'esecuzione riprende dal passo 1
- 6a. L'Operatore ha modificato la data di termine anticipandola
    - Il sistema verifica se ci sono prenotazioni da rimuovere
    - Il sistema avvisa e chiede conferma
    - Se l'Operatore conferma si procede con l'eliminazione delle prenotazioni e l'esecuzione riprende dal passo 6.
    - Se l'Operatore annulla l'esecuzione riprende dal passo 3.
- 6b. L'Operatore ha modificato la data di termine posticipandola
    - Il sistema verifica se è possibile effettuare le nuove prenotazioni
    - Se possibile, il sistema avvisa e chiede conferma: se l'Operatore conferma si procede con la creazione degli eventi, se annulla l'esecuzione riprende dal passo 3.
    - Se non è possibile, il sistema avvisa e l'operazione viene annullata, l'esecuzione riprende dal passo 3.

Postcondizioni: La prenotazione ricorrente è stata modificata<br />

### UC19 - Modificare la prenotazione da ricorrente a singola

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste almeno una prenotazione ricorrente. L'Operatore sta modificando una prenotazione ricorrente in UC18<br />
Flusso di eventi:<br />

1. L'Operatore deseleziona 'prenotazione ricorrente'.
2. Il sistema verifica se esistono prenotazioni successive, in tal caso le mostra e avvisa che saranno eliminate.
3. L'Operatore conferma.
4. Il sistema verifica la correttezza dei dati
5. Il sistema elimina le occorrenze con data non uguale alla data dell'occorrenza modificata.
6. Il sistema aggiorna i dati.

Flussi alternativi:<br />

- 1a. Campi inseriti non validi
    - Visualizza un messaggio di errore
    - L'esecuzione riprende dal passo 1
- 1b. L'Operatore seleziona 'prenotazione ricorrente'
    - Nessuna modifica effettuata da UC19
    - L'esecuzione riprende da UC18
- 3a. L'Operatore annulla
    - L'esecuzione riprende dal passo UC18.1

Postcondizioni: La prenotazione è stata modificata da ricorrente a singola.<br />

### UC20 - Cancellare tutte le prenotazioni future di una serie

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato. Esiste una prenotazione appartenente a una serie ricorrente.<br />
Flusso di eventi:<br />

1. L'Operatore seleziona una prenotazione della serie. (**UC14**)
2. L'Operatore seleziona l'opzione 'Cancella'.
3. L'Operatore seleziona 'elimina serie'.
4. Il sistema mostra le occorrenze che saranno eliminate.
5. Il sistema chiede conferma.
6. L'Operatore conferma.
7. Il sistema elimina le occorrenze con data successiva o uguale alla data dell'occorrenza eliminata
8. Il sistema aggiorna i dati.

Flussi alternativi:<br />

- 4a. Non ci sono occorrenze future
    - Visualizza un messaggio di notifica
    - L'esecuzione riprende dal passo 5
- 6a. L'Operatore annulla
    - L'esecuzione riprende dal passo 1

Postcondizioni: Sono state eliminate le occorrenze con data successiva o uguale alla data dell'occorrenza selezionata<br />

### UC21 - Cercare una prenotazione

Attore: Operatore<br />
Precondizioni: L'archivio è stato caricato.<br />
Flusso di eventi:<br />

1. L'Operatore inserisce uno o più criteri di ricerca
2. Il sistema mostra le prenotazioni che soddisfano tutti i criteri inseriti

Flussi alternativi:<br />

- 1a. Nessun criterio
    - L'esecuzione riprende da UC14
- 1b. Criteri non validi
    - Messaggio di errore che segnala il criterio non valido
- 2a. Nessun risultato
    - Messaggio di notifica 'nessuna prenotazione trovata'

Postcondizioni: Nessuna modifica ai dati effettuata. Il sistema mostra l'elenco delle prenotazioni filtrato secondo i criteri di ricerca.<br />

# Requisiti funzionali

| ID    | Requisito                                                                                                                                                                                                                                       | Priorità   | Caso d'uso                                                                                                             |
| ----- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------- | ---------------------------------------------------------------------------------------------------------------------- |
| FI-01 | Il sistema deve consentire di inserire un'aula                                                                                                                                                                                                  | MustHave   | UC01                                                                                                                   |
| FI-02 | Il sistema deve consentire di modificare i dati di un'aula                                                                                                                                                                                      | ShouldHave | UC02                                                                                                                   |
| FI-03 | Il sistema deve consentire l'eliminazione di un'aula                                                                                                                                                                                            | MustHave   | UC03                                                                                                                   |
| FI-04 | Il sistema deve visualizzare la lista delle aule                                                                                                                                                                                                | MustHave   | UC04, UC05                                                                                                             |
| FI-05 | Il sistema deve permettere la ricerca di aule per nome, codice o capienza minima                                                                                                                                                                | ShouldHave | UC05, UC11                                                                                                             |
| FI-06 | Il sistema deve consentire di inserire un docente                                                                                                                                                                                               | MustHave   | UC06                                                                                                                   |
| FI-07 | Il sistema deve consentire di modificare i dati di un docente                                                                                                                                                                                   | ShouldHave | UC07                                                                                                                   |
| FI-08 | Il sistema deve consentire di cancellare un docente                                                                                                                                                                                             | MustHave   | UC08                                                                                                                   |
| FI-09 | Il sistema deve visualizzare la lista dei docenti ordinata per cognome e nome                                                                                                                                                                   | MustHave   | UC09, UC10                                                                                                             |
| FI-10 | Il sistema deve permettere la ricerca di docenti per cognome, nome o per email                                                                                                                                                                  | ShouldHave | UC10                                                                                                                   |
| FI-11 | Il sistema deve permettere di cercare le aule disponibili in una data e fascia oraria                                                                                                                                                           | ShouldHave | UC11                                                                                                                   |
| FI-12 | Il sistema deve consentire di inserire una prenotazione singola                                                                                                                                                                                 | MustHave   | UC12                                                                                                                   |
| FI-13 | Il sistema deve consentire di inserire una prenotazione con ricorrenza settimanale e data di termine inclusa                                                                                                                                    | MustHave   | UC13                                                                                                                   |
| FI-14 | Il sistema deve visualizzare le prenotazioni ordinate per data e ora                                                                                                                                                                            | MustHave   | UC14                                                                                                                   |
| FI-15 | Il sistema deve permettere di filtrare le prenotazioni per aula o per docente                                                                                                                                                                   | NiceToHave | UC14                                                                                                                   |
| FI-16 | Il sistema deve consentire di cancellare una singola prenotazione                                                                                                                                                                               | MustHave   | UC15                                                                                                                   |
| FI-17 | Il sistema deve consentire di cancellare tutte le prenotazioni future di una serie ricorrente                                                                                                                                                   | ShouldHave | UC20                                                                                                                   |
| ED-18 | Il sistema non deve ammettere due prenotazioni sovrapposte per la stessa aula                                                                                                                                                                   | MustHave   | UC12, UC13, UC17                                                                                                       |
| ED-19 | Il sistema non deve ammettere due prenotazioni sovrapposte per lo stesso docente                                                                                                                                                                | MustHave   | UC12, UC13, UC17                                                                                                       |
| ED-20 | Il sistema deve garantire l'unicità del codice aula e dell'e-mail docente                                                                                                                                                                       | MustHave   | UC01, UC06                                                                                                             |
| ED-21 | Il sistema deve validare i dati in ingresso                                                                                                                                                                                                     | MustHave   | UC01, UC02, UC06, UC07, UC12, UC13, UC19, UC17, UC18, UC16                                                             |
| UI-22 | Il sistema deve chiedere conferma prima di ogni cancellazione                                                                                                                                                                                   | NiceToHave | UC03, UC08, UC15, UC18, UC19, UC20                                                                                     |
| UI-23 | Il sistema deve mostrare messaggi di notifica o errore comprensibili qualora il sistema necessiti di segnalare un errore                                                                                                                        | NiceToHave | UC01, UC02, UC03, UC04, UC05, UC06, UC07, UC08, UC09, UC10, UC11, UC12, UC13, UC14, UC15, UC16, UC17, UC18, UC19, UC20 |
| ED-24 | Il sistema deve caricare l'archivio da file all'avvio e salvarlo dopo ogni modifica                                                                                                                                                             | MustHave   | UC01, UC02, UC03, UC04, UC05, UC06, UC07, UC08, UC09, UC10, UC11, UC12, UC13, UC14, UC15, UC16, UC17, UC18, UC19, UC20 |
| FI-25 | Il sistema deve consentire la modifica delle informazioni di una prenotazione                                                                                                                                                                   | ShouldHave | UC16, UC17, UC18, UC19                                                                                                 |
| FI-26 | Il sistema deve gestire la conversione di una prenotazione singola in una prenotazione ricorrente                                                                                                                                               | NiceToHave | UC17                                                                                                                   |
| FI-27 | Il sistema deve gestire la conversione di una prenotazione ricorrente in una prenotazione singola                                                                                                                                               | NiceToHave | UC19                                                                                                                   |
| ED-28 | Il sistema deve memorizzare i dati dell'aula quali Codice identificativo, nome, edificio, piano e capienza                                                                                                                                      | MustHave   |                                                                                                                        |
| ED-29 | Il sistema deve memorizzare i dati del docente quali Email istituzionale, nome e cognome                                                                                                                                                        | MustHave   |                                                                                                                        |
| ED-30 | Il sistema deve memorizzare i dati delle prenotazioni quali l'aula prenotata, il docente responsabile, il tipo dell'attività, la denominazione dell'attività, la data e l'ora di inizio, la data e l'ora di fine                                | MustHave   |                                                                                                                        |
| UI-31 | Il sistema deve essere accessibile e funzionante su dispositivi desktop                                                                                                                                                                         | MustHave   |                                                                                                                        |
| UI-32 | L'applicazione possiede una sezione 'Home' che visualizza per il giorno e l'ora corrente il numero di aule libere e prenotate, il numero di docenti liberi e prenotati e una visualizzazione breve delle prenotazioni in corso                  | NiceToHave |                                                                                                                        |
| UI-33 | L'applicazione possiede una sezione 'Aule' nella quale visualizza la lista delle aule e permette di effettuare le funzioni, qualora implementate, di inserimento, ricerca, modifica e cancellazione                                             | MustHave   |                                                                                                                        |
| UI-34 | L'applicazione possiede una sezione 'Docenti' nella quale visualizza la lista dei docenti, e permette di effettuare le funzioni, qualora implementate, di inserimento, ricerca, modifica e cancellazione                                        | MustHave   |                                                                                                                        |
| UI-35 | L'applicazione possiede una sezione 'Prenotazioni' nella quale visualizza la lista delle prenotazioni, e permette di effettuare le funzioni, qualora implementate, di inserimento, modifica, rimodulazione e cancellazione di una prenotazione. | MustHave   |                                                                                                                        |
| IS-36 | L'applicazione deve funzionare senza connessione di rete e senza interfacciarsi con alcun server esterno.                                                                                                                                       | MustHave   |                                                                                                                        |
| ED-37 | Il sistema deve garantire un'integrità referenziale permettendo la prenotazione solo per un'aula precedentemente inserita nel sistema                                                                                                           | MustHave   |                                                                                                                        |
| ED-38 | Il sistema deve garantire un'integrità referenziale permettendo la prenotazione solo per un docente precedentemente inserito nel sistema                                                                                                        | MustHave   |                                                                                                                        |
| ED-39 | Il sistema deve garantire un'integrità referenziale eliminando a cascata le prenotazioni associate a un'aula eliminata                                                                                                                          | MustHave   |                                                                                                                        |
| ED-40 | Il sistema deve garantire un'integrità referenziale eliminando a cascata le prenotazioni associate a un docente eliminato                                                                                                                       | MustHave   |                                                                                                                        |
| FI-41 | Il sistema deve permettere la ricerca di una prenotazione                                                                                                                                                                                       | NiceToHave | UC21                                                                                                                   |

# Requisiti non funzionali

| ID    | Requisito                                                                                                                                                                            | Categoria                | Priorità   | Verifica                                        |
| ----- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------ | ---------- | ----------------------------------------------- |
| NF-01 | L'applicazione deve avere un'interfaccia grafica per tutte le funzionalità                                                                                                           | Usabilità                | MustHave   | Test manuale                                    |
| NF-02 | L'archivio (aule, docenti e prenotazioni) deve essere salvato su file                                                                                                                | Affidabilità             | MustHave   | -                                               |
| NF-03 | Il sistema non deve sovrascrivere il file esistente se il caricamento fallisce                                                                                                       | Affidabilità             | MustHave   | Test                                            |
| NF-04 | Non è necessaria alcuna preparazione tecnica per usare il programma, i messaggi di notifica o errore devono essere chiari affinché sia possibile correggere le operazioni facilmente | Usabilità                | ShouldHave | -                                               |
| NF-05 | L'applicazione deve funzionare sui sistemi operativi desktop quali Windows, Linux e MacOs.                                                                                           | Portabilità              | NiceToHave | -                                               |
| NF-06 | Il codice deve essere strutturato in moduli con alta coesione e basso accoppiamento. In particolare si mira a separare interfaccia utente e logica applicativa.                      | Manutenibilità           | ShouldHave | -                                               |
| NF-07 | Le interfacce dei componenti devono essere documentate con commenti di documentazioni                                                                                                | Manutenibilità           | NiceToHave | -                                               |
| NF-08 | La logica applicativa deve essere coperta da test automatici                                                                                                                         | Testabilità              | MustHave   | -                                               |
| NF-09 | L'applicazione deve essere implementata in Java e deve compilare ed eseguire su un JDK 8 che includa JavaFX                                                                          | Vincolo di progettazione | MustHave   | Compilazione in maven del progetto usando JDK 8 |

# Matrice di tracciabilità

Le classi della colonna `Codice` si trovano in `it.unisa.ui`, `it.unisa.ui.dialogs` e `it.unisa.db`.

| Caso d'uso | Requisiti funzionali                            | Requisiti non funzionali | Design                                                                                                        | Codice                                                                                                                                                              | Test                                                                                                                                                                                                                                                                                                     |
| ---------- | ----------------------------------------------- | ------------------------ | ------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| UC01       | FI-01, ED-20, ED-21, UI-23, ED-24               | NF-01, NF-04             | Diagramma di Sequenza: Inserimento Aula<br>Mockup: AulaSezione, DialogAula                                    | `AulaSezione.nuovaAula`, `DialogAula.salvaAula`, `AulaArchivio.insert`                                                                                              | `ArchivioTest.insertAula`                                                                                                                                                                                                                                                                                |
| UC02       | FI-02, ED-21, UI-23, ED-24                      | NF-01, NF-04             | Diagramma di Sequenza: Modifica Aula<br>Mockup: AulaSezione, DialogAula                                       | `AulaSezione.modificaAula`, `DialogAula.salvaAula`, `AulaArchivio.edit`                                                                                             | `ArchivioTest.editAula`                                                                                                                                                                                                                                                                                  |
| UC03       | FI-03, UI-22, UI-23, ED-24                      | NF-01                    | Diagramma di Sequenza: Eliminazione Aula<br>Mockup: AulaSezione, DialogConfermaEliminazione                   | `AulaSezione.eliminaAula`, `DialogConfermaEliminazione`, `AulaArchivio.remove`                                                                                      | `ArchivioTest.removeAula`                                                                                                                                                                                                                                                                                |
| UC04       | FI-04, UI-23, ED-24                             | NF-01, NF-04             | Mockup: AulaSezione                                                                                           | `AulaSezione.caricaAule`, `AulaArchivio.getAll`                                                                                                                     | `ArchivioTest.getAule`                                                                                                                                                                                                                                                                                   |
| UC05       | FI-04, FI-05, UI-23, ED-24                      | NF-01, NF-04             | Mockup: AulaSezione                                                                                           | `AulaSezione.cercaAule`, `AulaSezione.azzeraRicerca`                                                                                                                | -                                                                                                                                                                                                                                                                                                        |
| UC06       | FI-06, ED-20, ED-21, UI-23, ED-24               | NF-01, NF-04             | Diagramma di Sequenza: Inserimento Docente<br>Mockup: DocenteSezione, DialogDocente                           | `DocenteSezione.nuovoDocente`, `DialogDocente.salvaDocente`, `DocenteArchivio.insert`                                                                               | `ArchivioTest.inserDocente`                                                                                                                                                                                                                                                                              |
| UC07       | FI-07, ED-21, UI-23, ED-24                      | NF-01, NF-04             | Diagramma di Sequenza: Modifica Docente<br>Mockup: DocenteSezione, DialogDocente                              | `DocenteSezione.modificaDocente`, `DialogDocente.salvaDocente`, `DocenteArchivio.edit`                                                                              | `ArchivioTest.editDocente`                                                                                                                                                                                                                                                                               |
| UC08       | FI-08, UI-22, UI-23, ED-24                      | NF-01                    | Diagramma di Sequenza: Eliminazione Docente<br>Mockup: DocenteSezione, DialogConfermaEliminazione             | `DocenteSezione.eliminaDocente`, `DialogConfermaEliminazione`, `DocenteArchivio.remove`                                                                             | `ArchivioTest.removeDocente`                                                                                                                                                                                                                                                                             |
| UC09       | FI-09, UI-23, ED-24                             | NF-01, NF-04             | Mockup: DocenteSezione                                                                                        | `DocenteSezione.caricaDocenti`, `DocenteArchivio.getAll`                                                                                                            | `ArchivioTest.getDocenti`                                                                                                                                                                                                                                                                                |
| UC10       | FI-09, FI-10, UI-23, ED-24                      | NF-01, NF-04             | Mockup: DocenteSezione                                                                                        | `DocenteSezione.cercaDocenti`, `DocenteSezione.azzeraRicerca`                                                                                                       | -                                                                                                                                                                                                                                                                                                        |
| UC11       | FI-05, FI-11, UI-23, ED-24                      | NF-01, NF-04             | Mockup: DialogAuleDisponibili                                                                                 | `DialogAuleDisponibili.cercaAuleDisponibili`, `Archivio.getAuleLibere`                                                                                              | -                                                                                                                                                                                                                                                                                                        |
| UC12       | FI-12, ED-18, ED-19, ED-21, UI-23, ED-24        | NF-01, NF-04             | Diagramma di Sequenza: Inserimento Prenotazione <br>Mockup: PrenotazioneSezione, DialogPrenotazione           | `PrenotazioneSezione.apri`, `DialogPrenotazione.salva`, `PrenotazioneArchivio.insert`                                                                               | `PrenotazioneArchivioTest.testInsertValido`, `PrenotazioneArchivioTest.testInsertConDateNonValide`, `PrenotazioneArchivioTest.testInsertAulaInesistente`, `PrenotazioneArchivioTest.testInsertDocenteInesistente`, `PrenotazioneArchivioTest.testInsertDocenteImpegnato`                                 |
| UC13       | FI-13, ED-18, ED-19, ED-21, UI-23, ED-24        | NF-01, NF-04             | Diagramma di Sequenza: Inserimento Prenotazione <br>Mockup: PrenotazioneSezione, DialogPrenotazione           | `DialogPrenotazione.salva`, `PrenotazioneArchivio.insertSerie`, `PrenotazioneArchivio.generaOccorrenze`, `PrenotazioneArchivio.trovaConflitti`                      | `PrenotazioneArchivioTest.testInsertSerieValida`, `PrenotazioneArchivioTest.testInsertSerieConFineRicorrenzaNonValida`, `PrenotazioneArchivioTest.testInsertSerieAulaInesistente`, `PrenotazioneArchivioTest.testInsertSerieDocenteInesistente`, `PrenotazioneArchivioTest.testInsertSerieAulaImpegnata` |
| UC14       | FI-14, FI-15, UI-23, ED-24                      | NF-01, NF-04             | Mockup: PrenotazioneSezione                                                                                   | `PrenotazioneSezione.aggiorna`, `PrenotazioneSezione.caricaFiltri`, `PrenotazioneArchivio.getAll`                                                                   | -                                                                                                                                                                                                                                                                                                        |
| UC15       | FI-16, UI-22, UI-23, ED-24                      | NF-01                    | Diagramma di Sequenza: Eliminazione Prenotazione<br>Mockup: PrenotazioneSezione, DialogPrenotazione           | `PrenotazioneSezione.elimina`, `DialogConfermaElPrenotazioni`, `PrenotazioneArchivio.remove`                                                                        | `PrenotazioneArchivioTest.testRemovePrenotazioneValida`, `PrenotazioneArchivioTest.testRemovePrenotazioneInesistente`, `PrenotazioneArchivioTest.testRemoveIdNegativo`                                                                                                                                   |
| UC16       | ED-21, UI-23, ED-24, FI-25                      | NF-01, NF-04             | Diagramma di Sequenza: Modifica Prenotazione<br>Mockup: PrenotazioneSezione, DialogPrenotazione               | `PrenotazioneSezione.apri`, `DialogPrenotazione.salva`, `PrenotazioneArchivio.edit`                                                                                 | -                                                                                                                                                                                                                                                                                                        |
| UC17       | ED-18, ED-19, ED-21, UI-23, ED-24, FI-25, FI-26 | NF-01, NF-04             | Diagramma di Sequenza: Modifica Prenotazione<br>Mockup: PrenotazioneSezione, DialogPrenotazione               | `PrenotazioneSezione.apri`, `DialogPrenotazione.salva`, `PrenotazioneArchivio.edit`, `PrenotazioneArchivio.generaOccorrenze`, `PrenotazioneArchivio.trovaConflitti` | -                                                                                                                                                                                                                                                                                                        |
| UC18       | ED-21, UI-22, UI-23, ED-24, FI-25               | NF-01, NF-04             | Diagramma di Sequenza: Modifica Prenotazione<br>Mockup: PrenotazioneSezione, DialogPrenotazione               | `PrenotazioneSezione.apri`, `DialogPrenotazione.salva`, `PrenotazioneArchivio.edit`, `PrenotazioneArchivio.getSerieShort`                                           | -                                                                                                                                                                                                                                                                                                        |
| UC19       | ED-21, UI-22, UI-23, ED-24, FI-25, FI-27        | NF-01, NF-04             | Diagramma di Sequenza: Modifica Prenotazione<br>Mockup: PrenotazioneSezione, DialogPrenotazione               | `PrenotazioneSezione.apri`, `DialogPrenotazione.salva`, `PrenotazioneArchivio.edit`                                                                                 | -                                                                                                                                                                                                                                                                                                        |
| UC20       | FI-17, UI-22, UI-23, ED-24                      | NF-01, NF-04             | Diagramma di Sequenza: Eliminazione Prenotazione<br>Mockup: PrenotazioneSezione, DialogConfermaElPrenotazioni | `PrenotazioneSezione.elimina`, `DialogConfermaElPrenotazioni`, `PrenotazioneArchivio.removeSerie`                                                                   | -                                                                                                                                                                                                                                                                                                        |
| UC21       | FI-41                                           |                          | Mockup: PrenotazioneSezione                                                                                   | `PrenotazioneSezione.aggiorna`, `PrenotazioneSezione.azzeraFiltri`                                                                                                  | -                                                                                                                                                                                                                                                                                                        |

# Diagramma dei casi d'uso

## Gestione Aule

![Diagramma dei casi d'uso: Gestione Aule](./casidusoUML/diagramAule.drawio.png)

## Gestione Docenti

![Diagramma dei casi d'uso: Gestione Docenti](./casidusoUML/diagramDocenti.drawio.png)

## Gestione Prenotazioni

![Diagramma dei casi d'uso: Gestione Prenotazioni](./casidusoUML/diagramPrenotazioni.drawio.png)

## Intersecazioni tra i diagrammi

![Diagramma dei casi d'uso: Intersecazioni tra i diagrammi](./casidusoUML/diagramCrossover.drawio.png)
