package activeRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Film {

    private String titre;
    private int id;
    private int id_real;

    public Film(String titre, Personne realisateur) {
        this.titre = titre;
        this.id = -1;
        this.id_real = realisateur.getId();
    }

    private Film(int id, int id_real, String titre) {
        this.titre = titre;
        this.id = id;
        this.id_real = id_real;
    }

    public String getTitre() {
        return titre;
    }

    public int getId() {
        return id;
    }

    public int getIdReal() {
        return id_real;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setRealisateur(Personne realisateur) {
        this.id_real = realisateur.getId();
    }

    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE film ("
                + "id INTEGER AUTO_INCREMENT, "
                + "id_real INTEGER NOT NULL, "
                + "titre VARCHAR(100) NOT NULL, "
                + "PRIMARY KEY (id))";

        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public static void deleteTable() throws SQLException {
        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS film");
        }
    }

    public void save() throws SQLException, RealisateurAbsentException {
        if (id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException, RealisateurAbsentException {
        verifierRealisateur();
        String sql = "INSERT INTO film (id_real, titre) VALUES (?, ?)";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, id_real);
            statement.setString(2, titre);
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    id = generatedKeys.getInt(1);
                } else {
                    throw new SQLException("L'insertion n'a pas retourné d'identifiant.");
                }
            }
        }
    }

    private void update() throws SQLException, RealisateurAbsentException {
        verifierRealisateur();
        String sql = "UPDATE film SET id_real = ?, titre = ? WHERE id = ?";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id_real);
            statement.setString(2, titre);
            statement.setInt(3, id);
            statement.executeUpdate();
        }
    }

    private void verifierRealisateur() throws RealisateurAbsentException {
        if (id_real == -1) {
            throw new RealisateurAbsentException(
                    "Le réalisateur doit être enregistré avant le film.");
        }
    }

    public void delete() throws SQLException {
        if (id != -1) {
            String sql = "DELETE FROM film WHERE id = ?";
            try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
            id = -1;
        }
    }

    //11.1
    public static Film findById(int id) throws SQLException {
        String sql = "SELECT id, id_real, titre FROM film WHERE id = ?";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Film(resultSet.getInt("id"),
                            resultSet.getInt("id_real"), resultSet.getString("titre"));
                }
            }
        }
        return null;
    }

    public static List<Film> findByRealisateur(Personne realisateur) throws SQLException {
        List<Film> films = new ArrayList<>();
        if (realisateur.getId() == -1) {
            return films;
        }

        String sql = "SELECT id, id_real, titre FROM film WHERE id_real = ?";
        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setInt(1, realisateur.getId());
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    films.add(new Film(resultSet.getInt("id"),
                            resultSet.getInt("id_real"), resultSet.getString("titre")));
                }
            }
        }
        return films;
    }

    //11.2
    public Personne getRealisateur() throws SQLException {
        return Personne.findById(id_real);
    }
}