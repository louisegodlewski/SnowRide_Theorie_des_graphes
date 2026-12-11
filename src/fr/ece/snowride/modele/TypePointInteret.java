package fr.ece.snowride.modele; //déclaration package

/**
 * Types de points d'interet presents sur un point du domaine.
 */

public enum TypePointInteret { //énumération des types de points d'intérets possibles
    AUCUN("aucun"),
    RESTAURANT("restaurant"),
    SALLE_HORS_SAC("salle hors-sac"),
    SANITAIRES("sanitaires"),
    POSTE_SECOURS("poste de secours"),
    PANORAMA("panorama"),
    GARE("gare"),
    AUTRE("autre");

    private final String libelle; //déclaration attribut libelle

    TypePointInteret(String libelle) { //constructeur
        this.libelle = libelle;
    }

    public String getLibelle() { //getter
        return libelle;
    }

    /**
     * La méthode fromString(String valeur) convertit un libelle texte en TypePointInteret
     * paramètre : valeur texte lu dans le fichier CSV
     * retourne : type correspondant (AUCUN si vide)
     */

    public static TypePointInteret fromString(String valeur) {
        if (valeur == null || valeur.trim().isEmpty()) { //si chaîne nulle ou vide après trim
            return AUCUN; //on renvoie AUCUN
        }
        String norm = valeur.trim().toLowerCase(); //on met la chaine en minuscules et on enlève espaces superflus au début et à la fin

        //tests pour associer mots clés dans csv à la constante de l'énumération qui correspond
        if (norm.contains("restaurant") || norm.contains("chalet")) {
            return RESTAURANT;
        }
        if (norm.contains("hors-sac") || norm.contains("hors sac")) {
            return SALLE_HORS_SAC;
        }
        if (norm.contains("sanitaire") || norm.contains("wc") || norm.contains("toilette")) {
            return SANITAIRES;
        }
        if (norm.contains("secours")) {
            return POSTE_SECOURS;
        }
        if (norm.contains("panorama") || norm.contains("belvedere")) {
            return PANORAMA;
        }
        if (norm.contains("gare")) {
            return GARE;
        }
        return AUTRE; //si aucun trouvé on renvoie AUTRE
    }

    @Override
    public String toString() { //redéfinition pour afficher le libelle directement
        return libelle;
    }
}
