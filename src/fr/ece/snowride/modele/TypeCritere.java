package fr.ece.snowride.modele;

//Critere d'optimisation pour la recherche d'itineraire
//l'usager choisit s'il veut le trajet le plus court en duree, en longueur, ou multicritere

public enum TypeCritere {
    // libelle : texte affiche a l'utilisateur ici duree, longueur et multicritere
    DUREE("duree"), // trajet le plus rapide (en min)
    LONGUEUR("longueur"), // trajet le plus court (en m)
    MULTICRITERE("multicritere"); // somme de plusieurs criteres

    private final String libelle;

    // Associe a chaque valeur de enum son libelle
    TypeCritere(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
