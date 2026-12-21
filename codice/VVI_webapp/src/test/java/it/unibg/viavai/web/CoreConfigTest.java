package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.booking.Booking;
import it.unibg.viavai.booking.BookingService;
import it.unibg.viavai.booking.NotificationService;
import it.unibg.viavai.ride.Ride;
import it.unibg.viavai.ride.RideBuilder;
import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Controlla che {@link CoreConfig} dia a Spring i servizi di VVI_core, e che il servizio delle notifiche
 * ascolti quello delle prenotazioni (design pattern Observer, requisito FUN.13).
 */
@SpringBootTest
class CoreConfigTest {

    private static final Set<DayOfWeek> LUNEDI_E_MERCOLEDI = Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private NotificationService notificationService;

    private User utente(String nome, Role ruolo) {
        User user = new User(nome, "Rossi", nome.toLowerCase() + "@example.com", "segreta");
        user.setRole(ruolo);
        return user;
    }

    private Ride passaggioDi(User conducente) {
        DriverRole driver = (DriverRole) conducente.getRole();
        Vehicle auto = new Vehicle("Fiat Panda", "AB123CD", 5);
        driver.addVehicle(auto);
        return new RideBuilder()
                .driver(driver)
                .vehicle(auto)
                .route(new Zone("Seriate"), new Zone("Dalmine"))
                .schedule(LocalTime.of(7, 30), EnumSet.allOf(DayOfWeek.class))
                .offeredSeats(2)
                .price(new BigDecimal("0.50"))
                .build();
    }

    @Test
    void iQuattroServiziDelNucleoSonoDisponibili() {
        assertNotNull(userService);
        assertNotNull(rideService);
        assertNotNull(bookingService);
        assertNotNull(notificationService);
    }

    @Test
    void ilServizioDeiPassaggiParteSenzaPassaggi() {
        assertTrue(rideService.search(new Zone("Zona senza passaggi"), new Zone("Altra zona senza passaggi"),
                DayOfWeek.MONDAY, LocalTime.of(0, 0)).isEmpty());
    }

    @Test
    void unaRichiestaDiPostoAvvisaPasseggeroEConducenteUnaVoltaSola() {
        User conducente = utente("Marco", new DriverRole());
        User passeggero = utente("Anna", new PassengerRole());
        Ride passaggio = passaggioDi(conducente);

        bookingService.requestSeat(passaggio, (PassengerRole) passeggero.getRole(), LUNEDI_E_MERCOLEDI);

        assertEquals(1, notificationService.getNotifications(passeggero).size());
        assertEquals(1, notificationService.getNotifications(conducente).size());
    }

    @Test
    void ogniCambioDiStatoDellaPrenotazioneAggiungeUnaNotifica() {
        User conducente = utente("Luca", new DriverRole());
        User passeggero = utente("Sara", new PassengerRole());
        Ride passaggio = passaggioDi(conducente);
        Booking prenotazione = bookingService.requestSeat(passaggio, (PassengerRole) passeggero.getRole(),
                LUNEDI_E_MERCOLEDI);

        bookingService.accept(prenotazione);

        assertEquals(2, notificationService.getNotifications(passeggero).size());
        assertEquals(2, notificationService.getNotifications(conducente).size());
        assertFalse(notificationService.getNotifications(passeggero).get(0).getText().isBlank());
    }
}