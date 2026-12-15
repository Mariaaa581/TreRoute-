package it.unibg.viavai.web;

import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Dice a Spring Security chi è un utente di Viavai: cerca l'utente dall'email con {@link UserService}
 * e passa a Spring Security la password cifrata e il ruolo. Il controllo della password lo fa
 * Spring Security (requisiti FUN.3 e NFR.4).
 */
@Service
public class ViavaiUserDetailsService implements UserDetailsService {

    private final UserService userService;

    /**
     * Crea il servizio.
     *
     * @param userService il servizio che conosce gli utenti registrati
     */
    public ViavaiUserDetailsService(UserService userService) {
        this.userService = userService;
    }

    /**
     * Cerca l'utente che sta provando ad accedere.
     *
     * @param email l'email scritta nella pagina di accesso
     * @return i dati dell'utente per Spring Security
     * @throws UsernameNotFoundException se nessun utente ha quell'email
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userService.findByEmail(email);
        if (user == null) {
            throw new UsernameNotFoundException("Nessun utente con questa email");
        }
        return org.springframework.security.core.userdetails.User.withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(authoritiesOf(user))
                .build();
    }

    private List<GrantedAuthority> authoritiesOf(User user) {
        if (user.isDriver()) {
            return AuthorityUtils.createAuthorityList("ROLE_DRIVER");
        }
        if (user.isPassenger()) {
            return AuthorityUtils.createAuthorityList("ROLE_PASSENGER");
        }
        return AuthorityUtils.NO_AUTHORITIES;
    }
}