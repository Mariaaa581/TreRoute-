package it.unibg.viavai.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Controlla che cosa UserService chiede al repository, con Mockito al posto del database.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceRepositoryTest {

    @Mock
    private UserRepository repository;

    private User nuovoUtente(String email) {
        return new User("Anna", "Bianchi", email, "segreta");
    }

    @Test
    void laRegistrazioneSalvaLUtenteConLEmailInMinuscolo() {
        User user = nuovoUtente("  Anna@Example.com ");

        new UserService(repository).register(user, new PassengerRole());

        verify(repository).save("anna@example.com", user);
    }

    @Test
    void unEmailGiaPresenteNonVieneSalvata() {
        when(repository.findByEmail("anna@example.com")).thenReturn(nuovoUtente("anna@example.com"));
        UserService service = new UserService(repository);
        User secondo = nuovoUtente("anna@example.com");

        assertThrows(IllegalArgumentException.class, () -> service.register(secondo, new DriverRole()));

        verify(repository, never()).save(anyString(), any());
    }

    @Test
    void laRicercaChiedeAlRepositoryLEmailInMinuscolo() {
        User user = nuovoUtente("anna@example.com");
        when(repository.findByEmail("anna@example.com")).thenReturn(user);

        assertSame(user, new UserService(repository).findByEmail("ANNA@example.com"));
    }

    @Test
    void unVeicoloAggiuntoVieneSalvato() {
        DriverRole driver = new DriverRole();
        Vehicle auto = new Vehicle("Fiat Panda", "AB123CD", 5);

        new UserService(repository).addVehicle(driver, auto);

        verify(repository).saveVehicle(driver, auto);
        assertEquals(List.of(auto), driver.getVehicles());
    }

    @Test
    void unVeicoloMancanteNonArrivaAlRepository() {
        UserService service = new UserService(repository);
        DriverRole driver = new DriverRole();

        assertThrows(IllegalArgumentException.class, () -> service.addVehicle(driver, null));

        verify(repository, never()).saveVehicle(any(), any());
    }
}