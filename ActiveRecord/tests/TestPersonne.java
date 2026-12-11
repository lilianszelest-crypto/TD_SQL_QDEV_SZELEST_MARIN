import activeRecord.Film;
import activeRecord.Personne;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestPersonne {

    @BeforeEach
    public void initialiserTable() throws SQLException {
        Personne.deleteTable();
        Personne.createTable();
        new Personne("Doe", "Jane").save();
        new Personne("Doe", "John").save();
        new Personne("Roe", "Richard").save();
    }

    @AfterEach
    public void supprimerTable() throws SQLException {
        Personne.deleteTable();
    }

    @Test
    public void testFindAll() throws SQLException {
        List<Personne> personnes = Personne.findAll();

        assertEquals(3, personnes.size());
        assertTrue(personnes.stream().allMatch(personne -> personne.getId() != -1));
    }

    @Test
    public void testToString() {
        assertEquals("(-1) Doe, Jane", new Personne("Doe", "Jane").toString());
    }

    @Test
    public void testFindById() throws SQLException {
        Personne personne = Personne.findAll().get(0);

        Personne trouvee = Personne.findById(personne.getId());

        assertNotNull(trouvee);
        assertEquals(personne.getNom(), trouvee.getNom());
        assertEquals(personne.getPrenom(), trouvee.getPrenom());
        assertNull(Personne.findById(-100));
    }

    @Test
    public void testFindByName() throws SQLException {
        List<Personne> personnes = Personne.findByName("Doe");

        assertEquals(2, personnes.size());
        assertTrue(personnes.stream().allMatch(personne -> "Doe".equals(personne.getNom())));
        assertTrue(Personne.findByName("Inconnu").isEmpty());
    }

    @Test
    public void testFilmRecupereIdRealisateur() throws SQLException {
        Personne realisateur = Personne.findAll().get(0);

        Film film = new Film("Film test", realisateur);

        assertEquals(-1, film.getId());
        assertEquals(realisateur.getId(), film.getIdReal());
    }

    @Test
    public void testSaveInsertAndUpdate() throws SQLException {
        Personne personne = new Personne("Miller", "Sam");

        personne.save();

        assertTrue(personne.getId() > 0);
        assertEquals("Sam", Personne.findById(personne.getId()).getPrenom());

        personne.setNom("Updated");
        personne.setPrenom("Name");
        personne.save();

        Personne miseAJour = Personne.findById(personne.getId());
        assertEquals("Updated", miseAJour.getNom());
        assertEquals("Name", miseAJour.getPrenom());
    }

    @Test
    public void testDelete() throws SQLException {
        Personne personne = Personne.findAll().get(0);
        int id = personne.getId();

        personne.delete();

        assertEquals(-1, personne.getId());
        assertNull(Personne.findById(id));
    }
}