package minios.modele;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.Date;

public class Journal {
    private final File fichier;

    public Journal(File fichier) {
        if (fichier == null) {
            throw new IllegalArgumentException("Le fichier du journal est obligatoire.");
        }
        this.fichier = fichier;
    }

    public void enregistrer(String operation, Processus processus, String message)
            throws IOException {
        File dossier = fichier.getAbsoluteFile().getParentFile();
        if (!dossier.isDirectory() && !dossier.mkdirs() && !dossier.isDirectory()) {
            throw new IOException("Impossible de créer le dossier : " + dossier);
        }
        String description = "MiniOS";
        if (processus != null) {
            description = "PID " + processus.getPid() + " - " + processus.getNom();
        }
        String date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        // APPEND ajoute une ligne sans effacer les événements précédents.
        try (BufferedWriter sortie = Files.newBufferedWriter(fichier.toPath(),
                StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            sortie.write(date + " | " + operation + " | " + description + " | " + message);
            sortie.newLine();
        }
    }

    public String lireHistorique() throws IOException {
        if (!fichier.exists()) {
            return "Aucun événement enregistré.";
        }
        StringBuilder historique = new StringBuilder();
        try (BufferedReader entree = Files.newBufferedReader(fichier.toPath(), StandardCharsets.UTF_8)) {
            String ligne = entree.readLine();
            while (ligne != null) {
                historique.append(ligne).append('\n');
                ligne = entree.readLine();
            }
        }
        if (historique.length() == 0) {
            return "Aucun événement enregistré.";
        }
        return historique.toString();
    }

}
