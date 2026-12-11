package activeRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class Personne {

    private int id;
    private String nom;
    private String prenom;

    public Personne(String nom, String prenom) {
        this.id = -1;
        this.nom = nom;
        this.prenom = prenom;
    }

    private Personne(int id, String nom, String prenom) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public static List<Personne> findAll() throws SQLException {
        List<Personne> personnes = new ArrayList<>();
        String sql = "SELECT id, nom, prenom FROM personne";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                personnes.add(fromResultSet(resultSet));
            }
        }
        return personnes;
    }

    public static Personne findById(int id) throws SQLException {
        String sql = "SELECT id, nom, prenom FROM personne WHERE id = ?";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return fromResultSet(resultSet);
                }
            }
        }
        return null;
    }

    public static List<Personne> findByName(String nom) throws SQLException {
        List<Personne> personnes = new ArrayList<>();
        String sql = "SELECT id, nom, prenom FROM personne WHERE nom = ?";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setString(1, nom);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    personnes.add(fromResultSet(resultSet));
                }
            }
        }
        return personnes;
    }

    private static Personne fromResultSet(ResultSet resultSet) throws SQLException {
        return new Personne(resultSet.getInt("id"),
                resultSet.getString("nom"), resultSet.getString("prenom"));
    }

    public static void createTable() throws SQLException {
        String sql = "CREATE TABLE personne ("
                + "id INTEGER AUTO_INCREMENT, "
                + "nom VARCHAR(40) NOT NULL, "
                + "prenom VARCHAR(40) NOT NULL, "
                + "PRIMARY KEY (id))";

        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    public static void deleteTable() throws SQLException {
        try (Statement statement = DBConnection.getConnection().createStatement()) {
            statement.executeUpdate("DROP TABLE IF EXISTS personne");
        }
    }

    public void delete() throws SQLException {
        if (id != -1) {
            String sql = "DELETE FROM personne WHERE id = ?";
            try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
                statement.setInt(1, id);
                statement.executeUpdate();
            }
            id = -1;
        }
    }

    public void save() throws SQLException {
        if (id == -1) {
            saveNew();
        } else {
            update();
        }
    }

    private void saveNew() throws SQLException {
        String sql = "INSERT INTO personne (nom, prenom) VALUES (?, ?)";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, nom);
            statement.setString(2, prenom);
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

    private void update() throws SQLException {
        String sql = "UPDATE personne SET nom = ?, prenom = ? WHERE id = ?";

        try (PreparedStatement statement = DBConnection.getConnection().prepareStatement(sql)) {
            statement.setString(1, nom);
            statement.setString(2, prenom);
            statement.setInt(3, id);
            statement.executeUpdate();
        }
    }

    @Override
    public String toString() {
        return "(" + id + ") " + nom + ", " + prenom;
    }
}
