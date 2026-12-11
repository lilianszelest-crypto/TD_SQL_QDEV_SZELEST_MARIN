import activeRecord.Film;
import activeRecord.Personne;
import activeRecord.RealisateurAbsentException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {
    private Personne realisateur;
    private Personne autreRealisateur;
    private Film film;

    @BeforeEach
    public void initialiserTables() throws SQLException, RealisateurAbsentException {
        Film.deleteTable();
        Personne.deleteTable();
        Personne.createTable();
        Film.createTable();

        realisateur = new Personne("Spielberg", "Steven");
        realisateur.save();
        autreRealisateur = new Personne("Nolan", "Christopher");
        autreRealisateur.save();
        film = new Film("Jaws", realisateur);
        film.save();
        new Film("Jurassic Park", realisateur).save();
        new Film("Inception", autreRealisateur).save();
    }

    @AfterEach
    public void supprimerTables() throws SQLException {
        Film.deleteTable();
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
        Film film = Film.findById(this.film.getId());

        assertNotNull(film);
        assertEquals(this.film.getId(), film.getId());
        assertEquals(realisateur.getId(), film.getIdReal());
        assertEquals("Jaws", film.getTitre());
        assertNull(Film.findById(-100));
    }

    @Test
    public void testFindByRealisateur() throws SQLException {
        List<Film> films = Film.findByRealisateur(realisateur);

        assertEquals(2, films.size());
        assertTrue(films.stream().allMatch(f -> f.getIdReal() == realisateur.getId()));
        assertTrue(films.stream().anyMatch(f -> "Jaws".equals(f.getTitre())));
        assertTrue(films.stream().anyMatch(f -> "Jurassic Park".equals(f.getTitre())));
    }

    @Test
    public void testFindByRealisateurNonEnregistre() throws SQLException {
        Personne realisateurHorsBase = new Personne("Doe", "Jane");

        assertTrue(Film.findByRealisateur(realisateurHorsBase).isEmpty());
    }

    @Test
    public void testGetRealisateur() throws SQLException {
        Personne trouve = film.getRealisateur();

        assertNotNull(trouve);
        assertEquals(realisateur.getId(), trouve.getId());
        assertEquals(realisateur.getNom(), trouve.getNom());
        assertEquals(realisateur.getPrenom(), trouve.getPrenom());
    }

    @Test
    public void testSaveInsert() throws SQLException, RealisateurAbsentException {
        Film nouveauFilm = new Film("E.T.", realisateur);

        nouveauFilm.save();

        assertTrue(nouveauFilm.getId() > 0);
        Film enregistre = Film.findById(nouveauFilm.getId());
        assertNotNull(enregistre);
        assertEquals("E.T.", enregistre.getTitre());
        assertEquals(realisateur.getId(), enregistre.getIdReal());
    }

    @Test
    public void testSaveSansRealisateur() {
        Personne realisateurHorsBase = new Personne("Doe", "Jane");
        Film nouveauFilm = new Film("Film sans réalisateur", realisateurHorsBase);

        assertEquals(-1, nouveauFilm.getIdReal());
        assertThrows(RealisateurAbsentException.class, nouveauFilm::save);
        assertEquals(-1, nouveauFilm.getId());
    }

    @Test
    public void testUpdate() throws SQLException, RealisateurAbsentException {
        film.setTitre("Jaws: Updated");

        film.save();

        Film misAJour = Film.findById(film.getId());
        assertNotNull(misAJour);
        assertEquals("Jaws: Updated", misAJour.getTitre());
        assertEquals(realisateur.getId(), misAJour.getIdReal());
    }

    @Test
    public void testUpdateSansRealisateur() throws SQLException {
        film.setTitre("Titre non sauvegardé");
        film.setRealisateur(new Personne("Doe", "Jane"));

        assertThrows(RealisateurAbsentException.class, film::save);

        Film nonModifie = Film.findById(film.getId());
        assertNotNull(nonModifie);
        assertEquals("Jaws", nonModifie.getTitre());
        assertEquals(realisateur.getId(), nonModifie.getIdReal());
    }

    @Test
    public void testDelete() throws SQLException {
        int id = film.getId();

        film.delete();

        assertEquals(-1, film.getId());
        assertNull(Film.findById(id));
    }
}