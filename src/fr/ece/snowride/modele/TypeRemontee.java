package fr.ece.snowride.modele;

/**
 * Types de remontees mecaniques du domaine skiable.
 */
public enum TypeRemontee {
    TELESKI("téléski", "Teleski"),// libelle & code csv
    TELESIEGE("télésiège", "Telesiege"), //libelle & code csv
    TELECABINE("télécabine", "Telecabine"); //libelle & code csv

    private final String libelle; //texte affiché à l'écran
    private final String codeCsv; //code csv dans les fichiers

    TypeRemontee(String libelle, String codeCsv) { //constructeur
        this.libelle = libelle;
        this.codeCsv = codeCsv;
    }

    public String getLibelle() {
        return libelle;
    } // lit le libelle

    public String getCodeCsv() {
        return codeCsv;
    } //lit le code csv

    /**
     * Convertit une chaine TypeRemontee pour comprendre saisie utilisateur & fichiers csv.
     * retourne le type de remontee
     */
    public static TypeRemontee fromString(String valeur) {
        if (valeur == null) { //si donne pas de type de remontee ou type invalide lance exception
            throw new IllegalArgumentException("Type de remontee manquant");
        }
        String norm = valeur.trim().toLowerCase()
                .replace("é", "e") //remplace les é par e
                .replace("è", "e"); //remplace les è par e
        switch (norm) {
            case "teleski": //teleski ou téléski
                return TELESKI;
            case "telesiege": //telesiege ou télésiège
                return TELESIEGE;
            case "telecabine": //telecabine ou télécabine
                return TELECABINE;
            default: //si correspond pas lance exception
                throw new IllegalArgumentException(
                        "Type de remontee invalide : " + valeur + " (attendu : Teleski, Telesiege ou Telecabine)");
        }
    }

    @Override //redefinit methode toString de RemonteeMecanique
    public String toString() {
        return libelle;
    } //quand affiche typeRemontee renvoie son libelle
}
