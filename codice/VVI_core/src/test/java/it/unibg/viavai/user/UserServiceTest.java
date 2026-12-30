package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class UserServiceTest {

    private User nuovoUtente(String email) {
        return new User("Anna", "Bianchi", email, "segreta");
    }

    @Test
    void registraUnUtenteConIlRuoloScelto() {
        UserService service = new UserService();
        User user = nuovoUtente("anna@example.com");

        User registrato = service.register(user, new PassengerRole());

        assertSame(user, registrato);
        assertTrue(registrato.isPassenger());
    }

    @Test
    void ritrovaUnUtenteRegistratoDallEmail() {
        UserService service = new UserService();
        User user = service.register(nuovoUtente("anna@example.com"), new DriverRole());

        assertSame(user, service.findByEmail("anna@example.com"));
    }

    @Test
    void laRicercaPerEmailIgnoraMaiuscoleEMinuscole() {
        UserService service = new UserService();
        User user = service.register(nuovoUtente("anna@example.com"), new DriverRole());

        assertSame(user, service.findByEmail("ANNA@Example.com"));
    }

    @Test
    void nonTrovaUnUtenteNonRegistrato() {
        UserService service = new UserService();

        assertNull(service.findByEmail("nessuno@example.com"));
    }

    @Test
    void rifiutaUnaSecondaRegistrazioneConLaStessaEmail() {
        UserService service = new UserService();
        service.register(nuovoUtente("anna@example.com"), new PassengerRole());

        assertThrows(IllegalArgumentException.class,
                () -> service.register(nuovoUtente("anna@example.com"), new DriverRole()));
    }

    @Test
    void rifiutaLaStessaEmailScrittaConMaiuscoleDiverse() {
        UserService service = new UserService();
        service.register(nuovoUtente("anna@example.com"), new PassengerRole());

        assertThrows(IllegalArgumentException.class,
                () -> service.register(nuovoUtente("Anna@Example.com"), new DriverRole()));
    }

    @Test
    void rifiutaUnaRegistrazioneSenzaRuolo() {
        UserService service = new UserService();

        assertThrows(IllegalArgumentException.class,
                () -> service.register(nuovoUtente("anna@example.com"), null));
    }

    @Test
    void aggiungeUnVeicoloAlConducente() {
        UserService service = new UserService();
        DriverRole driver = new DriverRole();
        Vehicle vehicle = new Vehicle("Fiat Panda", "AB123CD", 5);

        service.addVehicle(driver, vehicle);

        assertEquals(1, driver.getVehicles().size());
        assertSame(vehicle, driver.getVehicles().get(0));
    }

    @Test
    void siRitrovaUnUtenteDalSuoRuolo() {
        UserService service = new UserService();
        User anna = service.register(new User("Anna", "Bianchi", "anna@example.com", "segreta"),
                new PassengerRole());
        User luca = service.register(new User("Luca", "Verdi", "luca@example.com", "segreta"),
                new PassengerRole());

        assertSame(anna, service.findByRole(anna.getRole()));
        assertSame(luca, service.findByRole(luca.getRole()));
        assertNull(service.findByRole(new PassengerRole()));
        assertNull(service.findByRole(null));
    }
}