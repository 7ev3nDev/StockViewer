# 📈 StockViewer
**StockViewer** è un’applicazione scritta in Java, utilizzando come interfaccia grafica Swing e FlatLaf, che permette di:
* 🔍 **Ricercare** titoli azionari (azioni, ETF, indici) tramite il loro nome;
* 📊 **Visualizzare** i dettagli e l’andamento storico di un titolo grazie alla libreria JFreeChart;
* 💹 **Analizzare graficamente** i prezzi di chiusura su intervalli di tempo personalizzabili;
* 🌐 **Recuperare i dati** in modo dinamico tramite le API pubbliche di Yahoo Finance;
* 💾 **Esportare** i dati di un’azione in formato XML grazie a JAXB.

## 1️⃣ Creazione del progetto Maven

Per creare il progetto, sono stati seguiti questi passaggi:

1. Aprire il proprio IDE (nel mio caso IntelliJ Idea);
2. Creare un nuovo progetto Java selezionando Maven come Build System e compilando gli altri campi;
4. Aggiungere le librerie necessarie al progetto nel `pom.xml`:

```xml
<dependencies>
    <!-- OkHttp per richieste HTTP -->
    <dependency>
        <groupId>com.squareup.okhttp3</groupId>
        <artifactId>okhttp</artifactId>
        <version>4.12.0</version>
    </dependency>

    <!-- Jakarta XML Bind API -->
    <dependency>
        <groupId>jakarta.xml.bind</groupId>
        <artifactId>jakarta.xml.bind-api</artifactId>
        <version>4.0.2</version>
    </dependency>

    <!-- Implementazione JAXB (GlassFish) -->
    <dependency>
        <groupId>org.glassfish.jaxb</groupId>
        <artifactId>jaxb-runtime</artifactId>
        <version>4.0.6</version>
    </dependency>

    <!-- JSON parsing -->
    <dependency>
        <groupId>org.json</groupId>
        <artifactId>json</artifactId>
        <version>20240303</version>
    </dependency>

    <!-- JFreeChart per i grafici -->
    <dependency>
        <groupId>org.jfree</groupId>
        <artifactId>jfreechart</artifactId>
        <version>1.5.4</version>
    </dependency>
    
    <!-- Opzionale: FlatLaf per il tema scuro -->
    <dependency>
        <groupId>com.formdev</groupId>
        <artifactId>flatlaf</artifactId>
        <version>3.6.2</version>
    </dependency>
</dependencies>
```

---

## 2️⃣ Librerie utilizzate e il loro scopo

### 🧩 jakarta.xml.bind
- API ufficiale per **serializzazione e deserializzazione XML** in Java (JAXB).
- Permette di convertire oggetti Java in XML e viceversa usando annotazioni (`@XmlRootElement`, `@XmlElement`).
- **Uso nel progetto:** esportazione dell’oggetto `Azione` in XML tramite tasto “Esporta XML”.

### 🧩 `org.glassfish.jaxb`

* **Implementazione concreta di Jakarta XML Bind**.
* Senza GlassFish JAXB, la libreria Jakarta da sola non può eseguire marshalling/unmarshalling.
* Serve per far funzionare correttamente JAXB nel runtime.

### 🧩 `com.squareup.okhttp3`

* Libreria moderna per gestire **connessioni HTTP/HTTPS**.
* Gestisce: timeout, header, caching, autenticazione, richieste GET/POST.
* **Uso nel progetto:** in `QueryUtil.java` per chiamata alle API di Yahoo Finance.
### 🧩 `org.json`

* Libreria leggera per il **parsing e la gestione di dati JSON**.
* Permette di convertire stringhe JSON in oggetti Java (`JSONObject`, `JSONArray`).
* **Uso nel progetto:** lettura e parsing delle risposte delle API Yahoo Finance in `QueryUtil.java`.

### 🧩 `com.formdev.flatlaf`

* Libreria per **Look and Feel moderno e scuro** in Java Swing.
* Offre temi come `FlatDarculaLaf` per una GUI elegante e coerente.
* **Uso nel progetto:** impostazione del tema dark all’avvio in `Main.java`.

### 🧩 `org.jfree.chart`

* Libreria per creare **grafici interattivi in Java**.
* Supporta grafici a barre, linee, e serie temporali con personalizzazione dei colori.
* **Uso nel progetto:** grafico dei prezzi di chiusura delle azioni in `Visualizza.java`.

---

## 3️⃣ Descrizione delle classi

1. **Main.java**: avvio GUI (`Ricerca.java`) e impostazione tema dark (`FlatDarculaLaf`).
2. **Ricerca.java**: finestra principale:
    * Campo di testo per query
    * Bottone “Cerca”
    * Lista dei risultati
    * Doppio click → apre `Visualizza.java` con grafico dell’azione
3. **Visualizza.java**: mostra:
    * Nome, simbolo, borsa, valuta, prezzo attuale
    * Grafico dei prezzi di chiusura
    * Range temporale selezionabile
    * Esportazione dati contenuti nella classe `Azioni.java` in un file XML
4. **QueryUtil.java**: gestione chiamate HTTP + parsing JSON all'oggetto `Azione.java`.
5. **Azione.java**: modello dati con prezzi, date e metadati dell’azione.

---

