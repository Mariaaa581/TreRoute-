package it.unibg.viavai.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RideServiceTest {

    private final Zone bergamo = new Zone("Bergamo");
    private final Zone seriate = new Zone("Seriate");
    private final Zone dalmine = new Zone("Dalmine");

    private ZoneDistanceTable table;
    private RideService service;
    private DriverRole driver;
    private Vehicle car;

    @BeforeEach
    void preparaServizioDistanzeEConducente() {
        table = ZoneDistanceTable.getInstance();
        table.load(List.of(new ZoneDistance(seriate, dalmine, new BigDecimal("14.0"))));
        service = new RideService(new CostSharingPricingStrategy(), table);
        driver = new DriverRole();
        car = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(car);
    }

    @AfterEach
    void svuotaLaTabellaDelleDistanze() {
        table.load(List.of());
    }

    private Ride passaggio(LocalTime orario, int posti, String prezzo) {
        return new RideBuilder()
                .driver(driver)
                .vehicle(car)
                .route(seriate, dalmine)
                .schedule(orario, Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))
                .offeredSeats(posti)
                .price(new BigDecimal(prezzo))
                .build();
    }

    private Ride pubblica(LocalTime orario) {
        return service.publishRide(passaggio(orario, 3, "0.70"));
    }

    private List<Ride> cerca(LocalTime orario) {
        return service.search(seriate, dalmine, DayOfWeek.MONDAY, orario);
    }

    // prezzo massimo (FUN.6)

    @Test
    void ilPrezzoMassimoSegueLEsempioDelRequisitoFun6() {
        // Seriate-Dalmine 14 km, 3 posti offerti più il conducente: 14 × 0,20 ÷ 4
        assertEquals(new BigDecimal("0.70"), service.maxPrice(seriate, dalmine, 3));
    }

    @Test
    void ilPrezzoMassimoVaBeneNeiDueSensi() {
        assertEquals(service.maxPrice(seriate, dalmine, 3), service.maxPrice(dalmine, seriate, 3));
    }

    @Test
    void conPiuPostiOffertiIlPrezzoMassimoScende() {
        assertEquals(new BigDecimal("1.40"), service.maxPrice(seriate, dalmine, 1));
        assertEquals(new BigDecimal("0.56"), service.maxPrice(seriate, dalmine, 4));
    }

    @Test
    void senzaPostiOffertiIlPrezzoMassimoLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> service.maxPrice(seriate, dalmine, 0));
    }

    @Test
    void seLaDistanzaNonEInTabellaIlPrezzoMassimoLanciaUnErrore() {
        assertThrows(IllegalArgumentException.class, () -> service.maxPrice(bergamo, dalmine, 3));
    }

    @Test
    void ilServizioSenzaArgomentiUsaLaTabellaUnicaELaRegolaDelleSpese() {
        assertEquals(new BigDecimal("0.70"), new RideService().maxPrice(seriate, dalmine, 3));
    }

    @Test
    void ilServizioVuoleLaRegolaDeiPrezziELaTabella() {
        assertThrows(IllegalArgumentException.class, () -> new RideService(null, table));
        assertThrows(IllegalArgumentException.class, () -> new RideService(new CostSharingPricingStrategy(), null));
    }

    @Test
    void siPuoCambiareLaRegolaDeiPrezzi() {
        RideService fisso = new RideService((km, persone) -> new BigDecimal("1.00"), table);

        fisso.publishRide(passaggio(LocalTime.of(7, 30), 3, "1.00"));

        assertThrows(IllegalArgumentException.class,
                () -> fisso.publishRide(passaggio(LocalTime.of(8, 30), 3, "1.01")));
    }

    // pubblicazione e controllo del prezzo (FUN.5 e FUN.7)

    @Test
    void pubblicaUnPassaggioConUnPrezzoSottoIlMassimo() {
        Ride ride = passaggio(LocalTime.of(7, 30), 3, "0.50");

        assertSame(ride, service.publishRide(ride));
        assertEquals(List.of(ride), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void unPrezzoUgualeAlMassimoVaBene() {
        Ride ride = passaggio(LocalTime.of(7, 30), 3, "0.70");

        assertSame(ride, service.publishRide(ride));
    }

    @Test
    void unPrezzoAppenaSopraIlMassimoNonVaBene() {
        Ride ride = passaggio(LocalTime.of(7, 30), 3, "0.71");

        assertThrows(IllegalArgumentException.class, () -> service.publishRide(ride));
    }

    @Test
    void unPassaggioConIlPrezzoTroppoAltoNonVieneSalvato() {
        Ride ride = passaggio(LocalTime.of(7, 30), 3, "0.71");

        assertThrows(IllegalArgumentException.class, () -> service.publishRide(ride));

        assertTrue(cerca(LocalTime.of(7, 0)).isEmpty());
    }

    @Test
    void unPrezzoZeroVaBene() {
        Ride ride = passaggio(LocalTime.of(7, 30), 3, "0");

        assertSame(ride, service.publishRide(ride));
    }

    @Test
    void nonSiPubblicaDueVolteLoStessoPassaggio() {
        Ride ride = pubblica(LocalTime.of(7, 30));

        assertThrows(IllegalArgumentException.class, () -> service.publishRide(ride));
    }

    @Test
    void nonSiPubblicaUnPassaggioNullo() {
        assertThrows(IllegalArgumentException.class, () -> service.publishRide(null));
    }

    // ricerca (FUN.9)

    @Test
    void laRicercaTrovaIlPassaggioDelGiornoEDellaTrattaCercati() {
        Ride ride = pubblica(LocalTime.of(7, 30));

        assertEquals(List.of(ride), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void laRicercaTrovaIlPassaggioAncheConOrarioUgualeAllaPartenza() {
        Ride ride = pubblica(LocalTime.of(7, 30));

        assertEquals(List.of(ride), cerca(LocalTime.of(7, 30)));
    }

    @Test
    void laRicercaNonMostraIPassaggiGiaPartitiRispettoAllOrarioCercato() {
        pubblica(LocalTime.of(7, 30));

        assertTrue(cerca(LocalTime.of(7, 31)).isEmpty());
    }

    @Test
    void laRicercaTieneContoDelGiornoDellaSettimana() {
        pubblica(LocalTime.of(7, 30));

        assertTrue(service.search(seriate, dalmine, DayOfWeek.TUESDAY, LocalTime.of(7, 0)).isEmpty());
        assertEquals(1, service.search(seriate, dalmine, DayOfWeek.WEDNESDAY, LocalTime.of(7, 0)).size());
    }

    @Test
    void laRicercaTieneContoDelleZone() {
        pubblica(LocalTime.of(7, 30));

        assertTrue(service.search(dalmine, seriate, DayOfWeek.MONDAY, LocalTime.of(7, 0)).isEmpty());
        assertTrue(service.search(bergamo, dalmine, DayOfWeek.MONDAY, LocalTime.of(7, 0)).isEmpty());
    }

    @Test
    void laRicercaSaltaIPassaggiSenzaPostiLiberi() {
        Ride ride = pubblica(LocalTime.of(7, 30));
        ride.takeSeat();
        ride.takeSeat();
        ride.takeSeat();

        assertTrue(cerca(LocalTime.of(7, 0)).isEmpty());
    }

    @Test
    void laRicercaSaltaIPassaggiAnnullati() {
        Ride ride = pubblica(LocalTime.of(7, 30));
        service.cancelRide(ride);

        assertTrue(cerca(LocalTime.of(7, 0)).isEmpty());
    }

    @Test
    void senzaPassaggiLaRicercaDaUnElencoVuoto() {
        assertTrue(cerca(LocalTime.of(7, 0)).isEmpty());
    }

    @Test
    void laRicercaMostraAlMassimoDuePassaggiInOrdineDiOrario() {
        pubblica(LocalTime.of(9, 0));
        Ride presto = pubblica(LocalTime.of(7, 30));
        Ride dopo = pubblica(LocalTime.of(8, 15));

        assertEquals(List.of(presto, dopo), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void ilSecondoPassaggioEIlPrimoCheParteAlmenoTrentaMinutiDopoIlPrimo() {
        Ride primo = pubblica(LocalTime.of(7, 30));
        pubblica(LocalTime.of(7, 45));
        Ride secondo = pubblica(LocalTime.of(8, 30));

        assertEquals(List.of(primo, secondo), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void trentaMinutiEsattiDopoIlPrimoVanno() {
        Ride primo = pubblica(LocalTime.of(7, 30));
        Ride secondo = pubblica(LocalTime.of(8, 0));

        assertEquals(List.of(primo, secondo), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void ventinoveMinutiDopoIlPrimoNonBastano() {
        Ride primo = pubblica(LocalTime.of(7, 30));
        pubblica(LocalTime.of(7, 59));

        assertEquals(List.of(primo), cerca(LocalTime.of(7, 0)));
    }

    @Test
    void laRicercaVuoleZoneGiornoEOrario() {
        LocalTime sette = LocalTime.of(7, 0);

        assertThrows(IllegalArgumentException.class, () -> service.search(null, dalmine, DayOfWeek.MONDAY, sette));
        assertThrows(IllegalArgumentException.class, () -> service.search(seriate, null, DayOfWeek.MONDAY, sette));
        assertThrows(IllegalArgumentException.class, () -> service.search(seriate, dalmine, null, sette));
        assertThrows(IllegalArgumentException.class, () -> service.search(seriate, dalmine, DayOfWeek.MONDAY, null));
    }

    // annullamento (FUN.14)

    @Test
    void annullaUnPassaggioPubblicato() {
        Ride ride = pubblica(LocalTime.of(7, 30));

        service.cancelRide(ride);

        assertEquals(RideStatus.CANCELLED, ride.getStatus());
    }

    @Test
    void nonSiAnnullaUnPassaggioNonPubblicatoONullo() {
        Ride nonPubblicato = passaggio(LocalTime.of(7, 30), 3, "0.70");

        assertThrows(IllegalArgumentException.class, () -> service.cancelRide(nonPubblicato));
        assertThrows(IllegalArgumentException.class, () -> service.cancelRide(null));
    }

    // identificativo e dettaglio (GUI.8)

    @Test
    void ogniPassaggioPubblicatoHaUnIdentificativoDiverso() {
        Ride primo = pubblica(LocalTime.of(7, 0));
        Ride secondo = pubblica(LocalTime.of(8, 0));

        assertNotNull(primo.getId());
        assertNotEquals(primo.getId(), secondo.getId());
    }

    @Test
    void siRitrovaUnPassaggioDalSuoIdentificativo() {
        Ride ride = pubblica(LocalTime.of(7, 0));

        assertSame(ride, service.findById(ride.getId()).orElseThrow());
        assertTrue(service.findById(ride.getId() + 1).isEmpty());
        assertTrue(service.findById(null).isEmpty());
    }

    // i passaggi del conducente (GUI.13)

    @Test
    void ilConducenteVedeISuoiPassaggiAncheAnnullatiInOrdineDiOrario() {
        Ride tardi = pubblica(LocalTime.of(18, 0));
        Ride presto = pubblica(LocalTime.of(7, 0));
        service.cancelRide(tardi);

        assertEquals(List.of(presto, tardi), service.getRidesForDriver(driver));
    }

    @Test
    void unAltroConducenteNonVedeQueiPassaggi() {
        pubblica(LocalTime.of(7, 0));

        assertTrue(service.getRidesForDriver(new DriverRole()).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> service.getRidesForDriver(null));
    }
}