package fr.ece.snowride.exception;

/**
 * Exception levee lorsqu'un identifiant d'arc (piste ou remontee) est introuvable.
 */
public class ArcInconnuException extends Exception { //herite de Exception=explicitement
    private final String identifiant; //attribut

    public ArcInconnuException(String identifiant) { //constructeur
        super("arc inconnu " + identifiant); //herite de exception (appelle constructeur)
        this.identifiant = identifiant;
    }

    public String getIdentifiant() {
        return identifiant;
    } // lit id de l'arc
}
