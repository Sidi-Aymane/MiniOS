package minios;

import java.io.File;
import minios.dao.DocumentsFichiers;
import javax.swing.SwingUtilities;
import minios.controleur.ControleurMiniOS;
import minios.modele.Journal;
import minios.modele.MiniOS;
import minios.vue.VueMiniOS;

public class Main {
    public static void main(String[] args) {
        // Swing demande de construire ses composants sur sa boucle d'événements.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Journal journal = new Journal(new File("donnees/historique.txt"));
                MiniOS modele = new MiniOS(journal);
                VueMiniOS vue = new VueMiniOS();
                new ControleurMiniOS(modele, vue, new DocumentsFichiers(new File("donnees"), journal));
                vue.setVisible(true);
            }
        });
    }
}
