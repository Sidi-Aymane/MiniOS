package minios.modele;

import java.io.IOException;
import java.util.ArrayList;

public class MiniOS {
    private final int memoireTotale;
    private final ArrayList<Processus> processusActifs;
    private final Journal journal;

    public MiniOS(Journal journal) {
        if (journal == null) {
            throw new IllegalArgumentException("Le journal est obligatoire.");
        }
        this.memoireTotale = 300;
        this.processusActifs = new ArrayList<Processus>();
        this.journal = journal;
    }

    public int getMemoireTotale() {
        return memoireTotale;
    }

    public int getMemoireUtilisee() {
        int total = 0;
        for (int i = 0; i < processusActifs.size(); i++) {
            total += processusActifs.get(i).getMemoireAllouee();
        }
        return total;
    }

    public int getMemoireLibre() {
        return memoireTotale - getMemoireUtilisee();
    }

    public ArrayList<Processus> getProcessusActifs() {
        // Une copie protège la liste interne contre les suppressions externes.
        return new ArrayList<Processus>(processusActifs);
    }

    public void demarrerProcessus(Processus processus)
            throws MemoireInsuffisanteException, IOException {
        if (processus == null) {
            refuser(null, "Le processus est obligatoire.");
        }
        if (processus.estDejaDemarre()) {
            refuser(processus, "Ce processus a déjà été démarré. Créez une nouvelle instance.");
        }
        // Le polymorphisme choisit la méthode de la sous-classe.
        int demandee = processus.calculerMemoire();
        if (demandee <= 0) {
            refuser(processus, "La mémoire demandée doit être strictement positive.");
        }
        if (demandee > getMemoireLibre()) {
            MemoireInsuffisanteException erreur =
                    new MemoireInsuffisanteException(demandee, getMemoireLibre());
            journal.enregistrer("REFUS", processus, erreur.getMessage());
            throw erreur;
        }
        // On sauvegarde avant de modifier l'état : un échec d'écriture annule l'opération.
        journal.enregistrer("DEMARRAGE", processus, demandee + " Mo réservés.");
        processus.activer(demandee);
        processusActifs.add(processus);
    }

    public void arreterProcessus(int pid) throws IOException {
        for (int i = 0; i < processusActifs.size(); i++) {
            Processus processus = processusActifs.get(i);
            if (processus.getPid() == pid) {
                journal.enregistrer("ARRET", processus,
                        processus.getMemoireAllouee() + " Mo libérés.");
                processus.desactiver();
                processusActifs.remove(i);
                return;
            }
        }
        refuser(null, "Aucun processus actif avec le PID " + pid + ".");
    }

    private void refuser(Processus processus, String message) throws IOException {
        journal.enregistrer("REFUS", processus, message);
        throw new IllegalArgumentException(message);
    }

    public String lireHistorique() throws IOException {
        return journal.lireHistorique();
    }

    public void modifierPriorite(int pid, String valeur) throws IOException {
        if (!"Normale".equals(valeur) && !"Haute".equals(valeur) && !"Basse".equals(valeur)) {
            throw new IllegalArgumentException("Priorité inconnue.");
        }
        for (int i = 0; i < processusActifs.size(); i++) {
            Processus p = processusActifs.get(i);
            if (p.getPid() == pid) {
                journal.enregistrer("PRIORITÉ", p, p.getPriorite() + " → " + valeur);
                p.setPriorite(valeur);
                return;
            }
        }
        refuser(null, "PID inconnu " + pid);
    }
}
