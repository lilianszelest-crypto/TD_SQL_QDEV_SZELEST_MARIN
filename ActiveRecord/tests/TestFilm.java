import activeRecord.Film;
import activeRecord.Personne;
import activeRecord.DBConnection;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

    @BeforeEach
    public void initialiserTables() throws SQLException {
        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS film");
        }
        Personne.deleteTable();
        Personne.createTable();
        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate("CREATE TABLE film ("
                    + "id INTEGER AUTO_INCREMENT, "
                    + "id_real INTEGER NOT NULL, "
                    + "titre VARCHAR(100) NOT NULL, "
                    + "PRIMARY KEY (id))");
        }
    }

    @AfterEach
    public void supprimerTables() throws SQLException {
        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS film");
        }
        Personne.deleteTable();
    }

    @Test
    public void testConstructeurDepuisRealisateur() {
        Personne realisateur = new Personne("Spielberg", "Steven");

        Film film = new Film("Jurassic Park", realisateur);

        assertEquals(-1, film.getId());
        assertEquals(-1, film.getIdReal());
        assertEquals("Jurassic Park", film.getTitre());
    }

    @Test
    public void testConstructeurPrivePourHydratation() throws Exception {
        Constructor<Film> constructeur = Film.class.getDeclaredConstructor(
                int.class, int.class, String.class);

        assertTrue(Modifier.isPrivate(constructeur.getModifiers()));
        constructeur.setAccessible(true);
        Film film = constructeur.newInstance(12, 4, "Jaws");

        assertEquals(12, film.getId());
        assertEquals(4, film.getIdReal());
        assertEquals("Jaws", film.getTitre());
    }

    @Test
    public void testFindById() throws SQLException {
        Personne realisateur = new Personne("Spielberg", "Steven");
        realisateur.save();
        int idFilm = insererFilm(realisateur.getId(), "Jaws");

        Film film = Film.findById(idFilm);

        assertNotNull(film);
        assertEquals(idFilm, film.getId());
        assertEquals(realisateur.getId(), film.getIdReal());
        assertEquals("Jaws", film.getTitre());
        assertNull(Film.findById(-100));
    }

    @Test
    public void testGetRealisateur() throws SQLException {
        Personne realisateur = new Personne("Spielberg", "Steven");
        realisateur.save();
        int idFilm = insererFilm(realisateur.getId(), "Jaws");

        Personne trouve = Film.findById(idFilm).getRealisateur();

        assertNotNull(trouve);
        assertEquals(realisateur.getId(), trouve.getId());
        assertEquals(realisateur.getNom(), trouve.getNom());
        assertEquals(realisateur.getPrenom(), trouve.getPrenom());
    }

    private int insererFilm(int idRealisateur, String titre) throws SQLException {
        String sql = "INSERT INTO film (id_real, titre) VALUES (?, ?)";
        try (PreparedStatement statement = DBConnection.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, idRealisateur);
            statement.setString(2, titre);
            statement.executeUpdate();
            try (java.sql.ResultSet generatedKeys = statement.getGeneratedKeys()) {
                assertTrue(generatedKeys.next());
                return generatedKeys.getInt(1);
            }
        }
    }
}