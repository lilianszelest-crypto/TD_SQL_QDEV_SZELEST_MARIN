import activeRecord.DBConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public class TestDBConnection {

    // on remet la base par défaut après chaque test
    @AfterEach
    public void remiseAZero() throws SQLException {
        DBConnection.setNomDB("testpersonne");
    }

    @Test
    public void testConnexionUnique() throws SQLException {
        Connection c1 = DBConnection.getConnection();
        Connection c2 = DBConnection.getConnection();
        assertNotNull(c1);
        // même objet (==), pas seulement des objets "égaux"
        assertSame(c1, c2, "Il ne doit exister qu'une seule connexion");
    }

    @Test
    public void testTypeConnexion() throws SQLException {
        Object c = DBConnection.getConnection();
        assertTrue(c instanceof java.sql.Connection,
                "La connexion doit être de type java.sql.Connection");
    }

    @Test
    public void testChangementDeBase() throws SQLException {
        Connection c1 = DBConnection.getConnection();
        assertEquals("testpersonne", c1.getCatalog());

        DBConnection.setNomDB("testpersonne2");
        Connection c2 = DBConnection.getConnection();

        assertNotSame(c1, c2, "Une nouvelle connexion doit être créée");
        assertEquals("testpersonne2", c2.getCatalog());

        // et toujours une seule connexion après le changement
        assertSame(c2, DBConnection.getConnection());
    }
}