package fr.ece.snowride.modele;

/**
 * Niveau de difficulte d'une piste
 */
public enum Niveau { //4 niveau de difficulté de pistes
    VERT(1, "vert"), //niveau facile : ordre 1 & libelle vert
    BLEU(2, "bleu"), //niveau intermediaire : ordre 2 & libelle bleu
    ROUGE(3, "rouge"), //niveau difficile : ordre 3 & libelle rouge
    NOIR(4, "noir"); //niveau expert : ordre 4 & libelle noir

    private final int ordre; //numero de difficulté
    private final String libelle; //nom de couleur / difficulté

    Niveau(int ordre, String libelle) { //constructeur
        this.ordre = ordre;
        this.libelle = libelle;
    }

    public int getOrdre() {
        return ordre;
    } //lit ordre difficulté

    public String getLibelle() {
        return libelle;
    } //lit libelle du niveau

    public boolean estInferieurOuEgal(Niveau niveauMax) { //si niveau inferieur ou egal a un niveau max autorisé (skieur)
        if (niveauMax == null) { //si aucun niv max
            return true; //tous les niveaux sont acceptés
        }
        return this.ordre <= niveauMax.ordre; //compare et retourne true ou false
    }

    /**
     * Convertit une chaine en Niveau pour comprendre saisie utilsateur et fichiers csv
     *
     * @param valeur texte CSV ou saisie utilisateur
     * @return niveau correspondant
     * @throws IllegalArgumentException si la valeur est inconnue
     */
    public static Niveau fromString(String valeur) {
        if (valeur == null) { //si aucune valeur lance exception
            throw new IllegalArgumentException("Niveau de piste manquant");
        }
        String norm = valeur.trim().toLowerCase(); //enleve espaces & met en minuscule
        for (Niveau n : values()) {
            if (n.libelle.equals(norm)) { //compare libelle avec chaine
                return n; //retourne niveau
            }
        }
        throw new IllegalArgumentException("Niveau de piste invalide : " + valeur + " (attendu : vert, bleu, rouge ou noir)"); //exception si niveau piste invalide
    }

    @Override //redefinit methode toString
    public String toString() {
        return libelle;
    } //quand affiche niveau retourne son libelle
}
