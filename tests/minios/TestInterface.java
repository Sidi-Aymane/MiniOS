package minios;

import java.awt.*;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.*;
import java.util.ArrayList;
import javax.swing.*;
import minios.controleur.ControleurMiniOS;
import minios.dao.*;
import minios.modele.*;
import minios.vue.VueMiniOS;
import static minios.modele.Application.*;
import static minios.modele.TestMiniOS.verifier;

public class TestInterface extends VueMiniOS {
    private String erreur = "";
    private String nom = "Essai";
    private boolean accord = true;

    @Override public void message(String texte) { erreur = texte; }
    @Override public String demanderNom(String initial) { return nom; }
    @Override public String choisir(ArrayList<String> noms) { return noms.get(0); }
    @Override public boolean confirmer(String question) { return accord; }

    private Component chercher(Container parent, String commande) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JButton && commande.equals(((JButton)c).getActionCommand())) return c;
            if (c instanceof JTable && commande.equals("table")) return c;
            if (c instanceof JComboBox && commande.equals("combo")) return c;
            if (c instanceof JList && commande.equals("liste")) return c;
            if (c instanceof JTextArea && commande.equals("texte")) return c;
            if (c instanceof JTextField && commande.equals("ecran")) return c;
            if (c instanceof Container) {
                Component trouve = chercher((Container)c, commande);
                if (trouve != null) return trouve;
            }
        }
        return null;
    }

    private void clic(String commande) {
        JButton bouton = (JButton) chercher(getContentPane(), commande);
        verifier(bouton != null, commande);
        bouton.doClick(0);
    }

    private void testerNotes() {
        clic(NOTES);
        afficherTexte("Texte été");
        clic("Enregistrer");
        nom = "Lettre";
        clic("Renommer");
        clic("Nouveau");
        clic("Ouvrir");
        verifier(texte().equals("Texte été"), "Réouverture");
        clic(CORBEILLE);
        clic("À la corbeille");
        JList<?> liste = (JList<?>) chercher(fenetre(CORBEILLE), "liste");
        liste.setSelectedIndex(0);
        clic("restaurer");
        clic("Ouvrir");
        verifier(texte().equals("Texte été"), "Restauration");
        clic("À la corbeille");
        accord = false;
        clic("vider");
        verifier(liste.getModel().getSize() == 1, "Annulation");
        accord = true;
        clic("vider");
        verifier(liste.getModel().getSize() == 0, "Vidage");
    }

    private void testerBureau(MiniOS os) {
        testerNotes();
        clic(CALCUL);
        clic("calcul:8");
        clic("calcul:÷");
        clic("calcul:2");
        clic("calcul:=");
        verifier(((JTextField) chercher(fenetre(CALCUL),"ecran")).getText().equals("4"), "Clavier");
        clic(TACHES);
        clic(HISTORIQUE);
        verifier(erreur.contains("insuffisante") && fenetre(HISTORIQUE) == null, "Refus");
        fenetre(CALCUL).doDefaultCloseAction();
        verifier(os.getMemoireLibre() == 90, "Fermeture normale");
        clic(HISTORIQUE);
        clic(TACHES);
        JTable table = (JTable) chercher(fenetre(TACHES), "table");
        verifier(table.getRowCount() == 4, "Liste des tâches");
        table.setRowSelectionInterval(0, 0);
        ((JComboBox<?>) chercher(fenetre(TACHES), "combo")).setSelectedItem("Haute");
        clic("priorite");
        verifier(table.getValueAt(0,4).equals("Haute"), "Priorité");
        clic("terminer");
        verifier(fenetre(NOTES) == null && os.getMemoireLibre() == 130, "Arrêt forcé");
        JTextArea historique = (JTextArea) chercher(fenetre(HISTORIQUE), "texte");
        verifier(historique.getText().contains("PRIORITÉ"), "Historique actualisé");
        dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
        verifier(os.getMemoireLibre() == 300 && !isDisplayable(), "Fin de session");
    }

    private static void tester() throws Exception {
        File dossier = Files.createTempDirectory(Path.of("tmp/tests"), "swing").toFile();
        Journal journal = new Journal(new File(dossier, "journal.txt"));
        MiniOS os = new MiniOS(journal);
        TestInterface vue = new TestInterface();
        try {
            new ControleurMiniOS(os, vue, new DocumentsFichiers(dossier, journal));
            vue.setVisible(true);
            vue.testerBureau(os);
        } finally {
            vue.dispose();
        }
        for (File fichier : dossier.listFiles()) Files.delete(fichier.toPath());
        Files.delete(dossier.toPath());
    }

    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override public void run() {
                try {
                    tester();
                } catch (Exception erreur) {
                    throw new RuntimeException(erreur);
                }
            }
        });
        System.out.println("OK bureau et cinq applications Swing");
    }
}