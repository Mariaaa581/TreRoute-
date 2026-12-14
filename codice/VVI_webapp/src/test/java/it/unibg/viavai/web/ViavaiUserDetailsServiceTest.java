package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.user.DriverRole;
import it.unibg.viavai.user.PassengerRole;
import it.unibg.viavai.user.Role;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

/**
 * Prova come {@link ViavaiUserDetailsService} trasforma un utente di Viavai nei dati che servono a Spring Security.
 */
class ViavaiUserDetailsServiceTest {

    private UserService userService;
    private ViavaiUserDetailsService service;

    @BeforeEach
    void preparaIlServizio() {
        userService = new UserService();
        service = new ViavaiUserDetailsService(userService);
    }

    private void registra(String email, Role role) {
        userService.register(new User("Anna", "Bianchi", email, "password-cifrata"), role);
    }

    private List<String> permessiDi(UserDetails details) {
        return details.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
    }

    @Test
    void trovaUnUtenteRegistratoDallEmail() {
        registra("anna@example.com", new PassengerRole());

        UserDetails details = service.loadUserByUsername("anna@example.com");

        assertEquals("anna@example.com", details.getUsername());
        assertEquals("password-cifrata", details.getPassword());
    }

    @Test
    void ilPasseggeroHaIlPermessoDiPasseggero() {
        registra("anna@example.com", new PassengerRole());

        assertEquals(List.of("ROLE_PASSENGER"), permessiDi(service.loadUserByUsername("anna@example.com")));
    }

    @Test
    void ilConducenteHaIlPermessoDiConducente() {
        registra("anna@example.com", new DriverRole());

        assertEquals(List.of("ROLE_DRIVER"), permessiDi(service.loadUserByUsername("anna@example.com")));
    }

    @Test
    void cercaLEmailSenzaDistinguereMaiuscoleEMinuscole() {
        registra("anna@example.com", new PassengerRole());

        UserDetails details = service.loadUserByUsername("ANNA@Example.com");

        assertEquals("anna@example.com", details.getUsername());
    }

    @Test
    void conUnEmailNonRegistrataLanciaUsernameNotFoundException() {
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("nessuno@example.com"));
    }

    @Test
    void ilServizioNonDaPermessiAChiNonHaUnRuolo() {
        userService.register(new User("Anna", "Bianchi", "anna@example.com", "password-cifrata"), new PassengerRole());
        userService.findByEmail("anna@example.com").setRole(null);

        assertTrue(permessiDi(service.loadUserByUsername("anna@example.com")).isEmpty());
    }
}