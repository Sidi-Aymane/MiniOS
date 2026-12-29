package minios.vue;

import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import minios.modele.*;
import static minios.modele.Application.*;

public class VueMiniOS extends JFrame {
    private final Color nuit = new Color(13, 22, 46);
    private final Color accent = new Color(152, 200, 255);
    private final JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 6));
    private final JLabel heure = new JLabel();
    private final JLabel ram = new JLabel();
    private final JProgressBar jauge = new JProgressBar();
    private final JDesktopPane bureau = new JDesktopPane() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D dessin = (Graphics2D) g.create();
            dessinerPaysage(dessin, getWidth(), getHeight());
            dessin.dispose();
        }
    };
    private ActionListener actions;
    private Timer horloge;
    private JTextArea texte;
    private JTextArea historique;
    private JTextField ecran;
    private JList<String> corbeille;
    private JTable tableau;
    private DefaultTableModel lignes;
    private JLabel bilan;
    private JComboBox<String> priorites;

    public VueMiniOS() {
        super("MiniOS 2.0");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(960, 620));
        setSize(1160, 740);
        setLocationRelativeTo(null);
    }

    // Décor du bureau redessiné à chaque changement de taille.
    private void dessinerPaysage(Graphics2D g, int w, int h) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(28, 44, 92), 0, h, new Color(69, 125, 180)));
        g.fillRect(0, 0, w, h);
        g.setColor(new Color(184, 215, 249));
        g.fillOval(w * 66 / 100, h / 5, h / 4, h / 4);
        g.setColor(new Color(53, 94, 150));
        g.fillPolygon(new int[]{0,w/3,w/2,3*w/4,w,w,0},
                new int[]{h/2,h/3,3*h/5,h/3,h/2,h,h},7);
        g.setColor(new Color(31, 76, 112));
        g.fillPolygon(new int[]{0,w/4,w/2,4*w/5,w,w,0},
                new int[]{h/3,2*h/3,h/2,3*h/4,h/2,h,h},7);
        g.setColor(new Color(22, 49, 85));
        g.fillPolygon(new int[]{0,w/3,w*2/3,w,w,0},new int[]{h*3/4,h*3/5,h*4/5,h*2/3,h,h},6);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 42));
        g.drawString("MiniOS", 42, 82);
        g.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        g.drawString("Bureau", 44, 112);
    }

    public void construire(ActionListener actions) {
        this.actions = actions;
        JPanel menu = new JPanel(new GridLayout(5, 1, 0, 10));
        menu.setBackground(nuit);
        String[] noms = {NOTES, CALCUL, TACHES, CORBEILLE, HISTORIQUE};
        for (int i = 0; i < noms.length; i++) {
            JButton b = boutonBureau(noms[i]);
            b.setIcon(new IconeMenu(i));
            b.setIconTextGap(12);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            menu.add(b);
        }
        JPanel gauche = new JPanel(new BorderLayout(0, 30));
        gauche.setBackground(nuit);
        gauche.setBorder(BorderFactory.createEmptyBorder(24, 14, 24, 14));
        java.net.URL ressource = VueMiniOS.class.getResource("images/minios.png");
        ImageIcon original;
        if (ressource != null) {
            original = new ImageIcon(ressource);
        } else {
            // VS Code lance depuis la racine du projet même avant la copie des ressources.
            original = new ImageIcon("OS logo/MiniOS minimalist logo.png");
        }
        setIconImage(original.getImage());
        Image miniature = original.getImage().getScaledInstance(-1, 75, Image.SCALE_AREA_AVERAGING);
        JLabel logo = new JLabel("MiniOS", new ImageIcon(miniature), SwingConstants.CENTER);
        logo.setOpaque(false);
        logo.setHorizontalTextPosition(SwingConstants.CENTER);
        logo.setVerticalTextPosition(SwingConstants.BOTTOM);
        logo.setIconTextGap(5);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 22));
        JPanel haut = new JPanel(new BorderLayout(0, 30));
        haut.setOpaque(false);
        haut.add(logo, BorderLayout.NORTH);
        haut.add(menu);
        gauche.add(haut, BorderLayout.NORTH);
        JPanel memoire = new JPanel(new GridLayout(2, 1, 0, 3));
        memoire.setOpaque(false);
        ram.setForeground(Color.WHITE);
        jauge.setForeground(accent);
        jauge.setBackground(new Color(41, 60, 90));
        jauge.setBorderPainted(false);
        jauge.setPreferredSize(new Dimension(160, 4));
        memoire.add(ram);
        memoire.add(jauge);
        add(gauche, BorderLayout.WEST);
        add(bureau);
        barre.setBackground(nuit);
        JPanel bas = new JPanel(new BorderLayout());
        bas.setBackground(nuit);
        bas.setPreferredSize(new Dimension(0, 48));
        heure.setForeground(accent);
        JPanel etat = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        etat.setOpaque(false);
        etat.add(memoire);
        etat.add(heure);
        bas.add(barre);
        bas.add(etat, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
        horloge = new Timer(1000, actions);
        horloge.setActionCommand("tic");
        horloge.start();
        actualiserHeure();
    }

    public void actualiserHeure() {
        heure.setText(new SimpleDateFormat("dd/MM   HH:mm:ss   ").format(new Date()));
    }

    @Override
    public void dispose() {
        if (horloge != null) horloge.stop();
        super.dispose();
    }

    private JButton bouton(String libelle, String commande) {
        JButton b = new JButton(libelle);
        b.setActionCommand(commande);
        b.addActionListener(actions);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(225, 242, 244));
        b.setBorder(BorderFactory.createEmptyBorder(9, 10, 9, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton boutonBureau(String nom) {
        JButton b = new JButton(nom) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D dessin = (Graphics2D) g.create();
                dessin.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                dessin.setColor(new Color(32, 48, 79));
                if (getModel().isRollover() || hasFocus()) dessin.setColor(new Color(49, 73, 114));
                if (getModel().isPressed()) dessin.setColor(new Color(38, 65, 108));
                dessin.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                dessin.dispose();
                super.paintComponent(g);
            }
        };
        b.addActionListener(actions);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        b.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public JInternalFrame fenetre(String nom) {
        JInternalFrame[] toutes = bureau.getAllFrames();
        for (int i = 0; i < toutes.length; i++) {
            if (nom.equals(toutes[i].getName())) return toutes[i];
        }
        return null;
    }

    public void ouvrir(String nom) {
        JInternalFrame f = new JInternalFrame(nom, true, true, true, false);
        f.setName(nom);
        f.setDefaultCloseOperation(JInternalFrame.DO_NOTHING_ON_CLOSE);
        f.addInternalFrameListener(new InternalFrameAdapter() {
            @Override
            public void internalFrameClosing(InternalFrameEvent e) {
                actions.actionPerformed(new ActionEvent(f, 0, "fermer:" + nom));
            }
        });
        JPanel contenu = new JPanel(new BorderLayout(8, 10));
        contenu.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        f.setContentPane(contenu);
        f.setSize(690, 430);
        if (nom.equals(NOTES)) creerNotes(contenu);
        if (nom.equals(CALCUL)) {
            creerCalcul(contenu);
            f.setSize(330, 420);
        }
        if (nom.equals(TACHES)) creerTaches(contenu);
        if (nom.equals(CORBEILLE)) creerCorbeille(contenu);
        if (nom.equals(HISTORIQUE)) {
            historique = new JTextArea();
            historique.setEditable(false);
            historique.setFont(new Font("Consolas", Font.PLAIN, 13));
            contenu.add(new JScrollPane(historique));
        }
        int marge = 14 + bureau.getAllFrames().length * 22;
        f.setLocation(Math.min(marge, Math.max(0, bureau.getWidth()-f.getWidth())), marge);
        bureau.add(f);
        f.setVisible(true);
        f.toFront();
        JButton tache = boutonBureau(nom);
        tache.setName(nom);
        barre.add(tache);
        barre.revalidate();
        barre.repaint();
    }

    public void retirer(String nom) {
        fenetre(nom).dispose();
        for (int i = 0; i < barre.getComponentCount(); i++) {
            if (nom.equals(barre.getComponent(i).getName())) {
                barre.remove(i);
                break;
            }
        }
        barre.revalidate();
        barre.repaint();
    }

    private void creerNotes(JPanel p) {
        JPanel outils = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        String[] commandes = {"Nouveau", "Ouvrir", "Enregistrer", "Renommer", "À la corbeille"};
        for (int i = 0; i < commandes.length; i++) outils.add(bouton(commandes[i], commandes[i]));
        texte = new JTextArea();
        texte.setFont(new Font("Segoe UI", Font.PLAIN, 17));
        texte.setMargin(new Insets(12, 14, 12, 14));
        texte.setLineWrap(true);
        texte.setWrapStyleWord(true);
        p.add(outils, BorderLayout.NORTH);
        p.add(new JScrollPane(texte));
    }

    private void creerCalcul(JPanel p) {
        ecran = new JTextField("0");
        ecran.setEditable(false);
        ecran.setHorizontalAlignment(JTextField.RIGHT);
        ecran.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JPanel clavier = new JPanel(new GridLayout(4, 4, 5, 5));
        String touches = "789÷456×123−0,=+";
        for (int i = 0; i < touches.length(); i++) {
            String t = touches.substring(i, i+1);
            JButton b = bouton(t, "calcul:" + t);
            b.setFont(new Font("Segoe UI", Font.BOLD, 20));
            if (i % 4 == 3 || t.equals("=")) b.setBackground(new Color(123, 237, 206));
            clavier.add(b);
        }
        p.add(ecran, BorderLayout.NORTH);
        p.add(clavier);
        p.add(bouton("C   Effacer", "calcul:C"), BorderLayout.SOUTH);
    }

    private void creerTaches(JPanel p) {
        String[] titres = {"PID", "Application", "RAM (Mo)", "Durée", "Priorité"};
        lignes = new DefaultTableModel(titres, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) { return false; }
        };
        tableau = new JTable(lignes);
        tableau.setRowHeight(30);
        tableau.getColumnModel().getColumn(1).setPreferredWidth(200);
        tableau.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bilan = new JLabel();
        JPanel outils = new JPanel();
        priorites = new JComboBox<>(new String[]{"Normale", "Basse", "Haute"});
        outils.add(priorites);
        outils.add(bouton("Appliquer la priorité", "priorite"));
        outils.add(bouton("Terminer le processus", "terminer"));
        p.add(bilan, BorderLayout.NORTH);
        p.add(new JScrollPane(tableau));
        p.add(outils, BorderLayout.SOUTH);
    }

    private void creerCorbeille(JPanel p) {
        corbeille = new JList<>();
        corbeille.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        corbeille.setFixedCellHeight(28);
        JPanel outils = new JPanel();
        outils.add(bouton("Restaurer", "restaurer"));
        outils.add(bouton("Supprimer définitivement", "supprimer"));
        outils.add(bouton("Vider la corbeille", "vider"));
        p.add(new JScrollPane(corbeille));
        p.add(outils, BorderLayout.SOUTH);
    }

    public void actualiserDurees(MiniOS os) {
        if (fenetre(TACHES) == null) return;
        ArrayList<Processus> actifs = os.getProcessusActifs();
        for (int i = 0; i < actifs.size() && i < lignes.getRowCount(); i++) {
            lignes.setValueAt(actifs.get(i).getDureeSecondes() + " s", i, 3);
        }
    }

    public void actualiser(MiniOS os) {
        ram.setText("RAM   " + os.getMemoireUtilisee() + " Mo   ·   " + os.getMemoireLibre() + " Mo libres");
        jauge.setMaximum(os.getMemoireTotale());
        jauge.setValue(os.getMemoireUtilisee());
        if (fenetre(TACHES) == null) return;
        bilan.setText(ram.getText() + "   ·   Total " + os.getMemoireTotale() + " Mo");
        int pid = pidSelectionne();
        lignes.setRowCount(0);
        ArrayList<Processus> actifs = os.getProcessusActifs();
        for (int i = 0; i < actifs.size(); i++) {
            Processus p = actifs.get(i);
            lignes.addRow(new Object[]{p.getPid(), p.getNom(), p.getMemoireAllouee(),
                    p.getDureeSecondes() + " s", p.getPriorite()});
            if (pid == p.getPid()) tableau.setRowSelectionInterval(i, i);
        }
    }

    public int pidSelectionne() {
        if (tableau.getSelectedRow() < 0) return -1;
        return (Integer) lignes.getValueAt(tableau.getSelectedRow(), 0);
    }

    public String priorite() { return (String) priorites.getSelectedItem(); }
    public String texte() { return texte.getText(); }
    public void afficherTexte(String contenu) { texte.setText(contenu); }
    public void resultat(String valeur) { ecran.setText(valeur); }
    public String selection() { return corbeille.getSelectedValue(); }
    public void afficherCorbeille(ArrayList<String> noms) { corbeille.setListData(noms.toArray(new String[0])); }
    public void afficherHistorique(String contenu) {
        historique.setText(contenu);
        historique.setCaretPosition(contenu.length());
    }

    public String demanderNom(String initial) {
        return (String) JOptionPane.showInternalInputDialog(bureau, "Nom sans extension", NOTES,
                JOptionPane.PLAIN_MESSAGE, null, null, initial);
    }

    public String choisir(ArrayList<String> noms) {
        if (noms.isEmpty()) {
            message("Aucun document enregistré.");
            return null;
        }
        return (String) JOptionPane.showInternalInputDialog(bureau, "Document à ouvrir", NOTES,
                JOptionPane.PLAIN_MESSAGE, null, noms.toArray(), noms.get(0));
    }

    public boolean confirmer(String question) {
        return JOptionPane.showInternalConfirmDialog(bureau, question, "MiniOS",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    public void message(String message) {
        JOptionPane.showInternalMessageDialog(bureau, message, "MiniOS", JOptionPane.INFORMATION_MESSAGE);
    }
}
