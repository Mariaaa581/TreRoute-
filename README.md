<p align="center"><img src="Documenti/immagini/LogoViavai.png" width="180px" alt="Logo di Viavai"></p>

<h1 align="center">Viavai</h1>

<p align="center"><b>Carpooling per i tragitti di ogni giorno: stessa strada, spese divise.</b></p>

<p align="center">Progetto del corso di Ingegneria del Software · A.A. 2026/2027 · Università degli Studi di Bergamo</p>

---

## L'idea

Molte persone fanno ogni mattina la stessa strada da sole in macchina, mentre altre la fanno con i mezzi pubblici o cercano un passaggio. Le app che esistono già, come BlaBlaCar, sono pensate per viaggi lunghi e occasionali. **Viavai** è un'applicazione web di carpooling per i tragitti brevi e ripetuti, come casa-università o casa-lavoro, pensata per l'area di Bergamo.

Viavai deve restare una condivisione delle spese e non un servizio a pagamento: per questo il prezzo che un conducente può chiedere ha un limite massimo, calcolato dall'app come **km × 0,20 € ÷ persone in auto** (conducente compreso). Per esempio, da Seriate a Dalmine (14 km) con 3 passeggeri il massimo è (14 × 0,20) ÷ 4 = 0,70 €.

## Come funziona

1. Il **conducente** pubblica un passaggio ricorrente: zona di partenza e di arrivo, orario, giorni della settimana, posti disponibili e prezzo.
2. Il **passeggero** cerca un passaggio sulla sua strada e chiede un posto.
3. Il conducente **accetta o rifiuta** la richiesta.
4. Tutti e due ricevono una **notifica** quando cambia lo stato della prenotazione.

## La prima versione

- registrazione e accesso, scegliendo il ruolo di conducente o di passeggero
- pubblicazione di passaggi ricorrenti, con controllo automatico del prezzo massimo
- ricerca dei passaggi e richiesta di un posto
- accettazione o rifiuto delle richieste
- notifiche quando cambia lo stato di una prenotazione
- interfaccia in italiano e in inglese, utilizzabile anche dal telefono

Non fanno parte della prima versione: i pagamenti dentro l'app (il passeggero paga il conducente in contanti), il GPS in tempo reale, un'app mobile nativa e i servizi esterni di mappe.

## Tecnologie previste

| Cosa | Con cosa |
|---|---|
| Applicazione web | Java, Spring Boot, pagine JSP |
| Sicurezza e API | Spring Security, API REST |
| Dati | database H2 (incluso nel progetto) con Spring Data JPA |
| Build e IDE | Maven, Eclipse |
| Test e qualità | JUnit 5, Mockito, JaCoCo, StanIDE|
| Modellazione | StarUML 5, con generazione del codice Java |
| Lavoro di squadra | Git, GitHub, issue e Kanban board |

## Documentazione

| Documento | Cosa contiene |
|---|---|
| [Project plan](Documenti/ProjectPlan.md) | modello di sviluppo, organizzazione, rischi, tempi e regole del progetto |
| [Documentazione](Documenti/Documentazione.md) | introduzione, gestione del progetto, requisiti, design, testing e manutenzione |
| [Diagrammi UML](Documenti/uml) | i progetti StarUML, con la descrizione di ogni diagramma |

## Come lavoriamo

- Lavoriamo per **sprint**, con un modello incrementale e iterativo: requisiti, modello e dati, servizi, interfaccia e test.
- Ogni attività è una **issue**, con una scheda sulla board Kanban di GitHub Projects.
- Il branch `main` contiene solo versioni che funzionano. Ogni funzionalità del codice si sviluppa in un branch e entra con una **pull request** controllata da un'altra di noi.
- I commit dicono cosa abbiamo scritto o aggiornato.

## A che punto siamo

*Aggiornato il 31/12/2026.*

| Sprint | Contenuto | Stato |
|---|---|---|
| 1 | Requisiti | fatto |
| 2 | Modello e dati | in corso: classi, utenti, passaggi, zone e prezzo sono fatti; utenti e veicoli passano dal database, passaggi, prenotazioni e notifiche sono ancora solo in memoria |
| 3 | Servizi | in corso: passaggi, prenotazioni, notifiche, registrazione e accesso sono fatti; mancano le API REST e la scadenza automatica delle richieste |
| 4 | Interfaccia e test | in corso (scadenza 20/12): ci sono 12 pagine e 357 test, manca la pagina per chiedere un posto |

Lo stato di ogni attività si vede dalla board del progetto e dalle issue.

**Cosa c'è già**

- **Requisiti e diagrammi**: i requisiti e i diagrammi dei casi d'uso, delle classi, dei package, dei componenti, di sequenza, di comunicazione, delle attività e della macchina a stati della prenotazione.
- **`VVI_core`** (la logica, senza pagine web): utenti con il ruolo di conducente o di passeggero, pubblicazione, ricerca e annullamento dei passaggi con il controllo del prezzo massimo, zone e distanze, prenotazioni (richiesta, accettazione, rifiuto, annullamento e scadenza dopo 48 ore) e notifiche.
- **`VVI_webapp`** (le pagine, in italiano e in inglese): pagina iniziale, registrazione con la scelta del ruolo, accesso e uscita, veicoli, pubblicazione di un passaggio, ricerca e dettaglio, «I miei passaggi» con l'annullamento, richieste da accettare o rifiutare, «Le mie prenotazioni» e notifiche. Le password sono cifrate.
- **Database**: utenti e veicoli sono salvati in H2. H2 sta in memoria: quando l'applicazione si ferma si riparte dai dati di prova.
- **Test**: 357 test automatici con JUnit 5 (200 in `VVI_core` e 157 in `VVI_webapp`), tutti superati il 31/12/2026.
- **Documentazione**: introduzione, gestione del progetto, requisiti, casi di test, architettura e analisi con StanIDE.

**Cosa manca ancora**

- La pagina per chiedere un posto.
- Il database per passaggi, prenotazioni e notifiche.
- Le API REST e la scadenza automatica delle richieste rimaste senza risposta per 48 ore.
- La traduzione in inglese del testo delle notifiche.
- Nella documentazione: i diagrammi e i design pattern nel capitolo 4, e le righe dei test più recenti nel capitolo 5.
  
## Come avviare il progetto

Servono solo **Java 17** (o più recente) e **Maven**. La prima volta serve internet, perché Maven scarica le librerie. Dalla cartella principale del repository:

```bash
cd codice/VVI_core
mvn install
cd ../VVI_webapp
mvn spring-boot:run
```

Il primo comando prepara `VVI_core` ed esegue i suoi test, il secondo avvia l'applicazione. Poi apri http://localhost:8080 nel browser. Per fermare l'applicazione premi `Ctrl+C`.

All'avvio l'applicazione carica le distanze tra le zone e alcuni dati di prova (NFR.6). Per provarla si può accedere come conducente con `conducente@viavai.example` o come passeggero con `passeggero@viavai.example`, con la password `viavai2026`.

Per eseguire i test e produrre il report di copertura (JaCoCo) basta `mvn verify` dentro la cartella di ciascun progetto: il report è in `target/site/jacoco/index.html`.

## Struttura del repository

<pre>
.
├── codice
│   ├── VVI_core                 logica di Viavai: utenti, passaggi, prenotazioni, notifiche e i loro test
│   └── VVI_webapp               applicazione web: pagine JSP, registrazione e accesso
├── Documenti
│   ├── ProjectPlan.md           project plan
│   ├── Viavai_ProjectPlan.pdf   project plan in PDF
│   ├── Documentazione.md        documentazione del progetto
│   ├── Distanze_zone.csv        distanze in km tra le 10 zone (da verificare)
│   ├── immagini                 logo e immagini dei diagrammi
│   └── uml                      progetti StarUML e descrizione dei diagrammi
└── README.md
</pre>

## Il team

| Nome | GitHub |
|---|---|
| Meriame Benantar | [Mariaaa581](https://github.com/Mariaaa581) |
| Zineb Machal | [zinebmachal04](https://github.com/zinebmachal04) |
| Zineb Chakraoui | [zinebchakraoui](https://github.com/zinebchakraoui) |

Docente: prof. Angelo Gargantini · Esercitatrice: Silvia Bonfanti
