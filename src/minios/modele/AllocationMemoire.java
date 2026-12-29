package minios.modele;

/** Réservation créée et détenue par un seul processus. */
public final class AllocationMemoire {
    private final int quantite;

    AllocationMemoire(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("L'allocation doit être strictement positive.");
        }
        this.quantite = quantite;
    }

    public int getQuantite() {
        return quantite;
    }
}
