package fr.ece.snowride.exception;

/**
 * Exception levee quand pb chargement fichiers CSV (fichier introuvable, double, valeur impossible..)
 */
public class ChargementDomaineException extends Exception { //herite de Exception = explicite
    private final String nomFichier; //nom du fichier erreur
    private final int numeroLigne; //num ligne erreur (ou 0 si pas précisé)

    /**
     * Construit une exception de chargement avec localisation precise.
     *
     * parametres : nomFichier(=nom du fichier concerne), numeroLigne (=num de la ligne erreur (0 si erreur globale), message (=description du pb)
          */
    public ChargementDomaineException(String nomFichier, int numeroLigne, String message) {
        super(formaterMessage(nomFichier, numeroLigne, message)); //appelle constricteur Exception
        this.nomFichier = nomFichier;
        this.numeroLigne = numeroLigne;
    }

    private static String formaterMessage(String nomFichier, int numeroLigne, String message) { //message d'erreur (fichier et ligne pb)
        if (numeroLigne > 0) { //si on connait ligne pb le message affiche nom+num
            return String.format("[%s - ligne %d] %s", nomFichier, numeroLigne, message);
        }
        return String.format("[%s] %s", nomFichier, message);//sinon message affiche nom
    }

    public String getNomFichier() {
        return nomFichier;
    } //lit nom du fichier csv avec erreur

    public int getNumeroLigne() {
        return numeroLigne;
    } //lit num ligne erreur
}
