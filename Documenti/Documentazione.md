<br><br>
<img src="immagini/LogoViavai.png" width="200px" align="left" style="margin-right:60px">

<p align="center" style="margin:20px">Documentazione del progetto Viavai, un'applicazione web di carpooling per gli spostamenti quotidiani brevi, che mette in contatto passeggeri e conducenti che fanno la stessa strada ogni giorno, per dividere le spese del viaggio.</p>

Sviluppato da:

- Meriame Benantar, 1087369
- Zineb Machal, 1100565
- Zineb Chakraoui, 1086381

<br clear="left">

Corso di Ingegneria del Software, A.A. 2026/2027, Università degli Studi di Bergamo.<br>
Docente: prof. Angelo Gargantini. Esercitatrice: Silvia Bonfanti.

Storico delle versioni:

| Versione | Modifiche |
|---|---|
| 0.1 | Struttura del documento con i capitoli |
| 0.2 | Aggiunti introduzione, gestione del progetto, raccolta dei requisiti e requisiti funzionali |
| 0.3 | Aggiunto il glossario con le definizioni dei termini principali |
| 0.4 | Completati i requisiti dell'interfaccia e non funzionali, la qualità del software e la sigla NFR |
| 0.5 | Aggiornati le zone (10, su tutta la provincia), gli stati della prenotazione (5) |
| 0.6 | Aggiornati la ricerca dei passaggi (FUN.9) e i casi senza posti liberi (FUN.10, FUN.11); aggiunta la conferma di presenza come could have (FUN.16) |
| 0.7 | Aggiunti nel capitolo 5 i casi di test dell'utente (TC.1–23) e del login (TC.24–38) |
| 0.8 | Aggiunti nel capitolo 5 i casi di test dei passaggi, delle zone e del prezzo massimo (TC.39–114) |
| 0.9 | Aggiunti nel capitolo 5 i casi di test delle prenotazioni e delle notifiche (TC.115–187) |
| 0.10 | Aggiornata nel capitolo 5 la copertura dei test (5.2) con i package ride e booking, i numeri di VVI_webapp e il nuovo screenshot del report |
| 0.11 | Aggiunta nel capitolo 4 la sezione 4.2.2 (livelli e package) con la figura dell'analisi di StanIDE |
| 0.12 | Aggiunta nel capitolo 6 la sezione 6.1.1 con le misure del codice fatte con StanIDE |

# INDICE
0. [Definizioni e abbreviazioni](#definizioni-e-abbreviazioni)
1. [Introduzione](#1-introduzione)
2. [Gestione del progetto](#2-gestione-del-progetto)
3. [Requisiti](#3-requisiti)
4. [Design](#4-design)
5. [Testing](#5-testing)
6. [Manutenzione](#6-manutenzione)


## Definizioni e abbreviazioni

| Termine | Significato |
|---|---|
| Visitatore | Chi usa Viavai senza avere un account. Può solo cercare i passaggi e registrarsi. |
| Utente registrato | Chi ha un account e ha scelto se essere conducente o passeggero. |
| Conducente | Utente registrato che offre un passaggio con la sua auto e decide chi accettare. |
| Passeggero | Utente registrato che cerca un passaggio e chiede un posto al conducente. |
| Passaggio | Il viaggio che un conducente offre: da una zona di partenza a una di arrivo, a una certa ora e in certi giorni della settimana. Si pubblica una volta sola e vale ogni settimana. |
| Prenotazione | La richiesta di un posto su un passaggio. Ha uno stato: richiesta, confermata, rifiutata, annullata o scaduta. |
| Zona | Una delle 10 aree in cui è divisa la provincia di Bergamo (per esempio Seriate, Dalmine o Treviglio), che si usa come partenza o arrivo. Per ogni coppia di zone salviamo la distanza in km. |
| Prezzo massimo | Il prezzo più alto che il conducente può chiedere a ogni passeggero. Lo calcoliamo come km × 0,20 € ÷ persone in auto, conducente compreso. |
| Posti offerti | I posti che il conducente mette a disposizione su un passaggio. Al massimo sono i posti dell'auto meno uno, perché uno è il suo. |
| Posti liberi | I posti offerti che non sono ancora stati presi da una prenotazione confermata. Si contano per tutto il passaggio. |
| Condivisione delle spese | Il passeggero rimborsa al conducente una parte delle spese del viaggio, ma il conducente non ci deve guadagnare. |

| Abbreviazione | Significato |
|---|---|
| FUN | Requisito funzionale |
| GUI | Requisito dell'interfaccia grafica |
| MDA | Model Driven Architecture |


## 1. Introduzione
#### 1.1 Viavai
Viavai è un'applicazione web di carpooling per i tragitti brevi che si fanno tutti i giorni, come casa-università o casa-lavoro. Mette in contatto conducenti e passeggeri che fanno la stessa strada ogni giorno, così che possano dividersi le spese del viaggio.

**Perché Viavai.** L'idea nasce dalla nostra esperienza di studentesse pendolari: molte persone fanno ogni mattina la stessa strada da sole in macchina, mentre altre la fanno con i mezzi pubblici o cercano un passaggio. Le app che esistono già, come BlaBlaCar, sono pensate soprattutto per viaggi lunghi e occasionali, non per i tragitti brevi e ripetuti.

**Il committente.** Il progetto è customer-driven. Il committente è immaginario: il mobility manager dell'Università di Bergamo, cioè chi si occupa di come studenti e personale raggiungono le sedi. Ci ha spiegato che il parcheggio della sede di Dalmine è spesso pieno e che molti studenti arrivano da soli in auto dagli stessi comuni. Per questo ci chiede un'app per far condividere il viaggio ai pendolari.

**Un vincolo importante.** Viavai deve restare un servizio di condivisione delle spese e non diventare un servizio di trasporto a pagamento. Per questo il prezzo che un conducente può chiedere ha un limite massimo, calcolato dall'applicazione (vedi FUN.6 e FUN.7).

**L'utente tipo.** È uno studente o un giovane lavoratore che fa ogni giorno lo stesso tragitto. Per esempio Marco, 24 anni, studia Ingegneria a Dalmine e parte ogni mattina da Seriate: vorrebbe spendere meno di benzina dividendo il viaggio con altri studenti che fanno la sua stessa strada.

**La prima versione.** È pensata per l'area di Bergamo e permette di:

- registrarsi e accedere, scegliendo il ruolo di passeggero o di conducente;
- pubblicare un passaggio ricorrente (partenza, arrivo, orario, giorni della settimana, posti disponibili, prezzo);
- cercare un passaggio e richiedere un posto;
- accettare o rifiutare le richieste, da parte del conducente;
- controllare in automatico che il prezzo non superi il massimo;
- ricevere notifiche quando cambia lo stato di una prenotazione;
- usare l'interfaccia in italiano e in inglese.

**Cosa non facciamo.** Abbiamo deciso di lasciare fuori dalla prima versione i pagamenti dentro l'app (il passeggero paga il conducente direttamente, in contanti), il GPS in tempo reale durante il viaggio, un'app mobile nativa (Viavai è un'applicazione web, che però si adatta anche allo schermo del telefono) e i servizi esterni di mappe.

**Le zone.** Non usando le mappe, non calcoliamo le distanze in modo dinamico. Abbiamo diviso la provincia di Bergamo in 10 zone (Bergamo, Seriate, Dalmine, Treviglio, Romano di Lombardia, Albino, Zogno, Ponte San Pietro, Clusone e Sarnico) e salviamo la distanza in km tra ogni coppia di zone, cioè 45 distanze. Da questa distanza parte il calcolo del prezzo massimo. La tabella è nel file `Documenti/Distanze_zone.csv`.

Il 31/12/2026 abbiamo controllato su Google Maps (percorso in auto) le distanze che erano ancora stime.

#### 1.2 Struttura del documento
Questo documento raccoglie tutta la documentazione del progetto, tranne il project plan, che è un documento a parte. Come nel documento del ventilatore polmonare visto a lezione, inizia con le definizioni e le abbreviazioni usate ed è diviso in sei capitoli:

- **Definizioni e abbreviazioni:** i termini principali (per esempio passaggio, prenotazione, zona) e le sigle usate (FUN, GUI, NFR, MDA).
- **1. Introduzione:** cos'è Viavai e come è organizzato questo documento.
- **2. Gestione del progetto:** il ciclo di vita del software che abbiamo scelto, come gestiamo il codice con Git e GitHub e come ci organizziamo come team.
- **3. Requisiti:** come abbiamo raccolto i requisiti e l'elenco dei requisiti funzionali, dell'interfaccia e non funzionali, con la qualità del software.
- **4. Design:** i diagrammi UML, l'architettura del software e i design pattern usati.
- **5. Testing:** i casi di test e la copertura dei test.
- **6. Manutenzione:** il refactoring fatto durante il progetto.

Ogni requisito ha un identificativo (FUN.1, GUI.1, NFR.1) e nelle tabelle sono indicati i requisiti da cui dipende, così ognuno si può ritrovare nel design e nei test.

## 2. Gestione del progetto
#### 2.1 Ciclo di vita del software

Abbiamo scelto un modello di sviluppo incrementale e iterativo, organizzato in quattro sprint.

È incrementale perché ogni sprint aggiunge una parte del sistema, e alla fine di ognuno abbiamo una versione che funziona, anche se incompleta. È iterativo perché non chiudiamo una fase per sempre: quando il codice cambia, aggiorniamo anche i requisiti, i diagrammi e i documenti. Ci è sembrato adatto anche perché Spring Boot, JSP e Spring Security sono nuovi per noi: con una versione funzionante a ogni sprint ci accorgiamo presto dei problemi.

Non abbiamo scelto un modello completamente agile perché il corso chiede una documentazione completa (requisiti, diagrammi UML, architettura, test), che non vogliamo lasciare alla fine. Per questo i primi due sprint sono quelli più dedicati a requisiti, modellazione e progettazione.

Gli sprint seguono l'ordine in cui costruiamo il sistema: 1) requisiti, 2) modello e dati (classi e database), 3) servizi (logica, accesso e API REST), 4) interfaccia e test, con il completamento della documentazione.

Seguiamo in parte anche l'approccio MDA visto a lezione: dal diagramma delle classi in StarUML generiamo una prima versione delle classi Java, che poi completiamo a mano.

#### 2.2 Configuration management

Usiamo Git e GitHub per tenere tutto il lavoro sotto controllo di versione. Il repository è condiviso con i docenti (gli account garganti e silviabonfanti), e per le dipendenze del codice usiamo Maven.

Nel repository ci sono i documenti (cartella Documenti), con le immagini dei diagrammi (immagini) e i progetti StarUML (uml). Il project plan e questa documentazione hanno uno storico delle versioni all'inizio del file: ogni nuova versione viene salvata con un commit che spiega cosa è cambiato, e grazie a GitHub possiamo sempre tornare a una versione precedente se qualcosa va storto.

**Regole per i commit e i branch**

Il branch main contiene solo versioni che funzionano. Ogni nuova funzionalità del codice si sviluppa in un branch separato, e prima di entrare in main la pull request viene controllata da almeno un'altra di noi. La documentazione la scriviamo in Markdown direttamente su GitHub, un pezzo alla volta, con un commit per ogni parte.

I messaggi dei commit dicono in modo chiaro cosa è stato fatto, e nella descrizione scriviamo cosa abbiamo scritto o aggiornato. Se un lavoro ha una issue, scriviamo il suo numero nel commit (per esempio #3), così il commit compare nella issue. Facciamo commit e push spesso, almeno una volta al giorno quando lavoriamo, per non perdere lavoro.

Il codice generato da StarUML lo teniamo, dove possibile, separato da quello scritto a mano, e lo rigeneriamo solo dopo aver fatto commit delle modifiche, per non sovrascrivere il lavoro fatto a mano.

**Gestione delle modifiche**

Quando vogliamo cambiare qualcosa, per esempio un requisito o il project plan, seguiamo questi passi:

1. Proposta: chi vuole la modifica apre una issue su GitHub, spiegando cosa vuole cambiare e perché.
2. Valutazione: ne parliamo insieme e la approviamo solo se è necessaria e rispetta i requisiti, considerando anche quanto tempo richiede e quali parti già fatte tocca.
3. Implementazione: la modifica si fa seguendo le regole di sopra, e insieme al codice aggiorniamo anche la documentazione, i diagrammi e i test collegati.
4. Versione: il commit spiega cosa è cambiato e, se serve, cambiamo il numero di versione del documento.

**Issue e Kanban board**

Per organizzarci usiamo le issue e la Kanban board di GitHub Projects. Ogni attività è una issue, con una sola scheda sulla board, assegnata a chi la prende in carico. Le etichette sono bug, enhancement, documentation e question, più una di priorità (must have, should have, could have). Le colonne della board sono: must have, in progress, verifica e test, done e could have.

#### 2.3 Organizzazione del team

Siamo in tre: Meriame Benantar, Zineb Machal e Zineb Chakraoui. Non abbiamo una gerarchia e non abbiamo ruoli fissi: lavoriamo tutte su tutte le parti del progetto (requisiti, diagrammi, codice, test e documentazione), un po' come in un team agile. Ognuna di noi fa a turno l'analista, la progettista, la sviluppatrice e la tester.

All'inizio di ogni sprint decidiamo insieme le attività e ognuna prende quelle che riesce a fare in quel momento. Per i requisiti e per i diagrammi ci siamo divise le parti (vedi il capitolo 3 e il README della cartella uml), ma poi controlliamo tutte il lavoro delle altre, così all'orale sappiamo spiegare tutto. Il diagramma delle classi lo facciamo insieme, perché è la base di tutto. Il lavoro di ognuna si vede dalla cronologia dei commit e dalle issue su GitHub.

Per i requisiti il nostro riferimento è il committente, cioè il mobility manager immaginario dell'Università di Bergamo, e a turno una di noi fa la sua parte. Per tutto il resto il riferimento sono i docenti del corso, che approvano il progetto. 

Per comunicare usiamo un gruppo WhatsApp, con cui ci organizziamo giorno per giorno. Le discussioni su una singola attività le scriviamo nei commenti della issue, e quando serve decidere qualcosa insieme facciamo una breve videochiamata. Non abbiamo riunioni fisse ogni settimana.

Secondo le indicazioni del corso ognuna dovrebbe dedicare al progetto circa 30-40 ore, quindi in totale prevediamo tra le 90 e le 120 ore.

## 3. Requisiti
#### 3.1 Raccolta dei requisiti
La raccolta dei requisiti segue il processo visto a lezione: elicitazione, specifica, validazione e negoziazione con il committente. Lo ripetiamo a ogni sprint.

**Il committente.** Il committente è immaginario: il mobility manager dell'Università di Bergamo, cioè chi si occupa di come studenti e personale raggiungono le sedi. Ci ha spiegato che il parcheggio della sede di Dalmine è spesso pieno e che molti studenti arrivano da soli in auto dagli stessi comuni. Per questo chiede un'app per far condividere il viaggio ai pendolari, a patto che resti una condivisione delle spese e non un servizio a pagamento. A turno una di noi fa la parte del committente.

**Come abbiamo raccolto i requisiti.**

- interviste al committente e scenari d'uso, che poi sono diventati i casi d'uso (vedi sezione 4.1);
- la nostra esperienza di studentesse pendolari;
- il confronto con app già esistenti, come BlaBlaCar;
- brainstorming tra di noi.

Per evitare ambiguità abbiamo preparato un glossario con i termini principali (vedi "Definizioni e abbreviazioni").

**Priorità.** Usiamo il metodo MoSCoW:

- *Must have:* i requisiti FUN.1–13, tutti i requisiti dell'interfaccia (GUI) e quelli non funzionali (NFR).
- *Should have:* FUN.14 e FUN.15, cioè l'annullamento di un passaggio e la scadenza delle richieste.
- *Could have:* FUN.16, cioè la conferma di presenza del passeggero. La facciamo solo se avanza tempo.
- *Won't have:* cose che abbiamo valutato ma che non faremo: i pagamenti dentro l'app (il passeggero paga il conducente direttamente, in contanti), il GPS in tempo reale durante il viaggio, un'app mobile nativa e i servizi esterni di mappe.

Le idee nuove vanno sulla board come *could have* e non entrano nella prima versione.

**Validazione.** Alla fine di ogni sprint il committente rilegge i requisiti e li approva.

#### 3.2 Requisiti funzionali

##### 3.2.1 Registrazione e accesso

| ID | Requisito / Motivazione | Dipende da |
|---|---|---|
| FUN.1 | Il visitatore deve poter registrarsi inserendo nome, cognome, email e password. L'email non può essere già usata da un altro utente.<br>*Motivazione:* per offrire o prenotare un passaggio serve un account personale, e l'email permette di riconoscere l'utente. | – |
| FUN.2 | Durante la registrazione l'utente deve scegliere il proprio ruolo: conducente o passeggero. Un utente ha un solo ruolo.<br>*Motivazione:* il ruolo decide cosa può fare: il conducente pubblica i passaggi, il passeggero li prenota. | FUN.1 |
| FUN.3 | L'utente registrato deve poter accedere con email e password.<br>*Motivazione:* proteggere i dati e le prenotazioni di ogni utente. | FUN.1 |
| FUN.4 | Il conducente deve registrare almeno un veicolo indicando modello, targa e numero di posti.<br>*Motivazione:* il numero di posti limita i passaggi che può pubblicare e le prenotazioni che può accettare. | FUN.2 |

##### 3.2.2 Passaggi e prezzo

| ID | Requisito / Motivazione | Dipende da |
|---|---|---|
| FUN.5 | Il conducente deve poter pubblicare un passaggio ricorrente indicando il veicolo (uno dei suoi), zona di partenza, zona di arrivo, orario, almeno un giorno della settimana, numero di posti offerti e prezzo. Può aggiungere facoltativamente punto d'incontro, note, pedaggi e bagagli.<br>*Motivazione:* i pendolari fanno lo stesso tragitto ogni giorno, quindi il passaggio si pubblica una volta sola per tutti i giorni scelti. | FUN.4 |
| FUN.6 | Il sistema deve calcolare il prezzo massimo per persona e per viaggio come distanza in km tra le due zone × 0,20 € ÷ numero di persone in auto (posti offerti più il conducente), arrotondato per difetto al centesimo.<br>*Esempio:* da Seriate a Dalmine (14 km) con 3 posti offerti il massimo è (14 × 0,20) ÷ 4 = 0,70 €.<br>*Motivazione:* Viavai deve restare una condivisione delle spese e non un servizio a pagamento. Il valore di 0,20 € al km è vicino al più basso delle tabelle ACI per un'auto piccola. | FUN.5 |
| FUN.7 | Il sistema non deve permettere di pubblicare un passaggio con un prezzo superiore al prezzo massimo e deve mostrare il limite al conducente. Un prezzo uguale al massimo è accettato. Il prezzo non può essere negativo.<br>*Motivazione:* è una richiesta del committente: il conducente non deve guadagnare dal passaggio. | FUN.6 |
| FUN.8 | Il numero di posti offerti di un passaggio deve essere almeno 1 e non può superare i posti del veicolo meno uno. Per esempio, con un'auto da 5 posti se ne possono offrire al massimo 4.<br>*Motivazione:* il conducente occupa un posto, e un passaggio senza posti disponibili non serve a nessuno. | FUN.4, FUN.5 |

##### 3.2.3 Prenotazioni e notifiche

| ID | Requisito / Motivazione | Dipende da |
|---|---|---|
| FUN.9 | Il visitatore e il passeggero devono poter cercare i passaggi indicando zona di partenza, zona di arrivo, giorno della settimana e orario. La ricerca non usa una data precisa. Il sistema mostra al massimo due passaggi con almeno un posto libero, dall'orario cercato in poi e in ordine di orario: il primo è il più vicino e il secondo è il primo che parte almeno 30 minuti dopo il primo (30 minuti esatti vanno bene). Se non c'è nessun passaggio, la pagina lo dice.<br>*Motivazione:* trovare un passaggio sulla propria strada, anche prima di registrarsi, e avere poche alternative chiare tra cui scegliere. | FUN.5 |
| FUN.10 | Il passeggero registrato deve poter richiedere un posto su un passaggio scegliendo i giorni della settimana. Il sistema accetta la richiesta solo se il passaggio ha ancora un posto libero e crea la prenotazione nello stato "richiesta". Se i posti sono finiti, la prenotazione non viene creata e la pagina mostra un errore chiaro.<br>*Motivazione:* il conducente decide chi accettare, e non si può chiedere un posto che non c'è. | FUN.3, FUN.9 |
| FUN.11 | Il conducente deve poter accettare o rifiutare una richiesta. Prima di accettare, il sistema controlla che ci sia ancora un posto libero e, se la richiesta è accettata, lo toglie dai posti liberi.  Se i posti sono già finiti, l'errore compare al conducente e la richiesta resta «richiesta». <br>*Motivazione:* nel frattempo il posto può essere stato preso da un altro passeggero. | FUN.10 |
| FUN.12 | Il passeggero deve poter annullare una sua prenotazione prima della partenza; il posto torna libero.<br>*Motivazione:* i programmi possono cambiare, e il posto liberato può essere preso da altri. | FUN.10 |
| FUN.13 | Il sistema deve avvisare il conducente e il passeggero ogni volta che cambia lo stato di una prenotazione, e ogni utente registrato deve poter vedere le proprie notifiche.<br>*Motivazione:* entrambi devono sapere subito se il viaggio è confermato o annullato. | FUN.10 |
| FUN.14 | Il conducente deve poter annullare un passaggio pubblicato; il sistema annulla tutte le prenotazioni collegate e avvisa i passeggeri.<br>*Motivazione:* il conducente può avere un imprevisto e i passeggeri devono saperlo subito. | FUN.5, FUN.13 |
| FUN.15 | Se il conducente non accetta né rifiuta una richiesta entro 48 ore, il sistema porta la prenotazione nello stato "scaduta" e avvisa il passeggero.<br>*Motivazione:* una richiesta senza risposta non deve bloccare il passeggero, che dopo la scadenza può cercare un altro passaggio. | FUN.10, FUN.13 |
| FUN.16 | *(Could have: non è nella prima versione.)* Il passeggero deve confermare al conducente la propria presenza entro 30 minuti prima della partenza. La conferma vale per la prossima partenza, cioè la prossima data in cui capita uno dei giorni prenotati, e va rifatta ogni volta. Se il passeggero non conferma, il sistema avvisa il conducente e il passeggero deve comunque la sua parte, da pagare in contanti: nell'app non ci sono pagamenti, quindi non ci sono rimborsi.<br>*Motivazione:* il conducente deve sapere in tempo se il passeggero viene, e un posto prenotato e non usato non deve pesare solo su di lui. | FUN.11, FUN.13 |

#### 3.3 Requisiti dell'interfaccia

| ID | Requisito / Motivazione | Dipende da |
|---|---|---|
| GUI.1 | L'interfaccia è in italiano e in inglese: l'utente può cambiare lingua da qualsiasi pagina e tutti i testi dell'interfaccia compaiono nella lingua scelta (non quelli scritti dagli utenti, come le note di un passaggio).<br>*Motivazione:* è prevista nella prima versione e permette di usare Viavai anche a chi non parla italiano. | – |
| GUI.2 | Tutte le pagine si possono usare da uno schermo di telefono (larghezza di 360 pixel) senza scorrere in orizzontale.<br>*Motivazione:* Viavai è un'applicazione web e non un'app mobile, ma si deve poter usare anche dal telefono. | – |
| GUI.3 | La prima pagina presenta Viavai e porta alla ricerca, alla registrazione e all'accesso.<br>*Motivazione:* chi arriva per la prima volta deve capire subito cosa può fare. | FUN.1, FUN.3, FUN.9 |
| GUI.4 | Le zone di partenza e di arrivo si scelgono da un elenco, nella pubblicazione e nella ricerca.<br>*Motivazione:* le distanze sono salvate solo tra le zone dell'elenco, e così non ci sono errori di scrittura. | FUN.5, FUN.9 |
| GUI.5 | Nella pagina di pubblicazione, accanto al prezzo, c'è il prezzo massimo consentito per le zone e i posti scelti, prima di inviare il modulo.<br>*Motivazione:* il conducente vede il limite subito e non scopre l'errore dopo. | FUN.6, FUN.7 |
| GUI.6 | Quando un'operazione non è permessa (prezzo troppo alto, nessun posto libero, email già usata, email o password sbagliate) la pagina spiega il motivo, nella lingua scelta, senza cancellare i dati già inseriti.<br>*Motivazione:* l'utente deve capire cosa è andato storto e correggerlo senza ricominciare. | FUN.1, FUN.3, FUN.7, FUN.10 |
| GUI.7 | La ricerca mostra, per ogni passaggio, zona di partenza, zona di arrivo, orario, giorni, posti liberi e prezzo.<br>*Motivazione:* il passeggero confronta i passaggi a colpo d'occhio. | FUN.9 |
| GUI.8 | La pagina di dettaglio di un passaggio mostra anche punto d'incontro, note, pedaggi e bagagli, se il conducente li ha indicati.<br>*Motivazione:* sono informazioni facoltative che servono solo a chi guarda quel passaggio da vicino. | FUN.5, FUN.9 |
| GUI.9 | Il passeggero ha una pagina "Le mie prenotazioni" con, per ognuna, il passaggio e lo stato (richiesta, confermata, rifiutata, annullata o scaduta), e il pulsante per annullarla.<br>*Motivazione:* il passeggero deve sapere a che punto è ogni richiesta. | FUN.10, FUN.12, FUN.15 |
| GUI.10 | Il conducente ha una pagina "Richieste" con le richieste in attesa per i suoi passaggi e i pulsanti Accetta e Rifiuta.<br>*Motivazione:* il conducente trova tutte le richieste in un solo posto. | FUN.11 |
| GUI.11 | Le notifiche sono in una pagina dedicata, dalla più recente alla meno recente.<br>*Motivazione:* ognuno può rivedere cosa è cambiato nelle sue prenotazioni. | FUN.13 |
| GUI.12 | Dopo la registrazione, la pubblicazione di un passaggio, la richiesta di un posto e l'accettazione o il rifiuto di una richiesta c'è una pagina di conferma.<br>*Motivazione:* l'utente capisce che l'azione è andata a buon fine. | FUN.1, FUN.5, FUN.10, FUN.11 |
| GUI.13 | Il conducente ha una pagina per registrare il suo veicolo (modello, targa, posti) e un elenco dei suoi passaggi, da cui può annullarne uno.<br>*Motivazione:* senza questa pagina non si potrebbero usare le funzioni sul veicolo e sull'annullamento di un passaggio. | FUN.4, FUN.14 |

#### 3.4 Requisiti non funzionali

Questi requisiti vengono dal project plan (sezioni 4, 9 e 11) e da quello che chiede il corso.

| ID | Requisito / Motivazione | Dipende da |
|---|---|---|
| NFR.1 | Il progetto si avvia con Java e Maven: si scarica il repository e si avvia il progetto Maven. Un README spiega come fare.<br>*Motivazione:* all'esame portiamo un portatile, e deve partire anche su un computer diverso dal nostro. | – |
| NFR.2 | Non usiamo servizi esterni (server, Docker, mappe): il database è H2, dentro l'applicazione.<br>*Motivazione:* lo chiede il corso. | – |
| NFR.3 | Un passaggio con un prezzo sopra il massimo non viene mai salvato, nemmeno chiamando l'API REST.<br>*Motivazione:* se il controllo fosse solo nelle pagine, si potrebbe aggirare. | FUN.7 |
| NFR.4 | Registrazione e accesso usano Spring Security. Ognuno vede e modifica solo i suoi passaggi e le prenotazioni che lo riguardano.<br>*Motivazione:* i dati di ogni utente devono essere protetti. | FUN.3 |
| NFR.5 | Il codice ha tre livelli (pagine JSP, logica, accesso ai dati) ed è diviso in due progetti Eclipse, `VVI_core` e `VVI_webapp`. I package non hanno cicli.<br>*Motivazione:* il prefisso `VVI_` lo chiede il corso, e senza cicli il codice è più facile da mantenere. | – |
| NFR.6 | Alla partenza della demo ci sono già le 10 zone della provincia di Bergamo con le distanze in km, qualche utente e qualche passaggio.<br>*Motivazione:* senza le distanze non si calcola il prezzo massimo, e servono per i test di sistema. | FUN.6 |
| NFR.7 | Il codice segue le convenzioni Java di Oracle (nomi, 4 spazi, Javadoc per classi, interfacce e metodi pubblici), con i package sotto `it.unibg.viavai` e senza percorsi assoluti del nostro computer.<br>*Motivazione:* così il codice è leggibile da tutte e funziona su qualsiasi computer. | – |
| NFR.8 | Per i log usiamo Log4j2.<br>*Motivazione:* ce lo consiglia il corso. | – |
#### 3.5 Qualità del software
Le qualità che ci interessano di più sono quattro. Per ognuna diciamo come la verifichiamo.

| Qualità | Come la verifichiamo |
|---|---|
| Correttezza: il prezzo non supera mai il massimo (NFR.3) | Con test JUnit sul calcolo del prezzo: prezzo uguale al limite, appena sopra il limite e distanza zero. |
| Usabilità: l'app è semplice da usare anche dal telefono (GUI.2) | La proviamo sul browser del telefono fin dall'inizio e nei test di sistema. |
| Manutenibilità: livelli e package senza cicli (NFR.5, NFR.7) | Con SonarLint e PMD, e con alcune metriche del codice nella relazione finale (per una piccola parte anche la complessità di McCabe). |
| Portabilità: parte su qualsiasi computer con Java e Maven (NFR.1) | La proviamo su un secondo computer prima della consegna. |

Facciamo tre tipi di test: di unità (soprattutto sui servizi, con Mockito al posto del database), di integrazione (sugli endpoint REST e sulle pagine, con H2 in memoria) e di sistema, usando noi l'applicazione con dati di esempio. Con JaCoCo misuriamo la copertura e puntiamo al 60-70% dei servizi, ma non c'è un controllo automatico. Come controlliamo le modifiche prima di unirle è scritto nella sezione 2.2.

## 4. Design
#### 4.1 Diagrammi UML

I diagrammi descrivono Viavai da punti di vista diversi. I file StarUML sono nella cartella [uml](uml), e in [uml/README.md](uml/README.md) ogni diagramma è spiegato nel dettaglio.

##### 4.1.1 Casi d'uso
Chi usa l'applicazione (Guest, Registered user, Passenger e Driver) e che cosa può fare.

![Diagramma dei casi d'uso](immagini/UseCase.png)

##### 4.1.2 Classi
Le classi dei package `user`, `ride` e `booking` e le loro relazioni.

![Diagramma delle classi](immagini/Class_Viavai.png)

##### 4.1.3 Attività
Il percorso di una prenotazione, dalla ricerca del passaggio fino alla conferma o all'annullamento.

![Diagramma delle attività](immagini/Activity_Viavai.png)

##### 4.1.4 Macchina a stati
Gli stati di una prenotazione e come si passa dall'uno all'altro.

![Diagramma di macchina a stati](immagini/StateMachine_Booking.png)

##### 4.1.5 Sequenza
La richiesta di un posto e l'accettazione, messaggio per messaggio.

![Diagramma di sequenza](immagini/Sequence_Booking.png)

##### 4.1.6 Comunicazione
Come collaborano gli oggetti, dalla registrazione all'accettazione di un posto.

![Diagramma di comunicazione](immagini/Communication_Viavai.png)

##### 4.1.7 Componenti
I componenti di `VVI_webapp` e `VVI_core` e le parti esterne. L'API REST e la scadenza automatica delle richieste sono previste, ma non ancora nel codice.

![Diagramma dei componenti](immagini/Component_Viavai.png)

##### 4.1.8 Package
I package dei due moduli e quali usano quali.

![Diagramma dei package](immagini/Package_Viavai.png)

#### 4.2 Architettura del software

##### 4.2.2 Vista dei livelli e dei package

Dentro `VVI_core` le dipendenze vanno in una sola direzione: `ride` usa `user` (per il conducente e il veicolo), `booking` usa `ride` (per il passaggio e il suo stato) e `user`, e `user` non usa nessun altro package. Quindi non ci sono cicli (NFR.5). Per esempio `ride` non conosce `booking`: quando un conducente annulla un passaggio (FUN.14), il controller chiama prima `RideService.cancelRide` e poi `BookingService.cancelAllForRide` (TC.151), così `ride` non deve dipendere da `booking`. Tra i due progetti la dipendenza è una sola: `VVI_webapp` usa `VVI_core`, e nessuna classe di `VVI_core` conosce una classe di `VVI_webapp`.

La figura seguente è la vista *Composition* di StanIDE, il plugin di Eclipse che abbiamo usato per analizzare il codice di produzione dei due progetti (`VVI_core` e `VVI_webapp`, cartelle `src/main/java`, senza i test). Ogni freccia va dal package che usa a quello che viene usato. Alle dipendenze di `VVI_core` appena descritte si aggiunge il package `web` di `VVI_webapp`, che usa `booking`, `ride` e `user`. Il package `it.unibg.viavai`, con la sola classe `ViavaiApplication`, non ha frecce. Nessuna freccia torna indietro, quindi anche in questa analisi non ci sono cicli (NFR.5).

![Vista Composition di StanIDE: i cinque package e le dipendenze tra loro](immagini/StanIDE_Composition.png)

*Vista Composition di StanIDE sul codice di produzione di `VVI_core` e `VVI_webapp` (analisi del 23/12/2026). Il numero su ogni freccia è calcolato da StanIDE.*

| Livello | Dove sta | A che punto siamo |
|---|---|---|
| Pagine | `VVI_webapp`: pagine JSP, controller, sicurezza e lingua | Ci sono la pagina iniziale, l'accesso e la registrazione, in italiano e in inglese. Le altre pagine sono previste. |
| Logica | `VVI_core`: package `user`, `ride` e `booking` | Fatta, con i dati in memoria: utenti, passaggi, prezzo massimo, prenotazioni e notifiche. |
| Accesso ai dati | Spring Data JPA con H2 | Previsto: H2 e JPA sono già configurati, ma non ci sono ancora né entità né repository. |

Le regole dell'applicazione (il prezzo massimo, i posti liberi, gli stati delle prenotazioni, la scadenza delle richieste) stanno tutte nel livello della logica, non nelle pagine. Per questo valgono in qualsiasi modo si arrivi al servizio: da una pagina o, in futuro, dall'API REST. Per esempio un passaggio con un prezzo sopra il massimo viene rifiutato da `RideService` e non viene salvato (NFR.3, TC.96).

Due esempi del percorso di una richiesta:

- **Registrazione (FUN.1).** Il browser invia il modulo a `RegistrationController`, con i dati in `RegistrationForm`. Il controller cifra la password con il `PasswordEncoder` della sicurezza e chiama `UserService.register`. Se va bene, manda l'utente alla pagina di accesso. Se i dati non vanno, mostra di nuovo il modulo con l'errore, scritto nella lingua scelta.
- **Richiesta di un posto (FUN.10, FUN.13).** `BookingService.requestSeat` crea la prenotazione, nello stato `REQUESTED`, e avvisa gli osservatori. `NotificationService`, che `CoreConfig` ha registrato, crea una notifica per il passeggero e una per il conducente. Le pagine per questo percorso sono previste, mentre i servizi ci sono già e sono provati dai test.

Poiché `VVI_core` non conosce Spring, i suoi test sono test di unità normali, senza server né database; `VVI_webapp` ha i suoi test con Spring (capitolo 5).

#### 4.3 Design del software e design pattern
*Da completare.*


## 5. Testing

#### 5.1 Casi di test

I test li scriviamo con JUnit 5 e stanno nella cartella `src/test/java` di ogni progetto, nello stesso package della classe che provano. Ogni caso di test ha un ID (`TC.n`, dove TC sta per *test case*, cioè caso di test), il metodo di test che lo esegue, il risultato che ci aspettiamo e il requisito che controlla. L'ultima colonna è l'esito dell'ultima esecuzione.

Per ora abbiamo i test di unità sulle classi dei package `it.unibg.viavai.user`, `it.unibg.viavai.ride` e `it.unibg.viavai.booking` del progetto `VVI_core`. Ogni classe ha la sua classe di test, con lo stesso nome più `Test` (per esempio `UserServiceTest`). In `VVI_webapp` ci sono i test del login (package `it.unibg.viavai.web`) e `ViavaiApplicationTests`, che controlla che l'applicazione parta e non prova un requisito, quindi non è in tabella. Ecco i test di `Vehicle` (classe di test `VehicleTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.1 | `creaUnVeicoloConModelloTargaEPosti` | Si crea un veicolo con modello "Fiat Panda", targa "AB123CD" e 5 posti. | Modello, targa e posti sono quelli inseriti. L'identificativo è `null`, perché il veicolo non è ancora salvato nel database. | FUN.4 | Passato |
| TC.2 | `accettaUnVeicoloConDuePosti` | Si crea un veicolo con 2 posti, il minimo. | Il veicolo viene creato e ha 2 posti. | FUN.8 | Passato |
| TC.3 | `rifiutaUnVeicoloConUnSoloPosto` | Si crea un veicolo con 1 posto. | Il costruttore lancia `IllegalArgumentException`. | FUN.8 | Passato |

Un veicolo deve avere almeno 2 posti: uno è del conducente e almeno uno deve restare da offrire (FUN.8). Per questo TC.2 e TC.3 provano il limite: con 2 posti il veicolo è valido, con 1 posto no.

Ecco i test dei due ruoli, `PassengerRole` e `DriverRole` (classi di test `PassengerRoleTest` e `DriverRoleTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.4 | `ilPasseggeroPuoPrenotareUnPassaggio` | Si chiede a un passeggero se può prenotare un passaggio. | `canBookRides()` restituisce `true`. | FUN.2 | Passato |
| TC.5 | `ilPasseggeroNonPuoPubblicareUnPassaggio` | Si chiede a un passeggero se può pubblicare un passaggio. | `canPublishRides()` restituisce `false`. | FUN.2 | Passato |
| TC.6 | `ilConducentePuoPubblicareUnPassaggio` | Si chiede a un conducente se può pubblicare un passaggio. | `canPublishRides()` restituisce `true`. | FUN.2 | Passato |
| TC.7 | `ilConducenteNonPuoPrenotareUnPassaggio` | Si chiede a un conducente se può prenotare un passaggio. | `canBookRides()` restituisce `false`. | FUN.2 | Passato |
| TC.8 | `ilConducenteAppenaCreatoNonHaVeicoli` | Si crea un conducente senza aggiungere veicoli. | L'elenco dei veicoli è vuoto. | FUN.4 | Passato |
| TC.9 | `ilConducenteAggiungeUnVeicolo` | Si aggiunge a un conducente un veicolo "Fiat Panda" con targa "AB123CD" e 5 posti. | L'elenco dei veicoli del conducente contiene solo quel veicolo. | FUN.4 | Passato |
| TC.10 | `ilConducenteNonAccettaUnVeicoloNullo` | Si aggiunge a un conducente un veicolo `null`. | Il metodo lancia `IllegalArgumentException`. | FUN.4 | Passato |

Il ruolo decide cosa può fare l'utente (FUN.2): il passeggero prenota i passaggi ma non li pubblica, il conducente li pubblica ma non li prenota. Il conducente ha anche i suoi veicoli (FUN.4); un veicolo `null` viene rifiutato (TC.10).

Ecco i test di `User` (classe di test `UserTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.11 | `creaUnUtenteConNomeCognomeEmailEPassword` | Si crea un utente con nome "Anna", cognome "Bianchi", email "anna@example.com" e password "segreta". | Nome, cognome, email e password sono quelli inseriti. L'identificativo è `null`, perché l'utente non è ancora salvato nel database, e il ruolo è `null`, perché non è ancora stato scelto. | FUN.1 | Passato |
| TC.12 | `unUtenteConRuoloDiConducenteEUnConducente` | A un utente si assegna il ruolo di conducente. | `isDriver()` restituisce `true` e `isPassenger()` restituisce `false`. | FUN.2 | Passato |
| TC.13 | `unUtenteConRuoloDiPasseggeroEUnPasseggero` | A un utente si assegna il ruolo di passeggero. | `isPassenger()` restituisce `true` e `isDriver()` restituisce `false`. | FUN.2 | Passato |
| TC.14 | `unUtenteSenzaRuoloNonEConducenteNePasseggero` | Si controlla un utente a cui non è stato assegnato nessun ruolo. | `isDriver()` e `isPassenger()` restituiscono entrambi `false`. | FUN.2 | Passato |
| TC.15 | `cambiandoRuoloRestaUnSoloRuolo` | A un utente conducente si assegna il ruolo di passeggero. | Il nuovo ruolo sostituisce il vecchio: l'utente è un passeggero e non più un conducente. | FUN.2 | Passato |

Un utente ha un solo ruolo (FUN.2): per questo TC.15 controlla che un nuovo ruolo prenda il posto del vecchio.

Ecco i test di `UserService` (classe di test `UserServiceTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.16 | `registraUnUtenteConIlRuoloScelto` | Si registra un utente scegliendo il ruolo di passeggero. | Il servizio restituisce lo stesso utente, che ora è un passeggero. | FUN.1, FUN.2 | Passato |
| TC.17 | `ritrovaUnUtenteRegistratoDallEmail` | Si registra un utente conducente e poi lo si cerca con la sua email. | Il servizio restituisce quell'utente. | FUN.1 | Passato |
| TC.18 | `laRicercaPerEmailIgnoraMaiuscoleEMinuscole` | Si registra l'utente "anna@example.com" e lo si cerca scrivendo "ANNA@Example.com". | Il servizio restituisce lo stesso utente. | FUN.1 | Passato |
| TC.19 | `nonTrovaUnUtenteNonRegistrato` | Si cerca un'email che nessun utente ha registrato. | Il servizio restituisce `null`. | FUN.1 | Passato |
| TC.20 | `rifiutaUnaSecondaRegistrazioneConLaStessaEmail` | Si registra un secondo utente con un'email già usata. | Il servizio lancia `IllegalArgumentException`. | FUN.1 | Passato |
| TC.21 | `rifiutaLaStessaEmailScrittaConMaiuscoleDiverse` | Si registra un utente con "Anna@Example.com" quando "anna@example.com" è già usata. | Il servizio lancia `IllegalArgumentException`. | FUN.1 | Passato |
| TC.22 | `rifiutaUnaRegistrazioneSenzaRuolo` | Si registra un utente senza dare il ruolo (`null`). | Il servizio lancia `IllegalArgumentException`: ogni utente deve scegliere un ruolo. | FUN.2 | Passato |
| TC.23 | `aggiungeUnVeicoloAlConducente` | Con il servizio si aggiunge a un conducente un veicolo "Fiat Panda" con targa "AB123CD" e 5 posti. | L'elenco dei veicoli del conducente contiene solo quel veicolo. | FUN.4 | Passato |

L'email non può essere già usata da un altro utente (FUN.1) e non distinguiamo le maiuscole dalle minuscole: "Anna@Example.com" e "anna@example.com" sono la stessa email. TC.20 e TC.21 provano i due casi.

Ecco i test del login, nel progetto `VVI_webapp` (package `it.unibg.viavai.web`). Cominciamo da `ViavaiUserDetailsService`, la classe che dice a Spring Security chi è un utente di Viavai (classe di test `ViavaiUserDetailsServiceTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.24 | `trovaUnUtenteRegistratoDallEmail` | Si registra un utente passeggero con email "anna@example.com" e una password già cifrata, poi lo si cerca con quell'email. | Il servizio restituisce i dati dell'utente: il nome utente è l'email e la password è quella cifrata. | FUN.3 | Passato |
| TC.25 | `ilPasseggeroHaIlPermessoDiPasseggero` | Si cerca un utente registrato come passeggero. | L'unico permesso dell'utente è `ROLE_PASSENGER`. | FUN.2, NFR.4 | Passato |
| TC.26 | `ilConducenteHaIlPermessoDiConducente` | Si cerca un utente registrato come conducente. | L'unico permesso dell'utente è `ROLE_DRIVER`. | FUN.2, NFR.4 | Passato |
| TC.27 | `cercaLEmailSenzaDistinguereMaiuscoleEMinuscole` | Si registra l'utente "anna@example.com" e lo si cerca scrivendo "ANNA@Example.com". | Il servizio trova lo stesso utente, con nome utente "anna@example.com". | FUN.1, FUN.3 | Passato |
| TC.28 | `conUnEmailNonRegistrataLanciaUsernameNotFoundException` | Si cerca un'email che nessun utente ha registrato. | Il servizio lancia `UsernameNotFoundException`. | FUN.3 | Passato |
| TC.29 | `ilServizioNonDaPermessiAChiNonHaUnRuolo` | Si toglie il ruolo (`null`) a un utente registrato e poi lo si cerca. | L'elenco dei permessi dell'utente è vuoto. | FUN.2, NFR.4 | Passato |

L'email non distingue le maiuscole dalle minuscole, come in FUN.1 (TC.27). La password non la controlla questa classe ma Spring Security.

Ecco i test di `LoginSecurityTest`: provano le regole di sicurezza e l'accesso con `MockMvc`, che simula le richieste del browser. Prima di ogni test c'è un utente registrato, "anna@example.com", con la password "segreta" cifrata con BCrypt.

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.30 | `laPaginaDiAccessoSiVedeSenzaAccedere` | Senza aver fatto l'accesso, si chiede la pagina `/login`. | La risposta è 200 (tutto bene) e la pagina è "login". | FUN.3 | Passato |
| TC.31 | `laPaginaInizialeSiVedeSenzaAccedere` | Senza aver fatto l'accesso, si chiede la pagina iniziale `/`. | La risposta è 200 (tutto bene). | NFR.4, GUI.3 | Passato |
| TC.32 | `unaPaginaRiservataPortaAllaPaginaDiAccesso` | Senza aver fatto l'accesso, si chiede la pagina `/prenotazioni`, che è riservata. | Il server risponde con un reindirizzamento alla pagina di accesso (`http://localhost/login`). | FUN.3, NFR.4 | Passato |
| TC.33 | `conEmailEPasswordGiusteSiAccede` | Si fa l'accesso con l'email "anna@example.com" e la password giusta. | L'utente risulta autenticato con quell'email e viene mandato alla pagina iniziale (`/`). | FUN.3 | Passato |
| TC.34 | `lEmailSiPuoScrivereAncheConLeMaiuscole` | Si fa l'accesso scrivendo l'email "ANNA@Example.com" e la password giusta. | L'utente risulta autenticato come "anna@example.com". | FUN.1, FUN.3 | Passato |
| TC.35 | `conLaPasswordSbagliataNonSiAccede` | Si fa l'accesso con l'email giusta e la password "sbagliata". | L'utente non è autenticato e il server lo manda a `/login?error`. | FUN.3, GUI.6 | Passato |
| TC.36 | `conUnEmailNonRegistrataNonSiAccede` | Si fa l'accesso con l'email "nessuno@example.com", che nessuno ha registrato. | L'utente non è autenticato e il server lo manda a `/login?error`. | FUN.3, GUI.6 | Passato |

La pagina iniziale e quella di accesso le vedono tutti (TC.30 e TC.31), le altre solo chi ha fatto l'accesso (TC.32). Il messaggio "Email o password non corrette." (GUI.6) non è controllato da un test automatico.

Ecco i test di `PagineJspTest`: accendono un server vero (Tomcat, su una porta scelta a caso) e chiedono le pagine come farebbe un browser. Servono perché `MockMvc` non apre davvero le pagine JSP.

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.37 | `laPaginaDiAccessoSiVedeConLaForm` | Si chiede `/login` al server vero, senza aver fatto l'accesso. | La risposta è 200 e la pagina contiene i campi `email`, `password` e `_csrf` (il codice che protegge la form da richieste false). | FUN.3, NFR.4 | Passato |
| TC.38 | `laPaginaInizialeSiVedeSenzaAccedere` | Si chiede la pagina iniziale `/` al server vero, senza aver fatto l'accesso. | La risposta è 200 e la pagina contiene la scritta "Benvenuto in Viavai". | GUI.3 | Passato |

Esecuzione del 14/12/2026 con JUnit in Eclipse su `VVI_webapp`: 16 test eseguiti (i 15 della tabella e `ViavaiApplicationTests`), 0 falliti, 0 con errori.

I test del package `it.unibg.viavai.ride`, sempre in `VVI_core`. Cominciamo da `Zone`, cioè la zona da cui si parte o in cui si arriva (classe di test `ZoneTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.39 | `laZonaRicordaIlSuoNome` | Si crea la zona "Seriate". | Il nome e la scritta della zona (`toString()`) sono "Seriate". L'identificativo è `null`, perché la zona non è ancora salvata nel database. | FUN.5 | Passato |
| TC.40 | `ilNomeSiPulisceDagliSpaziAllInizioEAllaFine` | Si crea una zona con il nome "  Dalmine " (con degli spazi prima e dopo). | Il nome della zona è "Dalmine". | FUN.5 | Passato |
| TC.41 | `unNomeVuotoONulloNonVaBene` | Si crea una zona con il nome `null`, vuoto ("") o fatto di soli spazi ("   "). | Il costruttore lancia `IllegalArgumentException` in tutti e tre i casi. | FUN.5 | Passato |
| TC.42 | `dueZoneConLoStessoNomeSonoLaStessaZona` | Si confrontano due zone "Seriate", poi una zona "Seriate" con una zona "Dalmine" e con `null`. | Le due zone "Seriate" sono uguali e hanno lo stesso `hashCode()`. "Seriate" e "Dalmine" sono diverse e una zona non è uguale a `null`. | FUN.9 | Passato |

Una zona si riconosce dal nome (TC.42): la ricerca (FUN.9) trova un passaggio se la zona cercata e quella del passaggio hanno lo stesso nome. Gli spazi prima e dopo il nome si tolgono (TC.40), così "Dalmine " e "Dalmine" non diventano due zone diverse.

I test di `ZoneDistance`, la distanza in chilometri tra due zone (classe di test `ZoneDistanceTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.43 | `laDistanzaRicordaLeDueZoneEIChilometri` | Si crea la distanza tra "Seriate" e "Dalmine" di 14 km. | La distanza restituisce le due zone e 14 km. | FUN.6 | Passato |
| TC.44 | `senzaUnaDelleDueZoneLanciaUnErrore` | Si crea una distanza senza la zona di partenza (`null`) e poi una senza la zona di arrivo (`null`). | Il costruttore lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.45 | `iChilometriNonPossonoMancareNeEssereNegativi` | Si crea una distanza con i chilometri `null` e poi una con -0,1 km. | Il costruttore lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.46 | `zeroChilometriVanno` | Si crea una distanza di 0 km. | La distanza viene creata e ha 0 km. | FUN.6 | Passato |

I test di `ZoneDistanceTable`, la tabella con le distanze tra le zone (classe di test `ZoneDistanceTableTest`). Prima di ogni test la tabella viene caricata con due distanze, "Seriate"–"Dalmine" di 14 km e "Bergamo"–"Seriate" di 7 km, e dopo ogni test viene svuotata:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.47 | `trovaLaDistanzaTraDueZone` | Si chiede la distanza tra "Seriate" e "Dalmine". | La tabella restituisce 14 km. | FUN.6, NFR.6 | Passato |
| TC.48 | `laDistanzaValeNeiDueSensi` | Si chiede la distanza da "Dalmine" a "Seriate" e da "Seriate" a "Bergamo", cioè le due coppie nel senso opposto a come sono state caricate. | La tabella restituisce 14 km e 7 km. | FUN.6, NFR.6 | Passato |
| TC.49 | `traUnaZonaESeStessaLaDistanzaEZero` | Si chiede la distanza tra "Seriate" e "Seriate". | La tabella restituisce 0 km. | FUN.6 | Passato |
| TC.50 | `unaCoppiaCheNonEInTabellaLanciaUnErrore` | Si chiede la distanza tra "Bergamo" e "Dalmine", che non è in tabella. | Il metodo lancia `IllegalArgumentException`, perché senza la distanza non si può calcolare il prezzo massimo. | FUN.6, NFR.6 | Passato |
| TC.51 | `senzaUnaZonaLanciaUnErrore` | Si chiede la distanza con la zona di partenza `null` e poi con quella di arrivo `null`. | Il metodo lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.52 | `caricareDiNuovoSostituisceLeDistanzeDiPrima` | Si carica un nuovo elenco che contiene solo la distanza "Bergamo"–"Dalmine" di 10,5 km. | La tabella trova la distanza "Bergamo"–"Dalmine" (10,5 km) e non trova più quella "Seriate"–"Dalmine": per quella il metodo lancia `IllegalArgumentException`. | NFR.6 | Passato |
| TC.53 | `lElencoDaCaricareNonPuoEssereNulloNeAvereValoriNulli` | Si carica un elenco `null` e poi un elenco che contiene un valore `null`. | Il metodo lancia `IllegalArgumentException` in tutti e due i casi. | NFR.6 | Passato |
| TC.54 | `laTabellaEUnicaPerTuttaLApplicazione` | Si chiede la tabella con `getInstance()` due volte. | Si ottiene sempre lo stesso oggetto. | NFR.6 | Passato |

La tabella è una sola per tutta l'applicazione (design pattern Singleton, TC.54). La distanza vale nei due sensi (TC.48) e tra una zona e se stessa è zero (TC.49). Se una coppia di zone non è in tabella, il prezzo massimo non si può calcolare e il metodo lo dice con un errore (TC.50). Il caricamento delle distanze della demo dal file `Documenti/Distanze_zone.csv` (NFR.6) non è ancora fatto: per ora la tabella si riempie con il metodo `load`.

I test di `CostSharingPricingStrategy`, la regola del prezzo massimo (classe di test `CostSharingPricingStrategyTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.55 | `calcolaIlPrezzoMassimoDelloEsempioDelRequisitoFun6` | Si calcola il prezzo massimo per 14 km con 4 persone in auto (3 posti offerti più il conducente). | Il prezzo massimo è 0,70 €, cioè (14 × 0,20) ÷ 4. | FUN.6 | Passato |
| TC.56 | `arrotondaPerDifettoAlCentesimo` | Si calcola il prezzo massimo per 7 km con 3 persone in auto. | Il prezzo massimo è 0,46 €: (7 × 0,20) ÷ 3 = 0,4666… e si arrotonda per difetto, non a 0,47 €. | FUN.6 | Passato |
| TC.57 | `conDistanzaZeroIlPrezzoMassimoEZero` | Si calcola il prezzo massimo per 0 km con 4 persone in auto. | Il prezzo massimo è 0,00 €. | FUN.6 | Passato |
| TC.58 | `conUnaPersonaSolaNonSiDivide` | Si calcola il prezzo massimo per 10 km con una persona sola in auto. | Il prezzo massimo è 2,00 €, perché non c'è nessuno con cui dividere la spesa. | FUN.6 | Passato |
| TC.59 | `ilCostoAlChilometroSiPuoCambiare` | Si crea la regola con un costo di 0,30 € al chilometro, invece di 0,20 €, e si calcola il prezzo massimo per 10 km con 2 persone in auto. | Il prezzo massimo è 1,50 €. | FUN.6 | Passato |
| TC.60 | `iChilometriNonPossonoMancareNeEssereNegativi` | Si calcola il prezzo massimo con i chilometri `null` e poi con -1 km. | Il metodo lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.61 | `inAutoCEAlmenoUnaPersona` | Si calcola il prezzo massimo per 14 km con 0 persone in auto e poi con -1 persone. | Il metodo lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.62 | `ilCostoAlChilometroNonPuoMancareNeEssereNegativo` | Si crea la regola con un costo al chilometro `null` e poi di -0,20 €. | Il costruttore lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |

Il prezzo massimo è chilometri × 0,20 € ÷ persone in auto, arrotondato per difetto al centesimo (FUN.6). TC.55 è l'esempio del requisito (da Seriate a Dalmine, 14 km, 3 posti offerti: 0,70 €). TC.56 prova l'arrotondamento: il centesimo che avanza si butta via, così il prezzo non supera mai il limite. La regola sta in una classe a parte, `CostSharingPricingStrategy`, che realizza l'interfaccia `PricingStrategy` (design pattern Strategy): se il calcolo cambia basta una regola nuova e il resto del codice non si tocca (TC.59 e TC.92).

I test di `RideBuilder`, che costruisce un passaggio e controlla i dati (classe di test `RideBuilderTest`). Quasi sempre c'è un conducente con una "Fiat Panda" da 5 posti e un passaggio da Seriate a Dalmine alle 7:30, il lunedì e il mercoledì, con 3 posti offerti a 0,70 €:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.63 | `creaUnPassaggioConTuttiIDatiObbligatori` | Si costruisce il passaggio con tutti i dati obbligatori: conducente, veicolo, zone di partenza e di arrivo, orario, giorni, posti offerti e prezzo. | Il passaggio ha esattamente i dati inseriti. | FUN.5 | Passato |
| TC.64 | `ilNuovoPassaggioEAttivoEHaTuttiIPostiLiberi` | Si guarda lo stato di un passaggio appena costruito. | Lo stato è `ACTIVE` (attivo), i posti liberi sono 3, quanti quelli offerti, e l'identificativo è `null`, perché il passaggio non è ancora salvato nel database. | FUN.5 | Passato |
| TC.65 | `iDatiFacoltativiSonoVuotiSeNonSiIndicano` | Si costruisce un passaggio senza punto d'incontro, note, pedaggi e bagagli. | I quattro dati facoltativi sono `null`. | FUN.5 | Passato |
| TC.66 | `iDatiFacoltativiSiSalvano` | Si costruisce un passaggio con punto d'incontro "Davanti alla stazione", note "Parto puntuale", pedaggi "Nessuno" e bagagli "Solo zaini". | Il passaggio ricorda i quattro dati inseriti. | FUN.5 | Passato |
| TC.67 | `iGiorniDellaSettimanaSiCopianoENonSiPossonoCambiare` | Si costruisce un passaggio per il lunedì. Poi si aggiunge il venerdì all'insieme di giorni usato per costruirlo e si prova ad aggiungere il venerdì ai giorni del passaggio. | I giorni del passaggio restano solo il lunedì. Aggiungere un giorno dal passaggio lancia `UnsupportedOperationException`. | FUN.5 | Passato |
| TC.68 | `senzaConducenteOVeicoloLanciaUnErrore` | Si costruisce un passaggio senza conducente (`null`) e poi senza veicolo (`null`). | Il metodo `build()` lancia `IllegalArgumentException` in tutti e due i casi. | FUN.5 | Passato |
| TC.69 | `senzaLeDueZoneLanciaUnErrore` | Si costruisce un passaggio senza la zona di partenza (`null`) e poi senza quella di arrivo (`null`). | Il metodo `build()` lancia `IllegalArgumentException` in tutti e due i casi. | FUN.5 | Passato |
| TC.70 | `senzaOrarioOSenzaGiorniLanciaUnErrore` | Si costruisce un passaggio senza orario (`null`), poi con i giorni `null` e poi con un insieme di giorni vuoto. | Il metodo `build()` lancia `IllegalArgumentException` in tutti e tre i casi: serve almeno un giorno della settimana. | FUN.5 | Passato |
| TC.71 | `senzaPrezzoLanciaUnErrore` | Si costruisce un passaggio senza prezzo (`null`). | Il metodo `build()` lancia `IllegalArgumentException`. | FUN.5 | Passato |
| TC.72 | `ilPrezzoNonPuoEssereNegativoMaZeroVa` | Si costruisce un passaggio con un prezzo di -0,01 € e poi uno con prezzo 0. | Con -0,01 € il metodo `build()` lancia `IllegalArgumentException`. Con 0 il passaggio viene creato. | FUN.7 | Passato |
| TC.73 | `ilVeicoloDeveEssereUnoDiQuelliDelConducente` | Si costruisce un passaggio con un veicolo ("Fiat 500", targa "ZZ999ZZ") che il conducente non ha registrato. | Il metodo `build()` lancia `IllegalArgumentException`. | FUN.5 | Passato |
| TC.74 | `iPostiOffertiSonoAlmenoUno` | Si costruisce un passaggio con 0 posti offerti e poi uno con 1 posto. | Con 0 posti il metodo `build()` lancia `IllegalArgumentException`. Con 1 posto il passaggio viene creato. | FUN.8 | Passato |
| TC.75 | `iPostiOffertiNonSuperanoIPostiDelVeicoloMenoUno` | Con l'auto da 5 posti si costruisce un passaggio con 4 posti offerti e poi uno con 5. | Con 4 posti il passaggio viene creato. Con 5 il metodo `build()` lancia `IllegalArgumentException`. | FUN.8 | Passato |
| TC.76 | `conUnaAutoDaDuePostiSiOffreUnPostoSolo` | Il conducente registra anche una "Smart" da 2 posti. Con quella si costruisce un passaggio con 1 posto offerto e poi uno con 2. | Con 1 posto il passaggio viene creato. Con 2 il metodo `build()` lancia `IllegalArgumentException`. | FUN.8 | Passato |

Il passaggio non si crea con un costruttore lungo, ma un pezzo alla volta con `RideBuilder` (design pattern Builder), e `build()` rifiuta i dati sbagliati prima di creare l'oggetto. I limiti dei posti (FUN.8) sono provati da tutte e due le parti: con un'auto da 5 posti si offrono da 1 a 4 posti (TC.74 e TC.75) e con un'auto da 2 posti se ne offre uno solo (TC.76). Il prezzo massimo non lo controlla il `RideBuilder` ma `RideService` (vedi sotto): qui si controlla soltanto che il prezzo non sia negativo (TC.72).

I test di `Ride`, il passaggio con i suoi posti liberi e il suo stato (classe di test `RideTest`). In ogni test c'è un passaggio con 2 posti offerti:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.77 | `prendereUnPostoDiminuisceIPostiLiberi` | Si prende un posto del passaggio. | I posti liberi passano da 2 a 1 e i posti offerti restano 2. | FUN.11 | Passato |
| TC.78 | `senzaPostiLiberiNonSiPuoPrendereUnPosto` | Si prendono i due posti e si prova a prenderne un terzo. | Il terzo tentativo lancia `IllegalStateException` e i posti liberi restano 0. | FUN.10, FUN.11 | Passato |
| TC.79 | `liberareUnPostoAumentaIPostiLiberi` | Si prende un posto e poi lo si libera. | I posti liberi tornano a 2. | FUN.12 | Passato |
| TC.80 | `seTuttiIPostiSonoLiberiNonSiPuoLiberareUnAltroPosto` | Si libera un posto quando tutti e 2 sono già liberi. | Il metodo lancia `IllegalStateException` e i posti liberi restano 2. | FUN.12 | Passato |
| TC.81 | `annullareIlPassaggioLoPortaNelloStatoAnnullato` | Si annulla il passaggio. | Lo stato è `CANCELLED` (annullato). | FUN.14 | Passato |
| TC.82 | `annullareDueVolteIlPassaggioNonDaErrori` | Si annulla il passaggio due volte. | Il secondo annullamento non lancia nessun errore e lo stato resta `CANCELLED`. | FUN.14 | Passato |
| TC.83 | `suUnPassaggioAnnullatoNonSiPrendonoPosti` | Si annulla il passaggio e poi si prova a prendere un posto. | Il metodo lancia `IllegalStateException` e i posti liberi restano 2. | FUN.10, FUN.14 | Passato |
| TC.84 | `suUnPassaggioAnnullatoSiPossonoLiberarePosti` | Si prende un posto, si annulla il passaggio e poi si libera il posto. | I posti liberi tornano a 2: annullare un passaggio non impedisce di liberare i posti già presi, e servirà quando annulleremo anche le prenotazioni collegate. | FUN.12, FUN.14 | Passato |

Un passaggio tiene il conto dei posti liberi: prenderne uno li diminuisce e liberarne uno li aumenta, senza uscire dai limiti da 0 ai posti offerti (TC.78 e TC.80). Un passaggio annullato non accetta più richieste di posto (TC.83).

I test di `RideService`, che pubblica, cerca e annulla i passaggi (classe di test `RideServiceTest`). Prima di ogni test la tabella delle distanze contiene solo "Seriate"–"Dalmine" di 14 km e dopo ogni test viene svuotata. Se non è scritto altro, il passaggio dei test è da Seriate a Dalmine, il lunedì e il mercoledì, con 3 posti offerti. Cominciamo dal prezzo massimo:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.85 | `ilPrezzoMassimoSegueLEsempioDelRequisitoFun6` | Si chiede il prezzo massimo da Seriate a Dalmine (14 km) con 3 posti offerti. | Il prezzo massimo è 0,70 €, come nell'esempio di FUN.6. | FUN.6 | Passato |
| TC.86 | `ilPrezzoMassimoVaBeneNeiDueSensi` | Si chiede il prezzo massimo da Seriate a Dalmine e da Dalmine a Seriate, con 3 posti offerti. | Il prezzo è lo stesso nei due sensi. | FUN.6 | Passato |
| TC.87 | `conPiuPostiOffertiIlPrezzoMassimoScende` | Si chiede il prezzo massimo da Seriate a Dalmine con 1 posto offerto e poi con 4. | Con 1 posto il massimo è 1,40 € e con 4 posti è 0,56 €. | FUN.6 | Passato |
| TC.88 | `senzaPostiOffertiIlPrezzoMassimoLanciaUnErrore` | Si chiede il prezzo massimo con 0 posti offerti. | Il metodo lancia `IllegalArgumentException`. | FUN.6 | Passato |
| TC.89 | `seLaDistanzaNonEInTabellaIlPrezzoMassimoLanciaUnErrore` | Si chiede il prezzo massimo tra "Bergamo" e "Dalmine", che non sono in tabella. | Il metodo lancia `IllegalArgumentException`. | FUN.6 | Passato |
| TC.90 | `ilServizioSenzaArgomentiUsaLaTabellaUnicaELaRegolaDelleSpese` | Si crea il servizio con il costruttore senza parametri e si chiede il prezzo massimo da Seriate a Dalmine con 3 posti. | Il servizio usa la tabella unica e la regola da 0,20 € al chilometro: il massimo è 0,70 €. | FUN.6 | Passato |
| TC.91 | `ilServizioVuoleLaRegolaDeiPrezziELaTabella` | Si crea il servizio senza la regola dei prezzi (`null`) e poi senza la tabella delle distanze (`null`). | Il costruttore lancia `IllegalArgumentException` in tutti e due i casi. | FUN.6 | Passato |
| TC.92 | `siPuoCambiareLaRegolaDeiPrezzi` | Si crea il servizio con una regola diversa, che dà sempre 1,00 € come massimo. Si pubblica un passaggio a 1,00 € e poi uno a 1,01 €. | Il primo passaggio viene pubblicato. Per il secondo il servizio lancia `IllegalArgumentException`. | FUN.6, FUN.7 | Passato |

Ora la pubblicazione e il controllo del prezzo:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.93 | `pubblicaUnPassaggioConUnPrezzoSottoIlMassimo` | Si pubblica un passaggio a 0,50 €, sotto il massimo di 0,70 €. | Il servizio restituisce lo stesso passaggio e una ricerca lo trova. | FUN.5, FUN.7 | Passato |
| TC.94 | `unPrezzoUgualeAlMassimoVaBene` | Si pubblica un passaggio a 0,70 €, uguale al massimo. | Il passaggio viene pubblicato. | FUN.7 | Passato |
| TC.95 | `unPrezzoAppenaSopraIlMassimoNonVaBene` | Si pubblica un passaggio a 0,71 €, un centesimo sopra il massimo. | Il servizio lancia `IllegalArgumentException`. | FUN.7 | Passato |
| TC.96 | `unPassaggioConIlPrezzoTroppoAltoNonVieneSalvato` | Si prova a pubblicare un passaggio a 0,71 € e poi si fa una ricerca che dovrebbe trovarlo. | La pubblicazione lancia `IllegalArgumentException` e la ricerca non trova niente: il passaggio non è stato salvato. | NFR.3 | Passato |
| TC.97 | `unPrezzoZeroVaBene` | Si pubblica un passaggio gratuito, a 0 €. | Il passaggio viene pubblicato. | FUN.7 | Passato |
| TC.98 | `nonSiPubblicaDueVolteLoStessoPassaggio` | Si pubblica due volte lo stesso passaggio. | La seconda pubblicazione lancia `IllegalArgumentException`. | FUN.5 | Passato |
| TC.99 | `nonSiPubblicaUnPassaggioNullo` | Si pubblica un passaggio `null`. | Il servizio lancia `IllegalArgumentException`. | FUN.5 | Passato |

Il servizio controlla il prezzo massimo prima di salvare il passaggio (FUN.7): un prezzo uguale al massimo è accettato (TC.94), un centesimo in più no (TC.95) e un passaggio rifiutato non viene salvato (TC.96). Il controllo sta nel servizio e non nelle pagine, quindi varrà anche per l'API REST (NFR.3).

Poi la ricerca (FUN.9):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.100 | `laRicercaTrovaIlPassaggioDelGiornoEDellaTrattaCercati` | Si pubblica un passaggio delle 7:30 e si cerca da Seriate a Dalmine il lunedì dalle 7:00. | La ricerca restituisce quel passaggio. | FUN.9 | Passato |
| TC.101 | `laRicercaTrovaIlPassaggioAncheConOrarioUgualeAllaPartenza` | Si pubblica un passaggio delle 7:30 e si cerca il lunedì dalle 7:30. | La ricerca restituisce quel passaggio. | FUN.9 | Passato |
| TC.102 | `laRicercaNonMostraIPassaggiGiaPartitiRispettoAllOrarioCercato` | Si pubblica un passaggio delle 7:30 e si cerca il lunedì dalle 7:31. | La ricerca non restituisce niente. | FUN.9 | Passato |
| TC.103 | `laRicercaTieneContoDelGiornoDellaSettimana` | Si pubblica un passaggio del lunedì e del mercoledì e si cerca il martedì e poi il mercoledì. | Il martedì la ricerca non restituisce niente. Il mercoledì restituisce 1 passaggio. | FUN.9 | Passato |
| TC.104 | `laRicercaTieneContoDelleZone` | Si pubblica un passaggio da Seriate a Dalmine e si cerca da Dalmine a Seriate e poi da Bergamo a Dalmine. | In tutti e due i casi la ricerca non restituisce niente. | FUN.9 | Passato |
| TC.105 | `laRicercaSaltaIPassaggiSenzaPostiLiberi` | Si pubblica un passaggio e si prendono tutti e 3 i posti, poi si cerca. | La ricerca non restituisce niente. | FUN.9 | Passato |
| TC.106 | `laRicercaSaltaIPassaggiAnnullati` | Si pubblica un passaggio, lo si annulla e poi si cerca. | La ricerca non restituisce niente. | FUN.9, FUN.14 | Passato |
| TC.107 | `senzaPassaggiLaRicercaDaUnElencoVuoto` | Si cerca quando non c'è nessun passaggio pubblicato. | La ricerca restituisce un elenco vuoto. | FUN.9 | Passato |
| TC.108 | `laRicercaMostraAlMassimoDuePassaggiInOrdineDiOrario` | Si pubblicano tre passaggi, alle 9:00, alle 7:30 e alle 8:15, e si cerca dalle 7:00. | La ricerca restituisce solo due passaggi, in ordine di orario: quello delle 7:30 e quello delle 8:15. | FUN.9 | Passato |
| TC.109 | `ilSecondoPassaggioEIlPrimoCheParteAlmenoTrentaMinutiDopoIlPrimo` | Si pubblicano tre passaggi, alle 7:30, alle 7:45 e alle 8:30, e si cerca dalle 7:00. | La ricerca restituisce quello delle 7:30 e quello delle 8:30. Quello delle 7:45 parte solo 15 minuti dopo il primo e viene saltato. | FUN.9 | Passato |
| TC.110 | `trentaMinutiEsattiDopoIlPrimoVanno` | Si pubblicano due passaggi, alle 7:30 e alle 8:00 (30 minuti esatti dopo), e si cerca dalle 7:00. | La ricerca restituisce tutti e due. | FUN.9 | Passato |
| TC.111 | `ventinoveMinutiDopoIlPrimoNonBastano` | Si pubblicano due passaggi, alle 7:30 e alle 7:59 (29 minuti dopo), e si cerca dalle 7:00. | La ricerca restituisce solo quello delle 7:30. | FUN.9 | Passato |
| TC.112 | `laRicercaVuoleZoneGiornoEOrario` | Si cerca senza la zona di partenza, senza quella di arrivo, senza il giorno e senza l'orario (`null`). | Il servizio lancia `IllegalArgumentException` in tutti e quattro i casi. | FUN.9 | Passato |

La ricerca mostra al massimo due passaggi con un posto libero, dall'orario cercato in poi: il primo è il più vicino e il secondo è il primo che parte almeno 30 minuti dopo il primo (TC.108 e TC.109). TC.110 e TC.111 provano il limite: con 30 minuti esatti il secondo passaggio c'è, con 29 no. I passaggi annullati o senza posti liberi non compaiono (TC.105 e TC.106).

Infine l'annullamento (FUN.14):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.113 | `annullaUnPassaggioPubblicato` | Si pubblica un passaggio e lo si annulla. | Lo stato del passaggio è `CANCELLED`. | FUN.14 | Passato |
| TC.114 | `nonSiAnnullaUnPassaggioNonPubblicatoONullo` | Si annulla un passaggio che non è stato pubblicato con il servizio e poi un passaggio `null`. | Il servizio lancia `IllegalArgumentException` in tutti e due i casi. | FUN.14 | Passato |

Per ora i passaggi restano in memoria. Annullare un passaggio non annulla da solo le prenotazioni collegate: lo fa `BookingService.cancelAllForRide`, che il controller chiama dopo `cancelRide` (TC.151). Chi può annullare un passaggio (solo il suo conducente, NFR.4) lo controlleranno le pagine web.

I test del package `it.unibg.viavai.booking`, sempre in `VVI_core`. Cominciamo da `Booking`, la prenotazione di un posto con il suo stato (classe di test `BookingTest`). In ogni test c'è un passaggio con 2 posti offerti e una prenotazione per il lunedì e il mercoledì:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.115 | `laNuovaPrenotazioneEInStatoRichiesta` | Si crea una prenotazione per il lunedì e il mercoledì. | Lo stato è `REQUESTED` (richiesta). Passaggio, passeggero, giorni e momento della richiesta sono quelli inseriti. L'identificativo è `null`, perché la prenotazione non è ancora salvata nel database. | FUN.10 | Passato |
| TC.116 | `iGiorniPrenotatiNonSiModificanoDallEsterno` | Si crea una prenotazione per il lunedì. Poi si aggiunge il mercoledì all'insieme di giorni usato per crearla e si prova ad aggiungere il mercoledì ai giorni della prenotazione. | I giorni della prenotazione restano solo il lunedì. Aggiungere un giorno ai giorni della prenotazione lancia `UnsupportedOperationException`. | FUN.10 | Passato |
| TC.117 | `confermareTogliUnPostoELaPortaInConfermata` | Si conferma la prenotazione. | Lo stato è `CONFIRMED` (confermata) e i posti liberi passano da 2 a 1. | FUN.11 | Passato |
| TC.118 | `senzaPostiLiberiNonSiConfermaELaRichiestaResta` | Si prendono i due posti del passaggio e poi si prova a confermare la prenotazione. | Il metodo lancia `IllegalStateException`. Lo stato resta `REQUESTED` e i posti liberi restano 0. | FUN.11 | Passato |
| TC.119 | `suUnPassaggioAnnullatoNonSiConferma` | Si annulla il passaggio e poi si prova a confermare la prenotazione. | Il metodo lancia `IllegalStateException`. Lo stato resta `REQUESTED` e i posti liberi restano 2. | FUN.11, FUN.14 | Passato |
| TC.120 | `unaPrenotazioneGiaConfermataNonSiConfermaDiNuovo` | Si conferma la prenotazione due volte. | La seconda conferma lancia `IllegalStateException`. Lo stato resta `CONFIRMED` e il posto non viene tolto due volte: i posti liberi restano 1. | FUN.11 | Passato |
| TC.121 | `rifiutareLaPortaInRifiutataSenzaToccareIPosti` | Si rifiuta la prenotazione. | Lo stato è `REJECTED` (rifiutata) e i posti liberi restano 2. | FUN.11 | Passato |
| TC.122 | `unaPrenotazioneConfermataNonSiRifiuta` | Si conferma la prenotazione e poi si prova a rifiutarla. | Il rifiuto lancia `IllegalStateException`. Lo stato resta `CONFIRMED` e i posti liberi restano 1. | FUN.11 | Passato |
| TC.123 | `annullareUnaRichiestaNonCambiaIPosti` | Si annulla una prenotazione che è ancora nello stato richiesta. | Lo stato è `CANCELLED` (annullata) e i posti liberi restano 2, perché una richiesta non ha ancora tolto nessun posto. | FUN.12 | Passato |
| TC.124 | `annullareUnaPrenotazioneConfermataLiberaIlPosto` | Si conferma la prenotazione e poi la si annulla. | Lo stato è `CANCELLED` e i posti liberi tornano a 2. | FUN.12 | Passato |
| TC.125 | `seIlPassaggioEAnnullatoSiPuoAncoraAnnullareUnaPrenotazioneConfermata` | Si conferma la prenotazione, si annulla il passaggio e poi si annulla la prenotazione. | Lo stato della prenotazione è `CANCELLED` e i posti liberi tornano a 2. | FUN.12, FUN.14 | Passato |
| TC.126 | `scadereLaPortaInScadutaSenzaToccareIPosti` | Si fa scadere la prenotazione. | Lo stato è `EXPIRED` (scaduta) e i posti liberi restano 2. | FUN.15 | Passato |
| TC.127 | `unaPrenotazioneConfermataNonScade` | Si conferma la prenotazione e poi si prova a farla scadere. | Il metodo lancia `IllegalStateException` e lo stato resta `CONFIRMED`. | FUN.15 | Passato |
| TC.128 | `dopoUnoStatoFinaleNonSiPuoPiuFareNiente` | Si portano tre prenotazioni negli stati `REJECTED`, `CANCELLED` ed `EXPIRED`. Per ognuna si prova poi a confermarla, rifiutarla, annullarla e farla scadere. | Tutte le operazioni lanciano `IllegalStateException` e lo stato non cambia. I posti liberi restano 2. | FUN.11, FUN.12, FUN.15 | Passato |

Una prenotazione nasce nello stato `REQUESTED` (TC.115). Da `REQUESTED` si passa a `CONFIRMED`, `REJECTED`, `CANCELLED` o `EXPIRED`; da `CONFIRMED` si può solo annullare (TC.124, TC.122 e TC.127); gli altri stati sono finali e ogni altra operazione lancia `IllegalStateException` (TC.128). I posti liberi li gestisce la prenotazione stessa: li toglie la conferma (TC.117) e li restituisce l'annullamento di una prenotazione confermata (TC.124). Se il posto non si può togliere, la richiesta resta `REQUESTED` (TC.118 e TC.119).

I test di `BookingService`, che crea le prenotazioni e le fa accettare, rifiutare, annullare o scadere (classe di test `BookingServiceTest`). Prima di ogni test ci sono un passaggio con 2 posti offerti da Seriate a Dalmine, il lunedì e il mercoledì, due passeggeri (Anna e Luca) e un osservatore che si ricorda tutti i cambi di stato che riceve. L'orologio è fermo al 14/12/2026 alle 10:00 e dove serve lo si fa andare avanti. Cominciamo dalla richiesta del posto (FUN.10):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.129 | `richiedereUnPostoCreaUnaPrenotazioneInStatoRichiesta` | Il passeggero Anna chiede un posto sul passaggio per il lunedì e il mercoledì. | Il servizio crea una prenotazione nello stato `REQUESTED`, con il passaggio, il passeggero e i due giorni scelti. Il momento della richiesta è quello dell'orologio: 14/12/2026 alle 10:00. | FUN.10 | Passato |
| TC.130 | `laRichiestaNonTogliPostiLiberi` | Si chiede un posto sul passaggio. | I posti liberi restano 2: li toglie solo l'accettazione del conducente. | FUN.10, FUN.11 | Passato |
| TC.131 | `piuPasseggeriPossonoRichiedereLoStessoPassaggio` | Su un passaggio con 1 solo posto offerto chiedono un posto prima Anna e poi Luca. | Tutte e due le richieste vengono create: le prenotazioni del passaggio sono 2. | FUN.10 | Passato |
| TC.132 | `senzaPostiLiberiLaPrenotazioneNonVieneCreata` | Si prendono i due posti del passaggio e poi si chiede un posto. | Il servizio lancia `IllegalStateException`, non crea nessuna prenotazione e non avvisa nessun osservatore. | FUN.10 | Passato |
| TC.133 | `suUnPassaggioAnnullatoLaPrenotazioneNonVieneCreata` | Si annulla il passaggio e poi si chiede un posto. | Il servizio lancia `IllegalStateException` e non crea nessuna prenotazione. | FUN.10, FUN.14 | Passato |
| TC.134 | `iGiorniDevonoEssereTraQuelliDelPassaggio` | Si chiede un posto per il lunedì e il venerdì, ma il passaggio parte solo il lunedì e il mercoledì. | Il servizio lancia `IllegalArgumentException` e non crea nessuna prenotazione. | FUN.10 | Passato |
| TC.135 | `servonoPassaggioPasseggeroEAlmenoUnGiorno` | Si chiede un posto senza passaggio (`null`), poi senza passeggero (`null`), poi con i giorni `null` e poi con un insieme di giorni vuoto. | Il servizio lancia `IllegalArgumentException` in tutti e quattro i casi. | FUN.10 | Passato |
| TC.136 | `ilPasseggeroNonPuoRichiedereDueVolteLoStessoPassaggio` | Anna chiede un posto per il lunedì e poi un altro posto, per il mercoledì, sullo stesso passaggio. | La seconda richiesta lancia `IllegalStateException`: sul passaggio resta una sola prenotazione. | FUN.10 | Passato |
| TC.137 | `dopoUnRifiutoIlPasseggeroPuoRichiedereDiNuovo` | Anna chiede un posto, il conducente rifiuta e Anna chiede di nuovo lo stesso passaggio. | La nuova richiesta viene creata nello stato `REQUESTED`: le prenotazioni del passaggio sono 2. | FUN.10, FUN.11 | Passato |

Poi la risposta del conducente (FUN.11):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.138 | `accettareLaRichiestaLaConfermaETogliUnPosto` | Si chiede un posto e il conducente accetta. | La prenotazione è `CONFIRMED` e i posti liberi passano da 2 a 1. | FUN.11 | Passato |
| TC.139 | `seIPostiSonoFinitiAccettareLanciaUnErroreELaRichiestaResta` | Su un passaggio con 1 posto offerto chiedono un posto Anna e Luca. Il conducente accetta la richiesta di Anna e poi prova ad accettare quella di Luca. | La seconda accettazione lancia `IllegalStateException`. La richiesta di Luca resta `REQUESTED`, i posti liberi restano 0 e nessun osservatore viene avvisato. | FUN.11 | Passato |
| TC.140 | `nonSiAccettaDueVolteLaStessaRichiesta` | Il conducente accetta due volte la stessa richiesta. | La seconda accettazione lancia `IllegalStateException` e i posti liberi restano 1. | FUN.11 | Passato |
| TC.141 | `rifiutareLaRichiestaLaPortaInRifiutata` | Si chiede un posto e il conducente rifiuta. | La prenotazione è `REJECTED` e i posti liberi restano 2. | FUN.11 | Passato |
| TC.142 | `nonSiRifiutaUnaPrenotazioneGiaConfermata` | Il conducente accetta una richiesta e poi prova a rifiutarla. | Il rifiuto lancia `IllegalStateException` e la prenotazione resta `CONFIRMED`. | FUN.11 | Passato |

Poi l'annullamento da parte del passeggero (FUN.12):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.143 | `annullareUnaPrenotazioneConfermataLiberaIlPosto` | Il conducente accetta una richiesta e poi il passeggero annulla la prenotazione. | La prenotazione è `CANCELLED` e i posti liberi tornano a 2. | FUN.12 | Passato |
| TC.144 | `annullareUnaRichiestaNonCambiaIPosti` | Il passeggero annulla una richiesta a cui il conducente non ha ancora risposto. | La prenotazione è `CANCELLED` e i posti liberi restano 2. | FUN.12 | Passato |
| TC.145 | `nonSiAnnullaDueVolteLaStessaPrenotazione` | Si accetta una richiesta e poi si annulla la prenotazione due volte. | Il secondo annullamento lancia `IllegalStateException` e i posti liberi restano 2: il posto non viene liberato due volte. | FUN.12 | Passato |
| TC.146 | `ilPostoLiberatoPuoEssereAccettatoPerUnAltroPasseggero` | Su un passaggio con 1 posto offerto chiedono un posto Anna e Luca. Il conducente accetta Anna, Anna annulla e poi il conducente accetta Luca. | La prenotazione di Luca è `CONFIRMED` e i posti liberi sono 0. | FUN.11, FUN.12 | Passato |

Poi l'annullamento del passaggio da parte del conducente (FUN.14):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.147 | `annullareIlPassaggioAnnullaLePrenotazioniRichiesteEConfermate` | Su un passaggio una prenotazione è confermata e un'altra è ancora richiesta. Si annulla il passaggio e poi si annullano le sue prenotazioni. | Tutte e due le prenotazioni sono `CANCELLED` e i posti liberi tornano a 2. | FUN.14 | Passato |
| TC.148 | `annullareIlPassaggioNonToccaLeAltrePrenotazioni` | Una prenotazione del passaggio è già rifiutata e un'altra prenotazione è su un altro passaggio. Si annulla il passaggio e poi si annullano le sue prenotazioni. | La prenotazione rifiutata resta `REJECTED` e quella dell'altro passaggio resta `REQUESTED`. | FUN.14 | Passato |
| TC.149 | `perAnnullareLePrenotazioniIlPassaggioDeveEssereGiaAnnullato` | Si prova ad annullare le prenotazioni di un passaggio che non è stato annullato. | Il metodo lancia `IllegalStateException` e la prenotazione resta `REQUESTED`. | FUN.14 | Passato |
| TC.150 | `annullareLePrenotazioniDiUnPassaggioNulloLanciaUnErrore` | Si annullano le prenotazioni di un passaggio `null`. | Il metodo lancia `IllegalArgumentException`. | FUN.14 | Passato |
| TC.151 | `ilControllerAnnullaPrimaIlPassaggioEPoiLePrenotazioni` | Si pubblica il passaggio con `RideService` e il conducente accetta una richiesta. Poi si annulla il passaggio con `cancelRide` e infine si chiama `cancelAllForRide`, come farà il controller. | Il passaggio è `CANCELLED`, la prenotazione è `CANCELLED` e i posti liberi tornano a 2. | FUN.14 | Passato |

Poi la scadenza delle richieste (FUN.15):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.152 | `unaRichiestaSenzaRispostaDopo48OreScade` | Si chiede un posto, si fanno passare 48 ore e si fanno scadere le richieste vecchie. | La prenotazione è `EXPIRED` e i posti liberi restano 2. | FUN.15 | Passato |
| TC.153 | `unaRichiestaDiMenoDi48OreNonScade` | Si chiede un posto, si fanno passare 47 ore e 59 minuti e si fanno scadere le richieste vecchie. | La prenotazione resta `REQUESTED`. | FUN.15 | Passato |
| TC.154 | `scadonoSoloLeRichiesteInAttesa` | Una prenotazione è confermata e un'altra è rifiutata. Passano 72 ore e si fanno scadere le richieste vecchie. | La prenotazione confermata resta `CONFIRMED` e quella rifiutata resta `REJECTED`. | FUN.15 | Passato |
| TC.155 | `laScadenzaVaDallaRichiestaDiOgniPrenotazione` | Anna chiede un posto, passano 30 ore, Luca chiede un posto, passano altre 30 ore e si fanno scadere le richieste vecchie. | La richiesta di Anna (vecchia di 60 ore) è `EXPIRED`. Quella di Luca (vecchia di 30 ore) resta `REQUESTED`. | FUN.15 | Passato |
| TC.156 | `unaRichiestaScadutaNonScadeDiNuovo` | Una richiesta scade e poi si fanno scadere le richieste vecchie una seconda volta. | Il secondo giro non cambia niente e non avvisa nessun osservatore. | FUN.15 | Passato |

Poi gli osservatori, che ricevono l'avviso a ogni cambio di stato (FUN.13):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.157 | `gliOsservatoriVengonoAvvisatiConLoStatoDiPrima` | Una richiesta viene accettata e poi annullata, un'altra viene rifiutata e un'altra ancora scade. | L'osservatore riceve 7 avvisi, in questo ordine: creazione (stato di prima `null`), accettazione (`REQUESTED`), annullamento (`CONFIRMED`), creazione, rifiuto (`REQUESTED`), creazione e scadenza (`REQUESTED`). | FUN.13 | Passato |
| TC.158 | `annullareIlPassaggioAvvisaGliOsservatoriPerOgniPrenotazione` | Su un passaggio una prenotazione è confermata e un'altra è richiesta. Si annulla il passaggio e poi si annullano le sue prenotazioni. | L'osservatore riceve due avvisi: uno per la prenotazione confermata (stato di prima `CONFIRMED`) e uno per la richiesta (stato di prima `REQUESTED`). | FUN.13, FUN.14 | Passato |
| TC.159 | `unaOperazioneFallitaNonAvvisaGliOsservatori` | Si rifiuta una richiesta e poi si prova ad accettarla e ad annullarla. | Tutte e due le operazioni lanciano `IllegalStateException` e l'osservatore non riceve nessun altro avviso. | FUN.13 | Passato |
| TC.160 | `tuttiGliOsservatoriVengonoAvvisati` | Si registra un secondo osservatore e poi si chiede un posto. | Ognuno dei due osservatori riceve un avviso. | FUN.13 | Passato |
| TC.161 | `unOsservatoreRegistratoDueVolteVieneAvvisatoUnaVolta` | Si registra due volte lo stesso osservatore e poi si chiede un posto. | L'osservatore riceve un solo avviso. | FUN.13 | Passato |
| TC.162 | `nonSiRegistraUnOsservatoreNullo` | Si registra un osservatore `null`. | Il metodo lancia `IllegalArgumentException`. | FUN.13 | Passato |

Infine i controlli sui dati, gli elenchi e i costruttori:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.163 | `leOperazioniVoglionoUnaPrenotazioneCreataDalServizio` | Si prova ad accettare, rifiutare e annullare una prenotazione creata fuori dal servizio e poi una prenotazione `null`. | Il servizio lancia `IllegalArgumentException` in tutti i casi. La prenotazione creata fuori dal servizio resta `REQUESTED` e i posti liberi restano 2. | FUN.11, FUN.12 | Passato |
| TC.164 | `trovaLePrenotazioniDiUnPassaggioEDiUnPasseggero` | Anna e Luca chiedono un posto sul passaggio e Anna ne chiede uno anche su un altro passaggio. Poi si chiedono le prenotazioni del passaggio e quelle di ogni passeggero e si prova ad aggiungere una prenotazione all'elenco ottenuto. | Le prenotazioni del passaggio sono quella di Anna e quella di Luca. Anna ha le sue due e Luca la sua, sempre in ordine di creazione. Modificare l'elenco lancia `UnsupportedOperationException`. | GUI.9, GUI.10 | Passato |
| TC.165 | `ilPasseggeroSenzaPrenotazioniHaUnElencoVuoto` | Si chiedono le prenotazioni di un passeggero e di un passaggio che non ne hanno. | Tutti e due gli elenchi sono vuoti. | GUI.9, GUI.10 | Passato |
| TC.166 | `gliElenchiVoglionoUnPassaggioEUnPasseggero` | Si chiedono le prenotazioni di un passaggio `null` e di un passeggero `null`. | Il metodo lancia `IllegalArgumentException` in tutti e due i casi. | GUI.9, GUI.10 | Passato |
| TC.167 | `ilServizioSenzaArgomentiUsaLOrologioDelSistema` | Si crea il servizio senza orologio e si chiede un posto. | Il momento della richiesta è compreso tra l'istante prima della richiesta e quello dopo: il servizio usa l'orologio del sistema. | FUN.10 | Passato |
| TC.168 | `ilServizioVuoleUnOrologio` | Si crea il servizio con l'orologio `null`. | Il costruttore lancia `IllegalArgumentException`. | FUN.10 | Passato |

La richiesta non toglie posti liberi (TC.130): li toglie l'accettazione del conducente, che prima controlla che ci sia ancora un posto (TC.139). Per questo più passeggeri possono chiedere lo stesso passaggio (TC.131) e il conducente ne accetta solo quanti sono i posti. Un passeggero può avere una sola prenotazione attiva (richiesta o confermata) per passaggio (TC.136) e può scegliere solo giorni in cui il passaggio parte (TC.134). Quando il conducente annulla un passaggio, il controller chiama prima `RideService.cancelRide` e poi `BookingService.cancelAllForRide` (TC.151), così il package `ride` non dipende da `booking`. Una richiesta senza risposta scade dopo 48 ore esatte (TC.152 e TC.153). Per ora le prenotazioni restano in memoria; chi può accettare o annullare una prenotazione (solo il conducente del passaggio o il passeggero che l'ha chiesta, NFR.4) lo controlleranno le pagine web.

I test di `Notification`, la notifica per un utente (classe di test `NotificationTest`):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.169 | `laNotificaTieneDestinatarioTestoEMomentoDellaCreazione` | Si crea una notifica con un destinatario, il testo "La tua richiesta è stata accettata." e un momento. | La notifica ricorda destinatario, testo e momento. L'identificativo è `null`, perché la notifica non è ancora salvata nel database. | FUN.13 | Passato |

Il destinatario di una notifica è il ruolo dell'utente (conducente o passeggero), non l'utente: il passaggio e la prenotazione conoscono i ruoli e ogni utente ha un solo ruolo (FUN.2).

I test di `NotificationService`, che a ogni cambio di stato di una prenotazione crea una notifica per il passeggero e una per il conducente (classe di test `NotificationServiceTest`). Prima di ogni test ci sono il conducente Marco, i passeggeri Anna e Luca e un passaggio da Seriate a Dalmine alle 07:30, tutti i giorni, con 2 posti offerti. Il servizio delle notifiche è registrato come osservatore del servizio delle prenotazioni, le prenotazioni sono per il lunedì e il mercoledì e l'orologio è fermo al 14/12/2026 alle 10:00. Cominciamo dai testi delle notifiche (FUN.13):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.170 | `unaNuovaRichiestaAvvisaPasseggeroEConducente` | Anna chiede un posto sul passaggio. | Anna riceve "Hai chiesto un posto sul passaggio Seriate-Dalmine alle 07:30 (lunedì, mercoledì). Il conducente deve ancora rispondere." Marco, il conducente, riceve "Hai ricevuto una richiesta di prenotazione per il passaggio Seriate-Dalmine alle 07:30 (lunedì, mercoledì)." | FUN.13 | Passato |
| TC.171 | `accettareLaRichiestaAvvisaPasseggeroEConducente` | Marco accetta la richiesta di Anna. | Anna riceve "Il conducente ha accettato la tua richiesta per il passaggio …" e Marco riceve "Hai accettato una richiesta per il passaggio …" (con il passaggio scritto come nel test precedente). | FUN.13 | Passato |
| TC.172 | `rifiutareLaRichiestaAvvisaPasseggeroEConducente` | Marco rifiuta la richiesta di Anna. | Anna riceve "Il conducente ha rifiutato la tua richiesta per il passaggio …" e Marco riceve "Hai rifiutato una richiesta per il passaggio …". | FUN.13 | Passato |
| TC.173 | `seIlPasseggeroAnnullaLaPrenotazioneAvvisaPasseggeroEConducente` | Anna chiede un posto e poi annulla la prenotazione. | Anna riceve "Hai annullato la tua prenotazione per il passaggio …" e Marco riceve "Un passeggero ha annullato la prenotazione per il passaggio …". | FUN.12, FUN.13 | Passato |
| TC.174 | `seIlConducenteAnnullaIlPassaggioAvvisaIPasseggeriEIlConducente` | Anna ha una prenotazione confermata e Luca una richiesta. Marco annulla il passaggio e poi si annullano le prenotazioni. | Anna e Luca ricevono "Il conducente ha annullato il passaggio …: la tua prenotazione è annullata." Marco riceve "Hai annullato il passaggio …: la prenotazione collegata è annullata." | FUN.13, FUN.14 | Passato |
| TC.175 | `quandoLaRichiestaScadeAvvisaPasseggeroEConducente` | Anna chiede un posto, passano 48 ore e si fanno scadere le richieste vecchie. | Anna riceve "La tua richiesta per il passaggio … è scaduta: il conducente non ha risposto entro 48 ore." e Marco riceve "Una richiesta per il passaggio … è scaduta: non hai risposto entro 48 ore." | FUN.13, FUN.15 | Passato |
| TC.176 | `ilTestoDiceTuttiIGiorniPrenotatiDaLunediADomenica` | Anna chiede un posto per tutti i giorni della settimana. | Il testo della notifica elenca i sette giorni, da lunedì a domenica, scritti in italiano. | FUN.13 | Passato |

Poi chi vede quali notifiche (FUN.13 e GUI.11):

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.177 | `ogniUtenteVedeSoloLeSueNotifiche` | Anna chiede un posto. Poi si guardano le notifiche di Anna, di Marco e di Luca. | Anna ha 1 notifica, Marco ne ha 1 e Luca, che non c'entra, non ne ha nessuna. | FUN.13, NFR.4 | Passato |
| TC.178 | `ogniPasseggeroVedeLeNotificheDellaPropriaPrenotazioneEIlConducenteLeVedeTutte` | Anna chiede un posto. Luca chiede un posto e Marco lo rifiuta. | Anna ha 1 notifica, Luca ne ha 2 (richiesta e rifiuto) e Marco ne ha 3. | FUN.13, NFR.4 | Passato |
| TC.179 | `leNotificheSonoDallaPiuRecenteAllaMenoRecente` | Anna chiede un posto. Dopo un'ora Marco accetta e dopo un'altra ora Anna annulla. | Anna ha 3 notifiche, in questo ordine: annullamento, accettazione, richiesta. Il momento di creazione di ognuna è dopo quello della successiva. | FUN.13, GUI.11 | Passato |
| TC.180 | `laNotificaHaDestinatarioEMomentoDelCambioDiStato` | Passano 5 minuti e Anna chiede un posto. | La notifica di Anna ha come destinatario il ruolo di Anna e come momento le 10:05 del 14/12/2026. La notifica di Marco ha come destinatario il ruolo di Marco. | FUN.13 | Passato |
| TC.181 | `unaOperazioneFallitaNonCreaNotifiche` | Marco rifiuta la richiesta di Anna e poi prova ad accettarla. | L'accettazione lancia `IllegalStateException` e Anna non riceve nessuna notifica in più. | FUN.13 | Passato |
| TC.182 | `unUtenteSenzaRuoloNonHaNotifiche` | Anna chiede un posto. Poi si guardano le notifiche di un utente senza ruolo. | L'elenco è vuoto. | FUN.13 | Passato |
| TC.183 | `lElencoDelleNotificheNonSiModifica` | Si prova a svuotare l'elenco delle notifiche di Anna. | Il metodo lancia `UnsupportedOperationException`. | FUN.13 | Passato |

Infine i dati sbagliati e i costruttori:

| ID | Metodo di test | Cosa verifica | Risultato atteso | Requisito | Esito |
|---|---|---|---|---|---|
| TC.184 | `getNotificationsVuoleUnUtente` | Si chiedono le notifiche di un utente `null`. | Il metodo lancia `IllegalArgumentException`. | FUN.13 | Passato |
| TC.185 | `onStatusChangedVuoleUnaPrenotazione` | Si avvisa il servizio con una prenotazione `null`. | Il metodo lancia `IllegalArgumentException`. | FUN.13 | Passato |
| TC.186 | `ilServizioSenzaArgomentiUsaLOrologioDelSistema` | Si crea il servizio delle notifiche senza orologio e lo si avvisa di una nuova richiesta. | La notifica ha un momento di creazione che non è nel futuro: il servizio usa l'orologio del sistema. | FUN.13 | Passato |
| TC.187 | `ilServizioVuoleUnOrologio` | Si crea il servizio delle notifiche con l'orologio `null`. | Il costruttore lancia `IllegalArgumentException`. | FUN.13 | Passato |

Ogni cambio di stato crea due notifiche, una per il passeggero e una per il conducente (FUN.13): anche la scadenza di una richiesta le crea tutte e due (TC.175, FUN.15) e così l'annullamento del passaggio (TC.174, FUN.14). Un'operazione che fallisce non crea notifiche (TC.181). Le notifiche di un utente si mostrano dalla più recente alla meno recente (TC.179, GUI.11) e ognuno vede solo le sue (TC.177 e TC.178, NFR.4).

Esecuzione del 15/12/2026 con JUnit in Eclipse su `VVI_core`: 172 test eseguiti (23 di `user`, 76 di `ride` e 73 di `booking`), 0 falliti, 0 con errori.

Gli altri test (per esempio le pagine web dei passaggi e delle prenotazioni) li aggiungiamo a queste tabelle man mano che li scriviamo.

#### 5.2 Copertura dei test

Misuriamo la copertura con JaCoCo (versione 0.8.16), che è già configurato nei `pom.xml` di `VVI_core` e `VVI_webapp`. Il comando `mvn verify` esegue i test e crea il report: è una pagina web, `target/site/jacoco/index.html`, dentro la cartella di ogni progetto. Da Eclipse si lancia con il tasto destro sul progetto, *Run As*, *Maven build…*, con goals `clean verify`.

La cartella `target` non è nel repository (la ignora il `.gitignore`), quindi chiunque nel gruppo può rigenerare il report sul proprio computer.

Risultati dell'esecuzione del 18/12/2026 su `VVI_core`, che ora contiene i package `user`, `ride` e `booking` (172 test, tutti passati):

| Package | Istruzioni | Rami | Righe | Metodi | Classi |
|---|---|---|---|---|---|
| `user` | 183 su 196 (93,4%) | 12 su 16 (75,0%) | 60 su 66 (90,9%) | 29 su 31 (93,5%) | 6 su 6 (100%) |
| `ride` | 833 su 836 (99,6%) | 122 su 124 (98,4%) | 199 su 200 (99,5%) | 62 su 63 (98,4%) | 8 su 8 (100%) |
| `booking` | 752 su 752 (100%) | 100 su 100 (100%) | 177 su 177 (100%) | 43 su 43 (100%) | 5 su 5 (100%) |
| Totale | 1768 su 1784 (99,1%) | 234 su 240 (97,5%) | 436 su 443 (98,4%) | 134 su 137 (97,8%) | 19 su 19 (100%) |

![Report JaCoCo di VVI_core del 18/12/2026](immagini/Copertura_VVI_core_18-12.png)

*Report JaCoCo di VVI_core generato il 18/12/2026, con i package `user`, `ride` e `booking`.*

![Report JaCoCo di VVI_core del 09/12/2026](immagini/Copertura_VVI_core.png)

*Report JaCoCo di VVI_core della prima esecuzione (09/12/2026), quando conteneva solo la classe `Vehicle`.*

Le percentuali sono arrotondate al primo decimale. Le istruzioni sono quelle del bytecode Java e i rami sono le strade di un `if` o di una condizione con `&&` o `||`. Il report JaCoCo mostra solo la parte intera della percentuale (per esempio 99% per `ride`, che nella tabella è 99,6%).

Nel package `ride` i test non eseguono tre cose. La prima è il metodo `ZoneDistance.getId()`, che restituisce l'identificativo. Le altre due sono casi di condizioni con `&&`: in `RideService.search` nessun test cerca un passaggio con la stessa zona di partenza ma con una zona di arrivo diversa, e in `ZoneDistanceTable.getKm` nessun test chiede la distanza di una coppia che non è in tabella e in cui la zona di arrivo è la prima zona di un'altra riga. Il package `booking` è coperto al 100%. Nel package `user` mancano i costruttori senza parametri di `User` e `Vehicle`, che hanno il corpo vuoto, e alcuni controlli sui valori `null` in `UserService` (`register`, `addVehicle` e `findByEmail`).

`VVI_webapp` ha un report suo: i suoi 49 test, sulle pagine di registrazione, accesso e uscita e sulla pagina iniziale, coprono il 98,7% delle istruzioni (388 su 393) e il 94,4% dei rami (34 su 36).

Come scritto nella sezione 3.5, puntiamo al 60-70% di copertura sui servizi, ma non c'è un controllo automatico: la build non fallisce se la copertura è più bassa. I quattro servizi (`UserService`, `RideService`, `BookingService` e `NotificationService`) coprono almeno il 90% delle istruzioni, quindi l'obiettivo è raggiunto. Aggiorniamo questa tabella quando aggiungiamo altri test.

## 6. Manutenzione
#### 6.1 Refactoring
Per tenere sotto controllo la struttura del codice usiamo StanIDE, il plugin di Eclipse «STAN - Structure Analysis for Java» (versione 2.2). Misura il codice e mostra i risultati in tabelle e grafici.

##### 6.1.1 Misure del codice con StanIDE

Abbiamo analizzato il codice dell'applicazione, cioè le cartelle `src/main/java` di `VVI_core` e di `VVI_webapp`, senza i test. L'analisi è la stessa della sezione 4.2.2 (`STAN_261223_131957`, codice del 23/12/2026). Quando il codice sarà finito la ripeteremo e aggiorneremo questa sezione.

![Finestra di StanIDE con il grafico Distance, il riquadro Metrics e l'elenco Violations](immagini/StanIDE_Distance.png)

*Finestra di StanIDE sul codice di produzione: al centro il grafico Distance, a destra il riquadro Metrics, in basso l'elenco Violations (analisi `STAN_261223_131957`).*

La tabella spiega le misure che usiamo. Il significato è quello scritto nella guida di StanIDE e i valori sono quelli del riquadro Metrics.

| Misura in StanIDE | Che cosa conta | Valore |
|---|---|---|
| Libraries, Packages, Units | Cartelle analizzate (per noi i due moduli), package e classi di primo livello, cioè classi, interfacce ed enum che non stanno dentro un'altra classe | 2, 5 e 30 |
| ELOC | Righe di codice stimate, senza import, commenti e righe vuote | 1246 |
| ELOC / Unit | Righe stimate per classe, in media | 41,53 |
| Methods / Class, Fields / Class | Metodi (costruttori compresi) e campi per classe, in media | 6,2 e 3,37 |
| CC | Complessità ciclomatica: i punti di decisione di un metodo (`if`, `for`, `while`, `case`, `catch` e simili) più uno. Il valore è la media su tutti i metodi | 1,73 |
| Fat - Libraries, Packages, Units | Numero di frecce nel grafo delle dipendenze tra i moduli, tra i package e tra le classi | 1, 6 e 61 |
| Tangled - Libraries | Quanto pesano, in percentuale, le frecce «contro corrente» sul totale. Ci sono solo se ci sono cicli | 0,00% |
| ACD - Library, Package, Unit | Dipendenza media: per ogni modulo, package o classe, da quanti degli altri dipende (anche in modo indiretto), in percentuale; poi la media | 50,00%, 30,00% e 12,64% |
| D e valore assoluto di D | Distanza dei package (spiegata sotto): media dei valori e media dei valori assoluti | -0,27 e 0,28 |

Nel riquadro ci sono anche le misure di Chidamber e Kemerer (WMC, DIT, NOC, CBO, RFC, LCOM): non le usiamo in questa relazione.

**Cicli.** Non ci sono cicli. Tra i due moduli lo dice Tangled - Libraries, che è 0,00%. Tra i package, nella figura della sezione 4.2.2 nessuna freccia torna indietro, e ACD - Package è 30%: la guida di StanIDE dice che sopra il 50% c'è sicuramente un ciclo.

**Avvisi.** Nell'elenco Violations ci sono solo due righe e riguardano tutte e due la distanza D dei package: nessuna classe e nessun metodo è segnalato.

**Distanza dei package.** StanIDE usa tre misure di Robert C. Martin:

- **A (Abstractness)**: i tipi astratti del package (interfacce e classi astratte) divisi per tutti i suoi tipi. Va da 0 a 1.
- **I (Instability)**: le classi di altri package che il package usa, divise per la somma di quelle che usa e di quelle di altri package che lo usano. Va da 0 (non usa nessun altro package) a 1 (nessuno lo usa).
- **D (Distance)**: A + I - 1. Va da -1 (Zone of Pain) a +1 (Zone of Uselessness) e il valore migliore è 0, che nel grafico è la diagonale chiamata Main Sequence.

Nel grafico ogni punto è un package: l'asse orizzontale è A e quello verticale è I (StanIDE non scrive il nome del secondo asse). Con i valori di default di StanIDE D è verde tra -0,5 e +0,5 e la distanza media assoluta è verde sotto 0,4: la nostra è 0,28. `booking` e `web` stanno sulla diagonale o molto vicino. Due package ne escono, e sono i due avvisi dell'elenco Violations:

| Package | A | I | D | Perché |
|---|---|---|---|---|
| `user` | 0,17 (solo `Role` è astratta: 1 tipo su 6) | 0 | -0,83 | Non usa nessun altro package e lo usano `ride`, `booking` e `web`. |
| `ride` | 0,11 (solo `PricingStrategy` è un'interfaccia: 1 tipo su 9) | 0,33 | -0,56 | Ha quasi solo classi concrete e lo usano più classi di quante ne usi lui. |

Per ora non abbiamo cambiato il codice per queste due segnalazioni. La guida di StanIDE dice che i valori di default sono solo consigli e che vanno adattati al progetto. Rifaremo l'analisi con il codice finale e riporteremo i nuovi valori e gli eventuali refactoring nella sezione 6.1.2.

##### 6.1.2 Refactoring fatti

*Da completare.*

---
Data di creazione: 09/11/2026
Ultima modifica: 26/12/2026
