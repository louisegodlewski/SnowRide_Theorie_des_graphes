package fr.ece.snowride.exception;

/**
 * Exception levee quand un id d'un point du domaine est introuvable.
 */
public class PointInconnuException extends Exception { //herite de Exception = explicitement
    private final String identifiant; //id du pt introuveable

    public PointInconnuException(String identifiant) { //constructeur
        super("point inconnu " + identifiant); //appelle constructeur de Exception
        this.identifiant = identifiant;
    }

    public String getIdentifiant() {
        return identifiant;
    } //lit id du pt introuvable
}
