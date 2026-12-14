# Doxygen

```sh
doxygen Doxyfile
```

Se involontariamente cambiate il doxyfile, riscaricatelo da un commit vecchio di github

# Esecuzione dei test

### 1. Test unitari standard (JUnit)
Per eseguire tutti i test unitari (escludendo quelli dell'interfaccia grafica), lanciare dalla cartella radice del progetto:

```bash
mvn test
```

---

### 2. Test dell'interfaccia grafica (TestFX)
Per avviare i test automatici sulla UI (`InterfacciaTest`), eseguire:

```bash
mvn -Pgui-tests "-Dtest=InterfacciaTest" "-Dtest.gui=true" "-Dprism.order=sw" test
```

#### Dettaglio dei parametri
* **`-Pgui-tests`**: attiva il profilo Maven configurato per i test dell'interfaccia grafica.
* **`-Dtest=InterfacciaTest`**: esegue esclusivamente la classe di test della UI.
* **`-Dtest.gui=true`**: abilita l'esecuzione dei test annotati con `@EnabledIfSystemProperty`.
* **`-Dprism.order=sw`**: forza il rendering software di JavaFX (utile per evitare problemi grafici o di accelerazione hardware).