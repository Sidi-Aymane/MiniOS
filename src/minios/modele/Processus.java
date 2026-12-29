package minios.modele;

public abstract class Processus {
    private static int prochainPid = 1;
    private final int pid;
    private final String nom;
    private AllocationMemoire allocation;
    private boolean dejaDemarre;
    private long debut;
    private String priorite = "Normale";

    public String getPriorite() {
        return priorite;
    }

    void setPriorite(String priorite) {
        this.priorite = priorite;
    }

    public long getDureeSecondes() {
        if (!estActif()) return 0;
        return (System.nanoTime() - debut) / 1_000_000_000L;
    }

    protected Processus(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire.");
        }
        if (prochainPid == Integer.MAX_VALUE) {
            throw new IllegalStateException("Aucun nouveau PID disponible.");
        }
        this.pid = prochainPid;
        prochainPid++;
        this.nom = nom;
        this.allocation = null;
        this.dejaDemarre = false;
    }

    public abstract int calculerMemoire();

    public int getPid() {
        return pid;
    }

    public String getNom() {
        return nom;
    }

    public boolean estActif() {
        return allocation != null;
    }

    public boolean estDejaDemarre() {
        return dejaDemarre;
    }

    public int getMemoireAllouee() {
        if (allocation == null) {
            return 0;
        }
        return allocation.getQuantite();
    }

    // Accès limité au modèle : la vue ne peut pas modifier l'allocation.
    final void activer(int quantite) {
        if (dejaDemarre) {
            throw new IllegalStateException("Ce processus a déjà été démarré.");
        }
        allocation = new AllocationMemoire(quantite);
        debut = System.nanoTime();
        dejaDemarre = true;
    }

    final void desactiver() {
        allocation = null;
    }
}
