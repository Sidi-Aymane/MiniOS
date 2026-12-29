package minios.dao;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import minios.modele.Journal;

public class DocumentsFichiers implements DocumentDAO {
    private final Path racine;
    private final Journal journal;
    private String avertissement;

    public DocumentsFichiers(File dossier, Journal journal) {
        this.racine = dossier.toPath().toAbsolutePath().normalize();
        this.journal = journal;
    }

    private Path dossier(boolean corbeille) throws IOException {
        String nom = "documents";
        if (corbeille) nom = "corbeille";
        Path chemin = racine.resolve(nom);
        verifierDossier(racine);
        verifierDossier(chemin);
        return chemin;
    }

    private void verifierDossier(Path chemin) throws IOException {
        if (Files.notExists(chemin, LinkOption.NOFOLLOW_LINKS)) Files.createDirectory(chemin);
        if (!Files.isDirectory(chemin, LinkOption.NOFOLLOW_LINKS)
                || !chemin.toRealPath().equals(chemin)) {
            throw new IOException("Dossier interne inaccessible ou redirigé.");
        }
    }

    // Un nom simple, sans séparateur, extension libre ni chemin Windows.
    private boolean valide(String nom) {
        return nom != null && nom.matches("[\\p{L}\\p{N}_ -]{1,80}")
                && nom.equals(nom.trim())
                && !nom.matches("(?i)CON|PRN|AUX|NUL|COM[0-9]|LPT[0-9]");
    }

    private Path fichier(String nom, boolean corbeille) throws IOException {
        if (!valide(nom)) {
            throw new IOException("Nom invalide. Utilisez 1 à 80 lettres, chiffres, espaces, - ou _.");
        }
        Path chemin = dossier(corbeille).resolve(nom + ".txt");
        if (Files.exists(chemin, LinkOption.NOFOLLOW_LINKS)
                && !Files.isRegularFile(chemin, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Ce fichier est inaccessible.");
        }
        return chemin;
    }

    @Override
    public ArrayList<String> lister(boolean corbeille) throws IOException {
        ArrayList<String> noms = new ArrayList<>();
        File[] fichiers = dossier(corbeille).toFile().listFiles();
        if (fichiers == null) throw new IOException("Lecture du dossier impossible.");
        for (int i = 0; i < fichiers.length; i++) {
            String nom = fichiers[i].getName();
            if (nom.endsWith(".txt") && Files.isRegularFile(fichiers[i].toPath(), LinkOption.NOFOLLOW_LINKS)) {
                String base = nom.substring(0, nom.length() - 4);
                if (valide(base)) noms.add(base);
            }
        }
        Collections.sort(noms);
        return noms;
    }

    @Override
    public String lire(String nom) throws IOException {
        return Files.readString(fichier(nom, false));
    }

    private void verifierDisponible(Path cible) throws IOException {
        if (Files.exists(cible, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Un document porte déjà ce nom dans la destination.");
        }
    }

    @Override
    public void enregistrer(String nom, String texte, boolean nouveau) throws IOException {
        Path cible = fichier(nom, false);
        if (nouveau) verifierDisponible(cible);
        // Préparer le texte avant de remplacer la version précédente.
        Path temporaire = Files.createTempFile(cible.getParent(), "note", ".tmp");
        try {
            Files.writeString(temporaire, texte);
            if (nouveau) Files.move(temporaire, cible);
            else Files.move(temporaire, cible, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaire);
        }
        noter("ENREGISTREMENT", nom);
    }

    private void deplacer(Path source, Path cible) throws IOException {
        verifierDisponible(cible);
        Files.move(source, cible);
    }

    @Override
    public void renommer(String nom, String autre) throws IOException {
        deplacer(fichier(nom, false), fichier(autre, false));
        noter("RENOMMAGE", nom + " → " + autre);
    }

    @Override
    public void mettreEnCorbeille(String nom) throws IOException {
        deplacer(fichier(nom, false), fichier(nom, true));
        noter("CORBEILLE", nom);
    }

    @Override
    public void restaurer(String nom) throws IOException {
        deplacer(fichier(nom, true), fichier(nom, false));
        noter("RESTAURATION", nom);
    }

    @Override
    public void supprimer(String nom) throws IOException {
        Files.delete(fichier(nom, true));
        noter("SUPPRESSION", nom);
    }

    private void noter(String type, String nom) {
        try {
            journal.enregistrer(type, null, nom + ".txt");
        } catch (IOException erreur) {
            // Le fichier est déjà modifié. La vue doit refléter son nouvel état.
            avertissement = "Documents modifiés, mais historique inaccessible. " + erreur.getMessage();
        }
    }

    @Override
    public String retirerAvertissement() {
        String message = avertissement;
        avertissement = null;
        return message;
    }
}
