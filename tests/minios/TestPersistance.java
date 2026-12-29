package minios;

import java.io.File;
import java.nio.file.Files;
import minios.modele.*;
import minios.dao.*;
import static minios.modele.TestMiniOS.verifier;

public class TestPersistance {
    public static void main(String[] args) throws Exception {
        File fichier = new File(args[1]);
        File dossier = new File(args[1] + ".notes");
        Journal journal = new Journal(fichier);
        MiniOS os = new MiniOS(journal);
        DocumentDAO dao = new DocumentsFichiers(dossier, journal);
        if (args[0].equals("ecrire")) {
            os.demarrerProcessus(new Application(Application.NOTES));
            dao.enregistrer("A", "Été", true);
            dao.enregistrer("B", "Hiver", true);
            dao.mettreEnCorbeille("B");
        } else {
            verifier(os.getMemoireLibre() == 300 && os.getProcessusActifs().isEmpty(), "Nouvelle session");
            verifier(os.lireHistorique().contains("DEMARRAGE") && os.lireHistorique().contains("CORBEILLE"), "Journal");
            verifier(dao.lire("A").equals("Été"), "Document UTF-8");
            dao.restaurer("B");
            verifier(dao.lire("B").equals("Hiver"), "Corbeille persistante");
            for (String nom : dao.lister(false)) {
                dao.mettreEnCorbeille(nom);
                dao.supprimer(nom);
            }
            for (File sousDossier : dossier.listFiles()) Files.delete(sousDossier.toPath());
            Files.delete(dossier.toPath());
            System.out.println("OK redémarrage dans une seconde JVM");
        }
    }
}