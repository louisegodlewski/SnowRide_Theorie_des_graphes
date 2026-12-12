package fr.ece.snowride.modele;

/**
 * EtatARc = etat d'ouverture d'un arc (=piste ou remontee)
 */
public enum EtatArc {  //deux etats possibles
    OUVERT("ouvert"), //libelle ouvert
    FERME("ferme"); //libelle ferme

    private final String libelle; //texte affiché à l'écran

    EtatArc(String libelle) {
        this.libelle = libelle;
    } //constructeur

    public String getLibelle() {
        return libelle;
    } //lit libelle

    /**
     * Convertit une chaine CSV en EtatArc
     *
     * @param valeur texte lu dans le fichier
     * @return etat correspondant
     * @throws IllegalArgumentException si la valeur n'est ni "ouvert" ni "ferme"
     */
    public static EtatArc fromString(String valeur) {
        if (valeur == null) { //si valeur null lance exception
            throw new IllegalArgumentException("Etat manquant");
        }
        String norm = valeur.trim().toLowerCase(); //enleve espaces et met en minuscules
        if ("ouvert".equals(norm)) { //si chaine ouvert
            return OUVERT;
        }
        if ("ferme".equals(norm) || "fermé".equals(norm)) { //si chaine ferme
            return FERME;
        }
        throw new IllegalArgumentException("Etat invalide : " + valeur + " (attendu : ouvert ou ferme)");
    }

    @Override //redefinit methode toString (objet->texte)
    public String toString() {
        return libelle;
    } //quand affiche EtatArc renvoie son libelle
}
