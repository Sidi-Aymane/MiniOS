package minios.controleur;

import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import minios.dao.DocumentDAO;
import minios.modele.*;
import minios.vue.VueMiniOS;
import static minios.modele.Application.*;

public final class ControleurMiniOS extends WindowAdapter implements ActionListener {
    private final MiniOS os;
    private final VueMiniOS vue;
    private final DocumentDAO documents;
    private Calculatrice calculatrice;
    private String nom;
    private String sauvegarde = "";

    public ControleurMiniOS(MiniOS os, VueMiniOS vue, DocumentDAO documents) {
        this.os = os;
        this.vue = vue;
        this.documents = documents;
        vue.construire(this);
        vue.addWindowListener(this);
        vue.actualiser(os);
    }

    @Override
    public void actionPerformed(ActionEvent evenement) {
        String commande = evenement.getActionCommand();
        if (commande.equals("tic")) {
            vue.actualiserHeure();
            vue.actualiserDurees(os);
            return;
        }
        try {
            executer(commande);
            if (!commande.startsWith("calcul:")) actualiserHistorique();
        } catch (MemoireInsuffisanteException erreur) {
            vue.message(erreur.getMessage());
            actualiserHistorique();
        } catch (IOException erreur) {
            vue.message("Erreur de fichier — " + erreur.getMessage());
        } catch (IllegalArgumentException erreur) {
            vue.message(erreur.getMessage());
        }
        String avertissement = documents.retirerAvertissement();
        if (avertissement != null) vue.message(avertissement);
        vue.actualiser(os);
    }

    private void executer(String commande) throws IOException, MemoireInsuffisanteException {
        if (commande.startsWith("fermer:")) {
            fermer(trouver(commande.substring(7)));
        } else if (commande.startsWith("calcul:")) {
            vue.resultat("0");
            vue.resultat(calculatrice.appuyer(commande.substring(7)));
        } else if (commande.equals("terminer") || commande.equals("priorite")) {
            gererTache(commande);
        } else if (commande.equals("restaurer") || commande.equals("supprimer") || commande.equals("vider")) {
            gererCorbeille(commande);
        } else if (commande.equals(NOTES) || commande.equals(CALCUL) || commande.equals(TACHES)
                || commande.equals(CORBEILLE) || commande.equals(HISTORIQUE)) {
            ouvrir(commande);
        } else {
            gererNote(commande);
        }
    }

    private Processus trouver(String application) {
        ArrayList<Processus> actifs = os.getProcessusActifs();
        for (int i = 0; i < actifs.size(); i++) {
            if (actifs.get(i).getNom().equals(application)) return actifs.get(i);
        }
        throw new IllegalArgumentException("Application introuvable.");
    }

    private void ouvrir(String application) throws IOException, MemoireInsuffisanteException {
        if (vue.fenetre(application) != null) {
            vue.fenetre(application).toFront();
            return;
        }
        if (application.equals(CALCUL)) {
            calculatrice = new Calculatrice();
            os.demarrerProcessus(calculatrice);
        } else {
            os.demarrerProcessus(new Application(application));
        }
        vue.ouvrir(application);
        if (application.equals(NOTES)) charger(null, "");
        if (application.equals(CORBEILLE)) actualiserCorbeille();
    }

    private void gererTache(String commande) throws IOException {
        int pid = vue.pidSelectionne();
        if (pid < 0) throw new IllegalArgumentException("Sélectionnez un processus.");
        if (commande.equals("priorite")) {
            os.modifierPriorite(pid, vue.priorite());
            return;
        }
        ArrayList<Processus> actifs = os.getProcessusActifs();
        for (int i = 0; i < actifs.size(); i++) {
            if (actifs.get(i).getPid() == pid) {
                fermer(actifs.get(i));
                return;
            }
        }
    }

    private boolean abandonnerModifications() {
        return vue.texte().equals(sauvegarde) || vue.confirmer("Abandonner les modifications non enregistrées ?");
    }

    private void fermer(Processus p) throws IOException {
        if (p.getNom().equals(NOTES) && !abandonnerModifications()) return;
        retirer(p);
    }

    private void retirer(Processus p) throws IOException {
        os.arreterProcessus(p.getPid());
        vue.retirer(p.getNom());
    }

    @Override
    public void windowClosing(WindowEvent evenement) {
        if (vue.fenetre(NOTES) != null && !abandonnerModifications()) return;
        ArrayList<Processus> actifs = os.getProcessusActifs();
        try {
            for (int i = 0; i < actifs.size(); i++) retirer(actifs.get(i));
            vue.dispose();
        } catch (IOException erreur) {
            vue.message("Fermeture non enregistrée — " + erreur.getMessage());
        }
    }

    private void charger(String fichier, String contenu) {
        nom = fichier;
        sauvegarde = contenu;
        vue.afficherTexte(contenu);
        afficherTitre();
    }

    private void afficherTitre() {
        String titre = "Sans titre";
        if (nom != null) titre = nom + ".txt";
        vue.fenetre(NOTES).setTitle(NOTES + "   ·   " + titre);
    }

    private void gererNote(String commande) throws IOException {
        if (commande.equals("Nouveau")) {
            if (abandonnerModifications()) charger(null, "");
        } else if (commande.equals("Ouvrir")) {
            String choix = vue.choisir(documents.lister(false));
            if (choix != null && abandonnerModifications()) charger(choix, documents.lire(choix));
        } else if (commande.equals("Enregistrer")) {
            enregistrer();
        } else if (nom == null) {
            vue.message("Enregistrez d'abord ce document.");
        } else if (commande.equals("Renommer")) {
            String autre = vue.demanderNom(nom);
            if (autre == null || autre.equals(nom)) return;
            documents.renommer(nom, autre);
            nom = autre;
            afficherTitre();
        } else if (commande.equals("À la corbeille") && abandonnerModifications()) {
            documents.mettreEnCorbeille(nom);
            charger(null, "");
            actualiserCorbeille();
        }
    }

    private void enregistrer() throws IOException {
        String destination = nom;
        if (nom == null) destination = vue.demanderNom("");
        if (destination == null) return;
        documents.enregistrer(destination, vue.texte(), nom == null);
        nom = destination;
        sauvegarde = vue.texte();
        afficherTitre();
    }

    private void gererCorbeille(String commande) throws IOException {
        String choix = vue.selection();
        try {
            if (commande.equals("vider")) {
                ArrayList<String> noms = documents.lister(true);
                if (!noms.isEmpty() && vue.confirmer("Supprimer définitivement tous les documents ?")) {
                    for (int i = 0; i < noms.size(); i++) documents.supprimer(noms.get(i));
                }
            } else if (choix == null) {
                vue.message("Sélectionnez un document.");
            } else if (commande.equals("restaurer")) {
                documents.restaurer(choix);
            } else if (vue.confirmer("Supprimer définitivement " + choix + " ?")) {
                documents.supprimer(choix);
            }
        } finally {
            actualiserCorbeille();
        }
    }

    private void actualiserCorbeille() throws IOException {
        if (vue.fenetre(CORBEILLE) != null) vue.afficherCorbeille(documents.lister(true));
    }

    private void actualiserHistorique() {
        if (vue.fenetre(HISTORIQUE) == null) return;
        try {
            vue.afficherHistorique(os.lireHistorique());
        } catch (IOException erreur) {
            vue.afficherHistorique("Lecture impossible — " + erreur.getMessage());
        }
    }
}
