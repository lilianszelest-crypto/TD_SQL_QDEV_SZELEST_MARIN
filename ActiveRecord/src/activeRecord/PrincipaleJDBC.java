package activeRecord;

import java.sql.SQLException;

public class PrincipaleJDBC {

    public static void main(String[] args) {
        try {
            Personne.deleteTable();
            Personne.createTable();

            Personne spielberg = new Personne("Steven", "Spielberg");
            spielberg.save();
            Personne scott = new Personne("Ridley", "Scott");
            scott.save();

            System.out.println("***** TOUTES LES PERSONNES *****");
            Personne.findAll().forEach(System.out::println);

            spielberg.delete();
            scott.setNom("R_i_d_l_e_y");
            scott.setPrenom("S_c_o_t_t");
            scott.save();

            System.out.println("***** PERSONNE MODIFIEE *****");
            System.out.println(Personne.findById(scott.getId()));

            Personne.deleteTable();
        } catch (SQLException e) {
            System.out.println("*** ERREUR SQL ***");
            e.printStackTrace();
        }
    }
}