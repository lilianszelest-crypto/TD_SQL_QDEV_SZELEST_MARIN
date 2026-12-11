package activeRecord;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
    //11.2
    public Personne getRealisateur() throws SQLException {
        return Personne.findById(id_real);
    }
}