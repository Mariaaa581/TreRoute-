package it.unibg.viavai.web;

import java.time.Duration;
import java.util.Locale;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

/**
 * La lingua dell'interfaccia (requisito GUI.1): italiano o inglese. Chi guarda cambia lingua con il
 * collegamento che c'è in ogni pagina (per esempio /login?lang=en). La scelta si ricorda in un cookie del
 * browser, così resta anche quando si apre un'altra pagina o si torna sul sito. Se non si è scelto niente
 * la lingua è l'italiano, qualunque lingua usi il browser. I testi delle pagine stanno in
 * messages.properties (italiano) e in messages_en.properties (inglese).
 */
@Configuration
public class LanguageConfig implements WebMvcConfigurer {

    /** Nome del parametro dell'indirizzo che cambia la lingua: /login?lang=en. */
    public static final String PARAMETRO_LINGUA = "lang";

    /** Nome del cookie in cui il browser ricorda la lingua scelta. */
    public static final String COOKIE_LINGUA = "lang";

    /** Per quanto tempo il browser ricorda la lingua scelta. */
    private static final Duration DURATA_COOKIE = Duration.ofDays(365);

    /**
     * Dice a Spring come scegliere la lingua di ogni richiesta: quella scritta nel cookie, oppure l'italiano
     * se il cookie non c'è.
     *
     * @return chi sceglie la lingua
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver(COOKIE_LINGUA);
        resolver.setDefaultLocale(Locale.ITALIAN);
        resolver.setCookiePath("/");
        resolver.setCookieMaxAge(DURATA_COOKIE);
        return resolver;
    }

    /**
     * Aggiunge il controllo che cambia la lingua: se l'indirizzo ha il parametro "lang" (per esempio
     * ?lang=en), la lingua scelta viene scritta nel cookie.
     *
     * @param registry l'elenco dei controlli che Spring fa a ogni richiesta
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor cambiaLingua = new LocaleChangeInterceptor();
        cambiaLingua.setParamName(PARAMETRO_LINGUA);
        cambiaLingua.setIgnoreInvalidLocale(true);
        registry.addInterceptor(cambiaLingua);
    }
}