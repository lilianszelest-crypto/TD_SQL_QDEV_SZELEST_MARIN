package activeRecord;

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
}