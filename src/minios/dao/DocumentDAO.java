package minios.dao;

import java.io.IOException;
import java.util.ArrayList;

public interface DocumentDAO {
    String retirerAvertissement();
    ArrayList<String> lister(boolean corbeille) throws IOException;
    String lire(String nom) throws IOException;
    void enregistrer(String nom, String texte, boolean nouveau) throws IOException;
    void renommer(String nom, String autre) throws IOException;
    void mettreEnCorbeille(String nom) throws IOException;
    void restaurer(String nom) throws IOException;
    void supprimer(String nom) throws IOException;
}
