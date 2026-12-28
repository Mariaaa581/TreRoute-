# Progetti StarUML - Viavai

In questa cartella ci sono i file StarUML (`.mdj`) con i diagrammi UML di Viavai. Le immagini dei diagrammi sono nella cartella [immagini](../immagini) e si usano nella documentazione. I file si aprono con StarUML 5 (File → Open).

## Contenuto della cartella

* `usecase.mdj`: diagramma dei casi d'uso (Meriame)
* `class.mdj`: diagramma delle classi (utenti e ruoli, passaggi e prezzo, prenotazioni e notifiche)
* `activity.mdj`: diagramma delle attività (Zineb C.)
* `statemachine_booking.mdj`: diagramma di macchina a stati della prenotazione (Meriame)
* `sequence.mdj`: diagramma di sequenza della richiesta e dell'accettazione di un posto (Zineb M.)
* `communication.mdj`: diagramma di comunicazione di tutta l'app
* `component.mdj`: diagramma dei componenti (Zineb C.)
* `package.mdj`: diagramma dei package (Meriame)

Gli altri file verranno aggiunti durante gli sprint, e questo elenco verrà aggiornato.

## Divisione dei diagrammi

Per ogni diagramma c'è una persona che se ne occupa, con il supporto delle altre per tenere tutto coerente. Il diagramma delle classi lo facciamo insieme, perché da lì nasce il codice.

| Diagramma | Chi se ne occupa | Sprint | Stato |
|---|---|---|---|
| Casi d'uso | Meriame | 1 | fatto |
| Classi | Meriame (utenti e ruoli), Zineb M. (passaggi, zone e prezzo), Zineb C. (prenotazioni e notifiche) | 2 | fatto |
| Macchina a stati (prenotazione) | Meriame | 2 | fatto |
| Attività | Zineb C. | 2 | fatto |
| Sequenza | Zineb M. | 3 | fatto |
| Comunicazione | Zineb M. | 3 | fatto |
| Componenti | Zineb C. | 4 | fatto |
| Package | Meriame | 4 | fatto |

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

### Diagramma di Macchina a Stati (State Machine Diagram)

![Diagramma di macchina a stati della prenotazione](../immagini/StateMachine_Booking.png)

Il diagramma descrive come cambia lo stato di una prenotazione (`Booking`). Gli stati sono i 5 di `BookingStatus`: `REQUESTED`, `CONFIRMED`, `REJECTED`, `CANCELLED` ed `EXPIRED`. Le transizioni sono scritte come `evento [condizione] / azione` e sono quelle del codice del package `booking`.

**Come nasce una prenotazione.** Dallo stato iniziale la transizione `/ requestSeat()` arriva a una scelta (il rombo, *choice* in UML):

* se la richiesta è valida (`[valid request]`) la prenotazione nasce in `REQUESTED`;
* altrimenti (`[else]`) `BookingService.requestSeat` lancia un'eccezione e non crea niente: il diagramma finisce nello stato di terminazione (la ×).

La nota A del diagramma elenca le condizioni di una richiesta valida: il passaggio è `ACTIVE` e ha posti liberi, i giorni scelti sono giorni del passaggio e il passeggero non ha già una prenotazione `REQUESTED` o `CONFIRMED` per quel passaggio.

**Le transizioni.** La colonna "Chi" dice chi fa l'azione che fa cambiare stato.

| Da | A | Evento [condizione] / azione | Chi | Nel codice |
|---|---|---|---|---|
| stato iniziale | scelta | `/ requestSeat()` | passeggero | `BookingService.requestSeat` (FUN.10) |
| scelta | `REQUESTED` | `[valid request]` | sistema | la prenotazione viene creata |
| scelta | terminazione | `[else] / throw exception` | sistema | nessuna prenotazione, arriva un'eccezione |
| `REQUESTED` | `CONFIRMED` | `confirm() [seat available] / takeSeat()` | conducente | `BookingService.accept`, che chiama `Booking.confirm` (FUN.11) |
| `REQUESTED` | `REQUESTED` | `confirm() [else] / throw IllegalStateException` | conducente | la conferma è rifiutata e la prenotazione resta `REQUESTED` |
| `REQUESTED` | `REJECTED` | `reject()` | conducente | `BookingService.reject` (FUN.11) |
| `REQUESTED` | `CANCELLED` | `cancel(), rideCancelled()` | passeggero o conducente | `BookingService.cancel` (FUN.12) oppure `BookingService.cancelAllForRide` (FUN.14) |
| `REQUESTED` | `EXPIRED` | `after(48 h)` | sistema | `BookingService.expireOldRequests` (FUN.15) |
| `CONFIRMED` | `CANCELLED` | `cancel(), rideCancelled() / releaseSeat()` | passeggero o conducente | come sopra, e il posto torna libero |
| `REJECTED`, `CANCELLED`, `EXPIRED` | stato finale | nessuna | - | la prenotazione non cambia più |

Cose da sapere:

* **La richiesta non occupa il posto.** Il posto si occupa alla conferma (`takeSeat()`) e si libera solo se si annulla una prenotazione `CONFIRMED` (`releaseSeat()`). `[seat available]` vuol dire passaggio `ACTIVE` e posti liberi maggiori di 0 (lo controlla `Ride.takeSeat`): se manca, `confirm()` lancia `IllegalStateException` e la prenotazione resta `REQUESTED`. È la freccia che esce da `REQUESTED` e rientra in `REQUESTED`.
* **`rideCancelled()`** è `BookingService.cancelAllForRide`, che si chiama dopo l'annullamento del passaggio (FUN.14): porta a `CANCELLED` sia le prenotazioni `REQUESTED` sia quelle `CONFIRMED`, le altre non cambiano.
* **Stati finali.** `REJECTED`, `CANCELLED` ed `EXPIRED` portano allo stato finale: la prenotazione resta nell'elenco ma non cambia più, e ogni operazione lancia `IllegalStateException`. Da `CONFIRMED` si può solo annullare: `confirm()`, `reject()` ed `expire()` lanciano `IllegalStateException`.
* **Evento temporale.** `after(48 h)` è un evento temporale di UML: la richiesta scade quando sono passate 48 ore dall'invio (`REQUEST_VALIDITY`).
* **Notifiche.** A ogni cambio di stato, anche alla creazione, `BookingService` chiama `BookingObserver.onStatusChanged` e `NotificationService` avvisa passeggero e conducente (FUN.13).
* **Le note del diagramma** sono tre: la A spiega le condizioni di `requestSeat`, la B spiega `[seat available]`, la C spiega le notifiche, `rideCancelled()` e le operazioni non permesse.
* **Requisiti:** FUN.10 (richiesta del posto), FUN.11 (accettare o rifiutare), FUN.12 (annullare la prenotazione), FUN.13 (notifiche), FUN.14 (annullare il passaggio) e FUN.15 (scadenza delle richieste).

 ### Diagramma di Sequenza (Sequence Diagram)

![Diagramma di sequenza della richiesta e dell'accettazione di un posto](../immagini/Sequence_Booking.png)

Il diagramma racconta due momenti della vita di una prenotazione, uno dopo l'altro: la richiesta del posto da parte del passeggero (fase 1, FUN.10) e l'accettazione da parte del conducente (fase 2, FUN.11). I messaggi sono numerati da 1 a 14 e corrispondono alle chiamate del codice del package `booking`.

Le linee di vita sono `Passenger` e `Driver` (gli attori), `BookingService`, `Ride`, `Booking`, `NotificationService` e `Notification`. `Booking` e `Notification` sono disegnati più in basso, perché vengono creati durante la scena (messaggi `«create»`).

**Fase 1: richiesta del posto (FUN.10).**

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 1 | `Passenger` → `BookingService` | `requestSeat(ride, passenger, days)` | `BookingService.requestSeat` |
| 2 | `BookingService` → `Ride` | `freeSeats = getFreeSeats()` | si controllano i posti liberi |
| 3 | `BookingService` → `Booking` | `«create» Booking(ride, passenger, days, requestedAt)` | se `freeSeats > 0` nasce la prenotazione, nello stato `REQUESTED` |
| 4 | `BookingService` → `BookingService` | `notifyObservers(booking, null)` | gli osservatori vengono avvisati, lo stato di prima è `null` |
| 5 | `BookingService` → `NotificationService` | `onStatusChanged(booking, null)` | una chiamata per ogni osservatore (il `loop` del diagramma) |
| 6 | `NotificationService` → `Notification` | `«create» Notification(recipient, text, createdAt)` | crea due notifiche, una per il passeggero e una per il conducente (FUN.13) |
| 7 | `BookingService` → `Passenger` | `booking` | la prenotazione creata torna al passeggero |
| 8 | `BookingService` → `Passenger` | `IllegalStateException` | `[else]`: se non ci sono posti liberi la prenotazione non viene creata |

**Fase 2: accettazione del conducente (FUN.11).**

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 9 | `Driver` → `BookingService` | `accept(booking)` | `BookingService.accept`, che non restituisce niente |
| 10 | `BookingService` → `Booking` | `confirm()` | `Booking.confirm` controlla che la prenotazione sia `REQUESTED` |
| 11 | `Booking` → `Ride` | `takeSeat()` | `Ride.takeSeat` toglie un posto libero, poi la prenotazione diventa `CONFIRMED` |
| 12 | `BookingService` → `BookingService` | `notifyObservers(booking, REQUESTED)` | gli osservatori vengono avvisati, lo stato di prima è `REQUESTED` |
| 13 | `BookingService` → `NotificationService` | `onStatusChanged(booking, REQUESTED)` | crea di nuovo le due notifiche (FUN.13) |
| 14 | `BookingService` → `Driver` | `IllegalStateException` | `[else]`: la conferma non va a buon fine e la prenotazione resta `REQUESTED` |

Cose da sapere:

* **La richiesta non occupa il posto.** Il posto si toglie solo quando il conducente accetta (messaggio 11).
* **Altri controlli di `requestSeat`.** Prima di creare la prenotazione, `requestSeat` controlla anche che i giorni scelti siano giorni del passaggio, che il passaggio sia `ACTIVE` e che il passeggero non abbia già una prenotazione `REQUESTED` o `CONFIRMED` per quel passaggio. Se un controllo non va, lancia un'eccezione (lo dice una nota del diagramma).
* **Quando l'accettazione non riesce.** L'`IllegalStateException` del messaggio 14 la lancia `Booking.confirm`, se la prenotazione non è più `REQUESTED`, oppure `Ride.takeSeat`, se il passaggio è annullato o i posti sono finiti. In tutti i casi lo stato non cambia (nota nel diagramma).
* **Observer.** `BookingService` avvisa i `BookingObserver` registrati e `NotificationService` è uno di questi: a ogni cambio di stato crea una notifica per il passeggero e una per il conducente (note nel diagramma).
* **Cosa non è disegnato.** Il diagramma non mostra le pagine web: chi può fare cosa (per esempio che solo il conducente del passaggio possa accettare una richiesta, NFR.4) si controlla lì.
* **Requisiti:** FUN.10 (richiesta del posto), FUN.11 (accettazione) e FUN.13 (notifiche).

### Diagramma di Comunicazione (Communication Diagram)

![Diagramma di comunicazione di tutta l'app](../immagini/Communication_Viavai.png)

Il diagramma mostra come collaborano gli oggetti di tutta l'applicazione, dalla registrazione di un utente all'accettazione di un posto. Come nel diagramma di sequenza i messaggi sono numerati, ma qui si vede soprattutto chi parla con chi: l'ordine lo dà il numero. I messaggi da 1 a 15 sono lo scenario principale: registrazione e veicolo (1-5), pubblicazione del passaggio con il controllo del prezzo (6-9), ricerca (10), richiesta del posto (11-12), lettura delle richieste (13), accettazione (14) e notifiche (15). I messaggi da 16 a 21 sono altre azioni, indipendenti tra loro: rifiutare, annullare una prenotazione, annullare un passaggio e far scadere le richieste.

I colori sono gli stessi del diagramma delle classi: azzurro per il package `user`, verde per `ride` e viola per `booking`.Gli attori sono disegnati come omini, con il contorno grigio. Le frecce e i testi dei messaggi hanno un colore per gruppo: azzurro per 1-5, verde per 6-10, viola per 11-15 e arancione per 16-21. La legenda è in alto a destra.

**Gli oggetti.** Sono 14: due attori e dodici oggetti del codice.

| Oggetto | Che cos'è |
|---|---|
| `: Driver` | Il conducente (attore). |
| `: Passenger` | Il passeggero (attore). Anche un visitatore senza account può cercare un passaggio (FUN.9). |
| `: UserService` | Registra gli utenti, li cerca dall'email e aggiunge i veicoli ai conducenti. |
| `: User` | L'utente registrato: nome, cognome, email, password cifrata e ruolo. |
| `: Vehicle` | Il veicolo del conducente: modello, targa e posti (almeno 2). |
| `: RideBuilder` | Raccoglie i dati del passaggio e lo crea (pattern Builder). |
| `: Ride` | Il passaggio, che nasce nello stato `ACTIVE`. |
| `: RideService` | Pubblica i passaggi controllando il prezzo, li cerca e li annulla. |
| `: ZoneDistanceTable` | I chilometri tra le zone. Ce n'è una sola in tutta l'applicazione (pattern Singleton). |
| `: CostSharingPricingStrategy` | Calcola il prezzo massimo (pattern Strategy). |
| `: BookingService` | Crea le richieste di posto e le fa accettare, rifiutare, annullare o scadere. |
| `: Booking` | La prenotazione, che nasce nello stato `REQUESTED`. |
| `: NotificationService` | L'osservatore delle prenotazioni: crea le notifiche e le dà a chi le chiede (pattern Observer). |
| `: Notification` | Il messaggio per un utente: destinatario, testo e momento. |

**Utenti e veicoli (FUN.1-FUN.4).**

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 1 | `Driver` → `User` | `«create» User(firstName, lastName, email, password)` | nasce l'utente (FUN.1); la password è già cifrata (NFR.4) |
| 2 | `Driver` → `UserService` | `register(user, role)` | `UserService.register` (FUN.1, FUN.2): controlla che l'email non sia già usata |
| 2.1 | `UserService` → `User` | `setRole(role)` | dà il ruolo all'utente e lo salva |
| 3 | `Driver` → `UserService` | `user = findByEmail(email)` | accesso (FUN.3): Spring Security cerca l'utente dall'email e controlla la password cifrata (NFR.4) |
| 4 | `Driver` → `Vehicle` | `«create» Vehicle(model, plate, seats)` | nasce il veicolo (FUN.4): servono almeno 2 posti, perché uno è del conducente |
| 5 | `Driver` → `UserService` | `addVehicle(driver, vehicle)` | il veicolo viene aggiunto al conducente (FUN.4) |

**Pubblicazione del passaggio e prezzo (FUN.5-FUN.8) e ricerca (FUN.9).**

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 6 | `Driver` → `RideBuilder` | `driver(driver), vehicle(vehicle), route(from, to), schedule(time, days), offeredSeats(seats), price(price)` | i metodi di `RideBuilder` chiamati uno dopo l'altro (FUN.5), disegnati in un solo messaggio; punto d'incontro, note, pedaggi e bagagli sono facoltativi e non si disegnano |
| 7 | `Driver` → `RideBuilder` | `ride = build()` | `RideBuilder.build` controlla i dati prima di creare il passaggio (FUN.8) |
| 7.1 | `RideBuilder` → `Ride` | `«create» Ride(driver, vehicle, from, to, time, days, seats, price, ...)` | nasce il passaggio, nello stato `ACTIVE`, se i controlli di `build` vanno bene; i puntini sono i dati facoltativi |
| 8 | `Driver` → `RideService` | `max = maxPrice(from, to, seats)` | la pagina chiede il prezzo massimo per mostrarlo al conducente (FUN.6, FUN.7) |
| 8.1 | `RideService` → `ZoneDistanceTable` | `km = getKm(from, to)` | i chilometri tra le due zone, 0 tra una zona e se stessa |
| 8.2 | `RideService` → `CostSharingPricingStrategy` | `max = maxPrice(km, seats + 1)` | chilometri × 0,20 € ÷ persone in auto, per difetto al centesimo (FUN.6); le persone in auto sono i posti offerti più il conducente, per questo `seats + 1` |
| 9 | `Driver` → `RideService` | `publishRide(ride)` | `RideService.publishRide` calcola di nuovo il massimo come in 8 (FUN.6, FUN.7) |
| 9.1 | `RideService` → `RideService` | `[price <= max] rides.add(ride)` | il passaggio viene salvato; per ora l'elenco è in memoria, con il database cambierà solo questo messaggio |
| 9a | `RideService` → `Driver` | `[price <= max] ride` | il passaggio è pubblicato; un prezzo uguale al massimo va bene (FUN.7) |
| 9b | `RideService` → `Driver` | `[else] IllegalArgumentException` | il prezzo supera il massimo e il passaggio non viene salvato (FUN.7, NFR.3) |
| 10 | `Passenger` → `RideService` | `rides = search(from, to, day, time)` | cerca da zero a due passaggi con posti liberi (FUN.9); può farlo anche un visitatore senza account |

**Richiesta, accettazione e notifiche (FUN.10, FUN.11, FUN.13).**

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 11 | `Passenger` → `BookingService` | `requestSeat(ride, passenger, days)` | `BookingService.requestSeat` (FUN.10), come nel diagramma di sequenza |
| 11.1 | `BookingService` → `Ride` | `freeSeats = getFreeSeats()` | controlla che ci siano posti liberi; la richiesta non li toglie |
| 11.2 | `BookingService` → `Booking` | `«create» Booking(ride, passenger, days, requestedAt)` | se c'è posto nasce la prenotazione, nello stato `REQUESTED` |
| 11.3 | `BookingService` → `NotificationService` | `onStatusChanged(booking, null)` | Observer: nel codice passa da `notifyObservers` (FUN.13); lo stato di prima è `null` perché la prenotazione è nuova |
| 11.3.1 | `NotificationService` → `Notification` | `«create» Notification(recipient, text, createdAt)` | nascono due notifiche, una per il passeggero e una per il conducente |
| 12 | `BookingService` → `Passenger` | `booking` | la prenotazione creata torna al passeggero |
| 13 | `Driver` → `BookingService` | `requests = getBookingsForRide(ride)` | il conducente vede le richieste dei suoi passaggi (FUN.11) |
| 14 | `Driver` → `BookingService` | `accept(booking)` | `BookingService.accept` (FUN.11) |
| 14.1 | `BookingService` → `Booking` | `confirm()` | la prenotazione passa a `CONFIRMED` |
| 14.1.1 | `Booking` → `Ride` | `takeSeat()` | il passaggio toglie un posto libero: il posto si occupa solo qui |
| 14.2 | `BookingService` → `NotificationService` | `onStatusChanged(booking, REQUESTED)` | lo stato di prima è `REQUESTED` |
| 14.2.1 | `NotificationService` → `Notification` | `«create» Notification(recipient, text, createdAt)` | di nuovo due notifiche, una per ognuno |
| 15 | `Passenger` → `NotificationService` | `notifications = getNotifications(user)` | il passeggero legge le sue notifiche, dalla più recente (FUN.13); le legge allo stesso modo anche il conducente |

**Altre azioni (FUN.11, FUN.12, FUN.14, FUN.15).** Ognuna parte da una situazione diversa.

| N. | Da → A | Messaggio | Nel codice |
|---|---|---|---|
| 16 | `Driver` → `BookingService` | `reject(booking)` | il conducente rifiuta la richiesta (FUN.11) |
| 16.1 | `BookingService` → `Booking` | `reject()` | la prenotazione passa a `REJECTED` |
| 16.2 | `BookingService` → `NotificationService` | `onStatusChanged(booking, REQUESTED)` | notifica come in 11.3 e 11.3.1 (FUN.13) |
| 17 | `Passenger` → `BookingService` | `bookings = getBookingsForPassenger(passenger)` | il passeggero vede le sue prenotazioni (FUN.12) |
| 18 | `Passenger` → `BookingService` | `cancel(booking)` | il passeggero annulla la prenotazione (FUN.12) |
| 18.1 | `BookingService` → `Booking` | `cancel()` | la prenotazione passa a `CANCELLED` |
| 18.1.1 | `Booking` → `Ride` | `[confirmed] releaseSeat()` | se la prenotazione era confermata, il posto torna libero (FUN.12) |
| 18.2 | `BookingService` → `NotificationService` | `onStatusChanged(booking, previous)` | notifica come in 11.3 e 11.3.1; lo stato di prima è `REQUESTED` o `CONFIRMED` |
| 19 | `Driver` → `RideService` | `cancelRide(ride)` | il conducente annulla il passaggio (FUN.14) |
| 19.1 | `RideService` → `Ride` | `cancel()` | il passaggio passa a `CANCELLED` |
| 20 | `Driver` → `BookingService` | `cancelAllForRide(ride)` | dopo `cancelRide` annulla le prenotazioni richieste o confermate del passaggio (FUN.14) |
| 20.1 | `BookingService` → `Booking` | `*[each active booking] cancel()` | per ogni prenotazione richiesta o confermata del passaggio |
| 20.2 | `BookingService` → `NotificationService` | `onStatusChanged(booking, previous)` | notifica come in 11.3 e 11.3.1: avvisa i passeggeri (FUN.14) |
| 21 | `BookingService` → `BookingService` | `expireOldRequests()` | le richieste senza risposta da 48 ore passano a `EXPIRED` (FUN.15); oggi non lo chiama nessuno, lo farà un timer dell'applicazione web |
| 21.1 | `BookingService` → `Booking` | `*[request older than 48 h] expire()` | per ogni richiesta ancora senza risposta dopo 48 ore |
| 21.2 | `BookingService` → `NotificationService` | `onStatusChanged(booking, REQUESTED)` | notifica come in 11.3 e 11.3.1: avvisa il passeggero (FUN.15) |

Cose da sapere:

* **Come si legge un numero.** Un numero con i punti, come 11.3.1, è una chiamata fatta durante il messaggio con il numero prima: la 11.3.1 nasce mentre si esegue la 11.3. Le lettere 9a e 9b sono le due risposte possibili al messaggio 9. Tra parentesi quadre c'è la condizione perché il messaggio parta e l'asterisco vuol dire che il messaggio si ripete.
* **Pattern.** Builder (`RideBuilder`, messaggi 6-7), Strategy (`CostSharingPricingStrategy`, messaggio 8.2), Singleton (`ZoneDistanceTable`, messaggio 8.1) e Observer (`NotificationService`, messaggio 11.3).
* **Eccezioni.** Se l'email è già usata, `register` lancia `IllegalArgumentException` (FUN.1). Se i posti sono finiti, `requestSeat` e `accept` lanciano `IllegalStateException`: si vede nel diagramma di sequenza (suoi messaggi 8 e 14).
* **Cosa non è disegnato.** Le pagine web, il database H2 (oggi i dati stanno in memoria, per questo il messaggio 9.1 è un `rides.add`) e FUN.16, che è un could have e non è nella prima versione.
* **Le note** del diagramma sono sei e spiegano lo scenario, la registrazione, il Builder, il prezzo e la ricerca, l'Observer e le azioni dei messaggi 16-21.
* **Requisiti:** FUN.1-FUN.15, NFR.3 (il prezzo è controllato anche dall'API REST) e NFR.4 (registrazione e accesso con Spring Security).

### Diagramma dei Componenti (Component Diagram)

![Diagramma dei componenti di Viavai](../immagini/Component_Viavai.png)

Il diagramma mostra di quali componenti è fatta Viavai e come si collegano. I componenti stanno in due moduli: `VVI_webapp` (war), con pagine, controller e accesso ai dati, e `VVI_core` (jar), con la logica in Java semplice, senza Spring. In arancione ci sono le parti esterne: il browser, il database H2 (che gira dentro l'applicazione, NFR.2) e la libreria dei log Log4j2 (NFR.8). Lo stile è client-server, a livelli (pagine e controller, logica, dati), con MVC per le pagine.

**Come si legge.** Il cerchio è un'interfaccia fornita da un componente; chi la richiede ci arriva con un semicerchio. La freccia tratteggiata vuol dire «usa». I colori sono quelli del diagramma delle classi (azzurro `user`, verde `ride`, viola `booking`), in più grigio per `VVI_webapp` e arancione per le parti esterne.

**I componenti.**

| Componente | Modulo | Che cosa fa |
|---|---|---|
| Controller web | `VVI_webapp` | i controller Spring MVC di pagina iniziale, accesso, registrazione (FUN.1, FUN.2) e veicoli (FUN.4), più la scelta della lingua (`LanguageConfig`, GUI.1) |
| Pagine JSP | `VVI_webapp` | le pagine `index`, `login`, `registrazione` e `veicoli` |
| Testi it/en | `VVI_webapp` | i testi in italiano e in inglese (`MessageSource`) |
| Sicurezza | `VVI_webapp` | Spring Security: accesso, uscita e password cifrate con BCrypt (FUN.3, NFR.4) |
| CoreConfig | `VVI_webapp` | crea i servizi di `VVI_core` e collega `NotificationService` a `BookingService` (FUN.13) |
| Accesso ai dati | `VVI_webapp` | package `data`: realizza `UserRepository` con Spring Data JPA, per utenti e veicoli |
| API REST | `VVI_webapp` | le operazioni su passaggi e prenotazioni (**prevista, non ancora nel codice**) |
| Scadenza richieste | `VVI_webapp` | un timer che chiama `expireOldRequests()`: le richieste scadono dopo 48 ore, FUN.15 (**previsto, non ancora nel codice**) |
| `user`, `ride`, `booking` | `VVI_core` | la logica, con le classi del diagramma delle classi |

**Le interfacce.**

| Interfaccia | La fornisce | La usa |
|---|---|---|
| HTTP | `VVI_webapp` | Browser |
| `PasswordEncoder` | Sicurezza | Controller web |
| `Repository` (oggi `UserRepository`) | Accesso ai dati | `VVI_core` |
| `UserService` | `user` | Sicurezza e Controller web; in futuro anche API REST |
| `RideService` | `ride` | in futuro Controller web e API REST |
| `BookingService` | `booking` | in futuro Controller web, API REST e Scadenza richieste |
| `NotificationService` | `booking` | in futuro Controller web e API REST |

Cose da sapere:

* **Connettori.** Tra browser e applicazione c'è HTTP, tra `VVI_webapp` e `VVI_core` ci sono chiamate di metodo (stessa applicazione), tra Accesso ai dati e H2 c'è JDBC.
* **Niente cicli (NFR.5).** `ride` usa `user`, `booking` usa `ride` e `user`, e `VVI_core` non usa mai `VVI_webapp`: l'interfaccia `UserRepository` sta in `VVI_core` e la realizza `VVI_webapp`.
* **Cosa non è ancora nel codice.** API REST, Scadenza richieste e le pagine di passaggi, prenotazioni e notifiche (quindi anche i collegamenti di Controller web con `RideService`, `BookingService` e `NotificationService`). In H2 oggi ci sono solo utenti e veicoli: passaggi, prenotazioni e notifiche stanno ancora in memoria.

### Diagramma dei Package (Package Diagram)

![Diagramma dei package di Viavai](../immagini/Package_Viavai.png)

Il diagramma mostra come è diviso il codice in package e quali package usano quali. I moduli sono due: `VVI_core` (jar), con la logica in Java semplice, e `VVI_webapp` (war), con le pagine, la configurazione e l'accesso ai dati. Le frecce tratteggiate vanno da chi usa a chi è usato, sono ricavate dagli `import` del codice e hanno scritte accanto le classi usate. I colori di `user` (azzurro), `ride` (verde) e `booking` (viola) sono quelli del diagramma delle classi; grigio per `VVI_webapp` e arancione per `data`.

| Package | Modulo | Che cosa contiene | Usa |
|---|---|---|---|
| `it.unibg.viavai.user` | `VVI_core` | utenti, ruoli e veicoli | nessun altro package |
| `it.unibg.viavai.ride` | `VVI_core` | passaggi, zone e prezzo | `user` |
| `it.unibg.viavai.booking` | `VVI_core` | prenotazioni e notifiche | `ride`, `user` |
| `it.unibg.viavai.web` | `VVI_webapp` | controller, configurazione Spring, sicurezza e lingua | `user`, `ride`, `booking` |
| `it.unibg.viavai.data` | `VVI_webapp` | salva utenti e veicoli nel database H2 | `user` |
| `it.unibg.viavai` | `VVI_webapp` | `ViavaiApplication`, che avvia l'applicazione | - |

Cose da sapere:

* **Niente cicli (NFR.5).** `booking` usa `ride` e `user`, `ride` usa `user`: le frecce non tornano mai indietro.
* **`VVI_core` è Java semplice.** Non usa Spring né `VVI_webapp`; per i log usa solo `log4j-api` (NFR.8).
* **Accesso ai dati (NFR.2).** L'interfaccia `UserRepository` sta in `user` e `data` la realizza con `JpaUserRepository`. `web` non usa `data`: è Spring che passa il repository a `UserService` (dependency injection).
* **Annullare un passaggio (FUN.14).** Si chiamano `RideService.cancelRide` e poi `BookingService.cancelAllForRide`, così `ride` non dipende da `booking`.
* **Cosa c'è oggi.** `web` usa `ride` e `booking` solo per creare i servizi: le pagine di passaggi, prenotazioni e notifiche sono previste. In H2 ci sono solo utenti e veicoli.
