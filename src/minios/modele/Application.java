package minios.modele;

public class Application extends Processus {
    public static final String NOTES = "Bloc-notes";
    public static final String CALCUL = "Calculatrice";
    public static final String TACHES = "Gestionnaire des tâches";
    public static final String CORBEILLE = "Corbeille";
    public static final String HISTORIQUE = "Historique";

    public Application(String nom) {
        super(nom);
    }

    @Override
    public int calculerMemoire() {
        if (getNom().equals(NOTES)) return 100;
        if (getNom().equals(TACHES)) return 50;
        return 60;
    }
}