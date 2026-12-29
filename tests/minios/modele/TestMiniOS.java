package minios.modele;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import minios.dao.*;
import static minios.modele.Application.*;

public class TestMiniOS {
    public static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("tmp/tests"));
        File dossier = Files.createTempDirectory(Path.of("tmp/tests"), "modele").toFile();
        Journal journal = new Journal(new File(dossier, "journal.txt"));
        testerProcessus(journal);
        testerCalcul();
        testerDocuments(new DocumentsFichiers(dossier, journal));
        String texte = journal.lireHistorique();
        String[] types = {"DEMARRAGE","ARRET","REFUS","PRIORITÉ","ENREGISTREMENT","RENOMMAGE",
                "CORBEILLE","RESTAURATION","SUPPRESSION"};
        for (String type : types) verifier(texte.contains(" | " + type + " | "), type);
        MiniOS bloque = new MiniOS(new Journal(dossier));
        DocumentDAO sansJournal = new DocumentsFichiers(dossier, new Journal(dossier));
        sansJournal.enregistrer("Secours", "Contenu", true);
        verifier(sansJournal.retirerAvertissement() != null && sansJournal.lire("Secours").equals("Contenu"),
                "Sauvegarde conservée malgré une erreur du journal");
        sansJournal.mettreEnCorbeille("Secours");
        sansJournal.supprimer("Secours");
        try {
            bloque.demarrerProcessus(new Calculatrice());
            throw new AssertionError("Journal inaccessible");
        } catch (IOException erreur) {
            verifier(bloque.getMemoireLibre() == 300, "État intact");
        }
        for (File fichier : dossier.listFiles()) Files.delete(fichier.toPath());
        Files.delete(dossier.toPath());
        System.out.println("OK modèle, calculs, documents, journal et erreurs");
    }

    private static void testerProcessus(Journal journal) throws Exception {
        MiniOS os = new MiniOS(journal);
        Application note = new Application(NOTES);
        os.demarrerProcessus(note);
        verifier(os.getMemoireLibre() == 200, "RAM initiale");
        try {
            os.demarrerProcessus(note);
            throw new AssertionError("Doublon");
        } catch (IllegalArgumentException erreur) {
            verifier(os.getProcessusActifs().size() == 1, "Doublon refusé");
        }
        os.modifierPriorite(note.getPid(), "Haute");
        verifier(note.getPriorite().equals("Haute"), "Priorité");
        os.demarrerProcessus(new Application(NOTES));
        os.demarrerProcessus(new Application(NOTES));
        verifier(os.getMemoireLibre() == 0, "Capacité exacte");
        try {
            os.demarrerProcessus(new Calculatrice());
            throw new AssertionError("Dépassement");
        } catch (MemoireInsuffisanteException erreur) {
            verifier(erreur.getMessage().contains("70") && os.getMemoireLibre() == 0, "Refus RAM");
        }
        try {
            os.arreterProcessus(-1);
            throw new AssertionError("PID inexistant");
        } catch (IllegalArgumentException erreur) {
            verifier(os.getMemoireUtilisee() == 300, "PID invalide");
        }
        ArrayList<Processus> copie = os.getProcessusActifs();
        for (Processus p : copie) os.arreterProcessus(p.getPid());
        verifier(!note.estActif() && os.getMemoireLibre() == 300, "Libération");
    }

    private static String taper(Calculatrice c, String touches) {
        String resultat = "";
        for (int i = 0; i < touches.length(); i++) resultat = c.appuyer(touches.substring(i, i+1));
        return resultat;
    }

    private static void testerCalcul() {
        Calculatrice c = new Calculatrice();
        verifier(taper(c,"0,1+0,2=").equals("0,3"), "Addition");
        verifier(taper(c,"3−7=").equals("-4"), "Soustraction");
        verifier(taper(c,"×3=").equals("-12"), "Multiplication");
        verifier(taper(c,"9÷2=").equals("4,5"), "Division");
        verifier(taper(c,"C").equals("0"), "Effacement");
        try {
            taper(c,"4÷0=");
            throw new AssertionError("Division par zéro");
        } catch (IllegalArgumentException erreur) {
            verifier(taper(c,"2+3=").equals("5"), "Reprise après erreur");
        }
    }

    private static void testerDocuments(DocumentDAO dao) throws IOException {
        dao.enregistrer("École", "Bonjour", true);
        dao.enregistrer("École", "Modifié", false);
        dao.renommer("École", "Cours");
        dao.mettreEnCorbeille("Cours");
        verifier(dao.lister(true).contains("Cours") && dao.lister(false).isEmpty(), "Déplacement");
        dao.enregistrer("Cours", "Autre", true);
        try {
            dao.restaurer("Cours");
            throw new AssertionError("Collision");
        } catch (IOException erreur) {
            verifier(dao.lire("Cours").equals("Autre"), "Pas d'écrasement");
        }
        dao.renommer("Cours", "Autre");
        dao.restaurer("Cours");
        verifier(dao.lire("Cours").equals("Modifié"), "Restauration");
        for (String nom : dao.lister(false)) {
            dao.mettreEnCorbeille(nom);
            dao.supprimer(nom);
        }
        for (String nom : new String[]{"../hors", "C:/Test", "NUL", "", "x:y", ".."}) {
            try {
                dao.enregistrer(nom, "test", true);
                throw new AssertionError("Nom accepté " + nom);
            } catch (IOException erreur) {
                verifier(dao.lister(false).isEmpty(), "Nom refusé");
            }
        }
    }
}
