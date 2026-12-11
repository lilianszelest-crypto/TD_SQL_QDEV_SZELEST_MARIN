import activeRecord.Film;
import activeRecord.Personne;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

public class TestFilm {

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
}