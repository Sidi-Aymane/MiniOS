package minios.modele;

public class MemoireInsuffisanteException extends Exception {
    private static final long serialVersionUID = 1L;

    public MemoireInsuffisanteException(int demandee, int disponible) {
        super("Mémoire insuffisante : " + demandee + " Mo demandés, "
                + disponible + " Mo disponibles.");
    }
}
