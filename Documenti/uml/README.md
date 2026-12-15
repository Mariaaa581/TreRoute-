# Progetti StarUML - Viavai

In questa cartella ci sono i file StarUML (`.mdj`) con i diagrammi UML di Viavai. Le immagini dei diagrammi sono nella cartella [immagini](../immagini) e si usano nella documentazione. I file si aprono con StarUML 5 (File → Open).

## Contenuto della cartella

* `usecase.mdj`: diagramma dei casi d'uso (Meriame)
* `class.mdj`: diagramma delle classi (utenti e ruoli, passaggi e prezzo, prenotazioni e notifiche)
* `activity.mdj`: diagramma delle attività (Zineb C.)

Gli altri file verranno aggiunti durante gli sprint, e questo elenco verrà aggiornato.

## Divisione dei diagrammi

Per ogni diagramma c'è una persona che se ne occupa, con il supporto delle altre per tenere tutto coerente. Il diagramma delle classi lo facciamo insieme, perché da lì nasce il codice.

| Diagramma | Chi se ne occupa | Sprint | Stato |
|---|---|---|---|
| Casi d'uso | Meriame | 1 | fatto |
| Classi | Meriame (utenti e ruoli), Zineb M. (passaggi, zone e prezzo), Zineb C. (prenotazioni e notifiche) | 2 | fatto |
| Macchina a stati (prenotazione) | Meriame | 2 | da fare |
| Attività | Zineb C. | 2 | fatto |
| Sequenza | Zineb M. | 3 | da fare |
| Comunicazione | Zineb M. | 3 | da fare |
| Componenti | Zineb C. | da decidere | da fare |
| Package | Meriame | da decidere | da fare |

## Descrizione dei diagrammi

### Diagramma dei Casi d'Uso (Use Case Diagram)

![Diagramma dei casi d'uso](../immagini/UseCase.png)

Il diagramma rappresenta le funzionalità principali di Viavai e le interazioni tra gli attori. Gli attori sono:

* **Guest**, che non ha un account: può registrarsi e cercare i passaggi.
* **Registered user**, un attore astratto (in corsivo nel diagramma) che raccoglie quello che hanno in comune passeggero e conducente: accedere e vedere le notifiche.
* **Passenger**, che cerca un passaggio, chiede un posto e annulla le sue prenotazioni.
* **Driver**, che pubblica i passaggi ricorrenti, accetta o rifiuta le richieste, annulla un passaggio e gestisce il proprio veicolo.

Tra i casi d'uso ci sono tre relazioni:

* `Publish recurring ride` include `Validate cost-sharing price`: ogni volta che si pubblica un passaggio il prezzo viene controllato e non può superare il massimo.
* `Request a seat` e `Accept or reject request` includono `Check seat availability`: i posti liberi si controllano sia quando il passeggero chiede il posto sia quando il conducente accetta.
* `Request a seat` estende `Search rides`: dopo la ricerca il passeggero può chiedere un posto, ma solo se è registrato come passeggero (è la nota nel diagramma).

Ogni caso d'uso corrisponde a uno o più requisiti funzionali:

| Caso d'uso | Requisiti |
|---|---|
| Register | FUN.1, FUN.2 |
| Log in | FUN.3 |
| Manage vehicle | FUN.4 |
| Publish recurring ride | FUN.5, FUN.8 |
| Validate cost-sharing price | FUN.6, FUN.7 |
| Search rides | FUN.9 |
| Request a seat | FUN.10 |
| Accept or reject request | FUN.11 |
| Check seat availability | FUN.10, FUN.11 |
| Cancel booking | FUN.12 |
| View notifications | FUN.13 |
| Cancel ride | FUN.14 |

La scadenza delle richieste (FUN.15) non ha un caso d'uso, perché la fa il sistema da solo, senza un attore.

### Diagramma delle Classi (Class Diagram)

![Diagramma delle classi](../immagini/Class_Viavai.png)

Il diagramma ha tre package, `user`, `ride` e `booking`. Le dipendenze vanno in una sola direzione (`ride` usa `user`, `booking` usa `ride` e `user`), quindi non ci sono cicli. Le scelte principali sono:

* **Ruoli (Player-Role):** `User` è il giocatore e `Role` (astratta, con `PassengerRole` e `DriverRole`) è un oggetto separato. Un utente ha un solo ruolo (FUN.2), quindi `User` e `Role` sono in relazione 1 a 1.
* **Prezzo (Strategy):** `PricingStrategy` calcola il prezzo massimo e `CostSharingPricingStrategy` applica la formula del cost sharing, con `BigDecimal`.
* **Distanze tra le zone (Singleton):** `ZoneDistanceTable` è un Singleton, ma i servizi la ricevono dal costruttore e non chiamano `getInstance()`, così nei test si può sostituire.
* **Creazione del passaggio (Builder):** `RideBuilder` crea i `Ride`, che hanno campi obbligatori e facoltativi.
* **Prenotazioni e notifiche (Observer):** `BookingService` avvisa i `BookingObserver` e `NotificationService` crea le notifiche. Una prenotazione vale per i giorni scelti, i posti liberi si contano per tutto il passaggio e gli stati sono 5 (`REQUESTED`, `CONFIRMED`, `REJECTED`, `CANCELLED`, `EXPIRED`).

La nota nel diagramma spiega l'annullamento di un passaggio (FUN.14): il controller chiama prima `RideService.cancelRide` e poi `BookingService.cancelAllForRide`, così `ride` non dipende da `booking`.

### Diagramma delle Attività (Activity Diagram)

![Diagramma delle attività](../immagini/Activity_Viavai.png)

Il diagramma racconta il percorso di una prenotazione, dalla ricerca del passaggio fino alla conferma o all'annullamento. Ha tre corsie: `Passenger`, `Viavai` (il sistema) e `Driver`. Le parti principali sono:

* **Ricerca (FUN.9):** il passeggero cerca un passaggio indicando zone, giorno della settimana e orario. Viavai trova al massimo 2 passaggi con posti liberi, a distanza di almeno 30 minuti l'uno dall'altro. Se non ne trova, mostra `no rides found` e il passeggero può cercare di nuovo.
* **Richiesta del posto (FUN.10):** il passeggero sceglie un passaggio, guarda i dettagli, sceglie i giorni della settimana e chiede un posto. Se non ci sono posti liberi vede `no seats available` e il percorso finisce. Altrimenti Viavai crea la prenotazione `REQUESTED` e avvisa il conducente.
* **Risposta del conducente (FUN.11, FUN.15):** il conducente guarda la richiesta e può accettare, rifiutare o non rispondere. Se accetta, Viavai controlla di nuovo i posti: se non ce ne sono più, mostra un errore al conducente e la richiesta resta `REQUESTED`; se c'è ancora un posto, la prenotazione diventa `CONFIRMED` e i posti liberi diminuiscono (le due azioni sono in parallelo). Se rifiuta, la prenotazione diventa `REJECTED`. Se non risponde entro 48 ore, diventa `EXPIRED`.
* **Risposta al passeggero (FUN.13):** quando la richiesta è confermata, rifiutata o scaduta, Viavai avvisa il passeggero. Se è rifiutata o scaduta, il passeggero può cercare un altro passaggio. Se è confermata, può tenere la prenotazione.
* **Annullamento (FUN.12):** prima della partenza il passeggero può annullare la prenotazione. Viavai la porta a `CANCELLED`, libera il posto e avvisa il conducente.
