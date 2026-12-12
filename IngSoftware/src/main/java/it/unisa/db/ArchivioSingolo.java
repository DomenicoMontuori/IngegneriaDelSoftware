package it.unisa.db;

import it.unisa.exception.ConflictsEccezione;
import it.unisa.exception.ErroreEccezione;

/**
 * Rappresentazione di una tabella in un database
 * Fornisce le più generiche funzioni per interagire con essa.
 * È implementato da {@link AulaArchivio}, {@link DocenteArchivio} e {@link PrenotazioneArchivio}.
 * @param <T> Classe descrittiva del tipo della tabella a cui la classe si lega
 */
public interface ArchivioSingolo<T> {
    /**
     * Inserisce il parametro preso nella tabella associata
     * 
     * È possibile inserire solo un oggetto il cui identificativo non sia presente in tabella
     * 
     * @param obj Ciò che va inserito in tabella
     * @pre {@code obj != null}
     * @post Se il risultato non è {@code null} il valore è stato correttamente inserito nella tabella, altrimenti è invariata.
     * @return Il parametro inserito, {@code null} se l'inserimento fallisce
     * @throws ErroreEccezione Se la connessione è chiusa, se si verifica un conflitto {@link ConflictsEccezione} o se una query è sbagliata
     */
    T insert(T obj) throws ErroreEccezione;
    /**
     * Modifica il parametro cercandolo nella tabella associata
     * 
     * È possibile modificare solo un oggetto il cui identificativo trovi riscontro in tabella
     * 
     * @pre {@code obj != null}
     * @post Se il risultato non è {@code null} il valore è stato correttamente modificato nella tabella, altrimenti è invariata.
     * @param obj Ciò che va modificato in tabella
     * @return Il parametro modificato, {@code null} se la modifica fallisce
     * @throws ErroreEccezione Se la connessione è chiusa o se una query è sbagliata
     */
    T edit(T obj) throws ErroreEccezione;
    /**
     * Elimina il parametro dalla tabella associata
     * 
     * @pre {@code obj != null}
     * @post Se il risultato non è {@code null} il valore è stato correttamente rimosso nella tabella, altrimenti è invariata.
     * @param obj Ciò che si vuole rimuovere
     * @return Il parametro rimosso, {@code obj} se era stato già rimosso, {@code null} se la rimozione fallisce
     * @throws ErroreEccezione Se la connessione è chiusa o se una query è sbagliata
     */
    T remove(T obj) throws ErroreEccezione;
    /**
     * Ritorna la collezione degli elementi salvata nella tabella
     * @return la collezione degli elementi salvata nella tabella
     * @throws ErroreEccezione Se la connessione è chiusa o se una query è sbagliata
     */
    Iterable<T> getAll() throws ErroreEccezione;
}
