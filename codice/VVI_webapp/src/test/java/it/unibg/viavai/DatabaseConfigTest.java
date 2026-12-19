package it.unibg.viavai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Controlla che il database H2 dentro l'applicazione parta e risponda, sia con JDBC sia con JPA (requisito NFR.2).
 */
@SpringBootTest
class DatabaseConfigTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void ilDatabaseUsaH2InMemoria() throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            assertEquals("H2", connection.getMetaData().getDatabaseProductName());
            assertTrue(connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"));
        }
    }

    @Test
    void ilDatabaseRispondeAUnaQueryConJdbc() throws SQLException {
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement();
                ResultSet result = statement.executeQuery("SELECT 1")) {
            assertTrue(result.next());
            assertEquals(1, result.getInt(1));
        }
    }

    @Test
    void ilDatabaseRispondeAUnaQueryConJpa() {
        EntityManager entityManager = entityManagerFactory.createEntityManager();
        try {
            Number risposta = (Number) entityManager.createNativeQuery("SELECT 1").getSingleResult();
            assertEquals(1, risposta.intValue());
        } finally {
            entityManager.close();
        }
    }
}