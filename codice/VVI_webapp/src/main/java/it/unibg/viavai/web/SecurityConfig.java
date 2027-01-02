package it.unibg.viavai.web;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

/**
 * Regole di sicurezza dell'applicazione (requisiti FUN.1, FUN.3, FUN.9 e NFR.4): la pagina iniziale, la ricerca
 * e il dettaglio dei passaggi, l'accesso e la registrazione le vedono tutti, tutte le altre pagine solo chi ha
 * fatto l'accesso.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Le regole dell'API REST (indirizzi /api/...): a ogni richiesta si scrivono email e password (HTTP
     * Basic), senza sessione e senza pagina di accesso. Pubblicare un passaggio è solo per i conducenti,
     * chiedere un posto solo per i passeggeri.
     * L'API non usa il cookie di accesso delle pagine e accetta solo JSON, che la form di un altro sito non può
     * inviare: per questo qui non serve il token CSRF.
     *
     * @param http la configurazione di sicurezza da riempire
     * @return le regole di sicurezza dell'API
     * @throws Exception se Spring Security non riesce a costruire le regole
     */
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher(PathPatternRequestMatcher.withDefaults().matcher("/api/**"))
                .authorizeHttpRequests(richieste -> richieste
                        .requestMatchers("/api/passaggi/**").hasRole("DRIVER")
                        .requestMatchers("/api/prenotazioni/**").hasRole("PASSENGER")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .sessionManagement(sessione -> sessione.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    /**
     * Sceglie quali pagine sono libere e quali no, come si fa l'accesso (con la form di /login,
     * dove l'utente scrive email e password) e come si esce (con la form di /logout).
     *
     * @param http la configurazione di sicurezza da riempire
     * @return le regole di sicurezza
     * @throws Exception se Spring Security non riesce a costruire le regole
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(richieste -> richieste
                        // quando un controller sceglie una pagina JSP, il server la apre con un passaggio interno
                        // (forward): senza questa riga la sicurezza bloccherebbe anche le pagine che sono libere
                        .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                        .requestMatchers("/", "/login", "/registrazione", "/error", "/css/**", "/img/**", "/passaggi/cerca",
                                "/passaggi/dettaglio/*")
                        .permitAll()
                     // la pagina dei veicoli è solo per i conducenti (FUN.4)
                        .requestMatchers("/veicoli").hasRole("DRIVER")
                        .requestMatchers("/prenotazioni/**").hasRole("PASSENGER")
                     // pubblicare un passaggio è solo per i conducenti (FUN.5)
                        .requestMatchers("/passaggi/nuovo/**", "/passaggi/pubblicato").hasRole("DRIVER")
                        // le richieste di un posto le decide solo il conducente (FUN.11, GUI.10)
                        .requestMatchers("/richieste/**").hasRole("DRIVER")
                        // l'elenco dei propri passaggi e l'annullamento sono solo per i conducenti (GUI.13, FUN.14)
                        .requestMatchers("/passaggi/miei/**").hasRole("DRIVER")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .defaultSuccessUrl("/", true))
                // si esce inviando con POST la form di /logout, con il token CSRF: così un altro sito non può
                // far uscire l'utente con un semplice collegamento. Poi si torna alla pagina di accesso.
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout"));
        return http.build();
    }

    /**
     * Il modo in cui si cifrano le password: BCrypt. Nel database non salveremo mai una password in chiaro.
     *
     * @return il cifratore delle password
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}