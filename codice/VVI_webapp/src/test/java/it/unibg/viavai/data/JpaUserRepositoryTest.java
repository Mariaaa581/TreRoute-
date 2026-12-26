package it.unibg.viavai.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import it.unibg.viavai.user.Vehicle;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Utenti e veicoli nel database H2 vero dell'applicazione. Ogni prova usa un'email diversa, perché i dati restano
 * finché l'applicazione di test è accesa.
 */
@SpringBootTest
class JpaUserRepositoryTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserJpaRepository users;

    @Autowired
    private VehicleJpaRepository vehicles;

    private User registra(String email, Role role) {
        return userService.register(new User("Anna", "Bianchi", email, "cifrata"), role);
    }

    /** Un secondo repository che non ha ancora nessun utente in memoria: quello che trova viene dal database. */
    private User rileggi(String emailKey) {
        return new JpaUserRepository(users, vehicles).findByEmail(emailKey);
    }

    @Test
    void laRegistrazioneScriveUnaRigaNelDatabase() {
        User user = registra("Riga.DB@example.com", new DriverRole());

        UserEntity row = users.findByEmailKey("riga.db@example.com").orElseThrow();
        assertEquals(user.getId(), row.getId());
        assertEquals("Riga.DB@example.com", row.getEmail());
        assertEquals("cifrata", row.getPassword());
        assertEquals(UserEntity.RoleType.DRIVER, row.getRole());
    }

    @Test
    void iVeicoliDelConducenteSiRitrovanoNelDatabase() {
        DriverRole driver = (DriverRole) registra("veicoli.db@example.com", new DriverRole()).getRole();
        userService.addVehicle(driver, new Vehicle("Fiat Panda", "AB123CD", 5));
        userService.addVehicle(driver, new Vehicle("Fiat Punto", "EF456GH", 4));

        User riletto = rileggi("veicoli.db@example.com");

        assertTrue(riletto.isDriver());
        List<Vehicle> auto = ((DriverRole) riletto.getRole()).getVehicles();
        assertEquals(List.of("AB123CD", "EF456GH"), auto.stream().map(Vehicle::getPlate).toList());
        assertEquals("Fiat Panda", auto.get(0).getModel());
        assertEquals(5, auto.get(0).getSeats());
        assertNotNull(auto.get(0).getId());
        assertEquals(driver.getVehicles().get(0).getId(), auto.get(0).getId());
    }

    @Test
    void unPasseggeroRilettoDalDatabaseRestaPasseggero() {
        User user = registra("passeggero.db@example.com", new PassengerRole());

        User riletto = rileggi("passeggero.db@example.com");

        assertNotSame(user, riletto);
        assertEquals(user.getId(), riletto.getId());
        assertEquals("Anna", riletto.getFirstName());
        assertEquals("Bianchi", riletto.getLastName());
        assertTrue(riletto.isPassenger());
    }

    @Test
    void loStessoUtenteTornaSempreComeLoStessoOggetto() {
        User user = registra("stesso.db@example.com", new PassengerRole());

        assertSame(user, userService.findByEmail("stesso.db@example.com"));
        assertSame(user, userService.findByEmail("STESSO.db@example.com"));
    }

    @Test
    void unEmailSconosciutaNonTrovaNessuno() {
        assertNull(userService.findByEmail("nessuno.db@example.com"));
    }

    @Test
    void ilDatabaseNonAccettaDueVolteLaStessaEmail() {
        users.save(new UserEntity("Anna", "Bianchi", "doppia.db@example.com", "doppia.db@example.com", "x",
                UserEntity.RoleType.PASSENGER));
        UserEntity seconda = new UserEntity("Anna", "Rossi", "doppia.db@example.com", "doppia.db@example.com", "y",
                UserEntity.RoleType.DRIVER);

        assertThrows(DataIntegrityViolationException.class, () -> users.save(seconda));
    }

    @Test
    void unConducenteNonRegistratoNonPuoSalvareVeicoli() {
        DriverRole driver = new DriverRole();
        Vehicle auto = new Vehicle("Fiat Panda", "AB123CD", 5);

        assertThrows(IllegalArgumentException.class, () -> userService.addVehicle(driver, auto));

        assertTrue(driver.getVehicles().isEmpty());
    }
}