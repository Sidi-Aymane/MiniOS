package minios.modele;

import java.math.BigDecimal;
import java.math.MathContext;

public class Calculatrice extends Application {
    private String saisie = "0";
    private BigDecimal gauche;
    private String operation = "";
    private boolean nouvelleSaisie = true;

    public Calculatrice() {
        super(CALCUL);
    }

    @Override
    public int calculerMemoire() {
        return 70;
    }

    private void effacer() {
        saisie = "0";
        operation = "";
        nouvelleSaisie = true;
    }

    private void calculer() {
        BigDecimal droite = new BigDecimal(saisie);
        BigDecimal resultat = droite;
        if (operation.equals("+")) resultat = gauche.add(droite);
        if (operation.equals("−")) resultat = gauche.subtract(droite);
        if (operation.equals("×")) resultat = gauche.multiply(droite);
        if (operation.equals("÷")) {
            if (droite.signum() == 0) {
                effacer();
                throw new IllegalArgumentException("Division par zéro impossible.");
            }
            resultat = gauche.divide(droite, MathContext.DECIMAL64);
        }
        saisie = resultat.stripTrailingZeros().toPlainString();
    }

    public String appuyer(String touche) {
        if (touche.equals("C")) {
            effacer();
        } else if ("0123456789,".contains(touche)) {
            if (nouvelleSaisie) saisie = "0";
            nouvelleSaisie = false;
            if (touche.equals(",")) {
                if (!saisie.contains(".")) saisie += ".";
            } else if (saisie.equals("0")) {
                saisie = touche;
            } else {
                saisie += touche;
            }
        } else {
            if (!nouvelleSaisie && !operation.isEmpty()) calculer();
            gauche = new BigDecimal(saisie);
            operation = touche;
            if (touche.equals("=")) operation = "";
            nouvelleSaisie = true;
        }
        return saisie.replace('.', ',');
    }
}