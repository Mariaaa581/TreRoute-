package it.unibg.viavai.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import it.unibg.viavai.ride.RideService;
import it.unibg.viavai.ride.Zone;
import it.unibg.viavai.ride.ZoneDistance;
import it.unibg.viavai.ride.ZoneDistanceTable;
import it.unibg.viavai.user.User;
import it.unibg.viavai.user.UserService;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Prova che all'avvio ci siano le distanze, gli account di prova e qualche passaggio (NFR.6). */
@SpringBootTest
class DemoDataLoaderTest {

    private static final List<String> ZONE = List.of("Albino", "Bergamo", "Clusone", "Dalmine", "Ponte San Pietro",
            "Romano di Lombardia", "Sarnico", "Seriate", "Treviglio", "Zogno");

    @Autowired
    private UserService userService;

    @Autowired
    private RideService rideService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void ogniCoppiaDelleDieciZoneHaUnaDistanza() {
        for (String da : ZONE) {
            for (String a : ZONE) {
                if (!da.equals(a)) {
                    BigDecimal km = ZoneDistanceTable.getInstance().getKm(new Zone(da), new Zone(a));
                    assertTrue(km.signum() > 0, da + " - " + a);
                }
            }
        }
    }

    @Test
    void iChilometriVerificatiValgonoPiuDiQuelliStimati() throws IOException {
        String csv = "zona_a;zona_b;km_stimati;km_verificati\r\n"
                + "Bergamo;Seriate;7,0;\r\n"
                + "Bergamo;Dalmine;10,5;11,2\r\n";

        List<ZoneDistance> distanze = DemoDataLoader.readDistances(
                new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        assertEquals(2, distanze.size());
        assertEquals(new BigDecimal("7.0"), distanze.get(0).getKm());
        assertEquals(new BigDecimal("11.2"), distanze.get(1).getKm());
    }

    @Test
    void gliAccountDiProvaPossonoAccedere() {
        User conducente = userService.findByEmail(DemoDataLoader.DRIVER_EMAIL);
        User passeggero = userService.findByEmail(DemoDataLoader.PASSENGER_EMAIL);

        assertTrue(conducente.isDriver());
        assertTrue(passeggero.isPassenger());
        assertTrue(passwordEncoder.matches(DemoDataLoader.DEMO_PASSWORD, conducente.getPassword()));
        assertTrue(passwordEncoder.matches(DemoDataLoader.DEMO_PASSWORD, passeggero.getPassword()));
    }

    @Test
    void ciSonoPassaggiDiProva() {
        assertFalse(rideService.search(new Zone("Seriate"), new Zone("Bergamo"), DayOfWeek.MONDAY,
                LocalTime.of(7, 0)).isEmpty());
    }
}