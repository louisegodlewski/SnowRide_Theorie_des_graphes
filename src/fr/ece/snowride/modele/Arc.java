package fr.ece.snowride.modele;

import java.util.Objects;

/**
 * Classe abstraite : arc oriente (piste ou remontee)
 */
public abstract class Arc { //classe abstraite car arc=piste ou remontee
    private final String identifiant; //identifiant
    private final String nom; //nom
    private final int longueur;//longueur en m
    private EtatArc etat; //etat ouvert ou ferme
    private final PointDomaine depart; //pt depart de l'arc
    private final PointDomaine arrivee;// pt d'arrivee de l'arc

    /**
     * Arc : Construit un arc oriente entre deux points du domaine.
     */
    protected Arc(String identifiant, String nom, int longueur, EtatArc etat,
                  PointDomaine depart, PointDomaine arrivee) {
        if (identifiant == null || identifiant.trim().isEmpty()) { //si id existe pas lance exception
            throw new IllegalArgumentException("L'identifiant de l'arc est obligatoire.");
        }
        if (nom == null || nom.trim().isEmpty()) { //si nom existe pas lance excpetion
            throw new IllegalArgumentException("Le nom de l'arc est obligatoire.");
        }
        if (longueur <= 0) { //si longueur <0 lance exception
            throw new IllegalArgumentException("Valeur non strictement positive pour longueur : " + longueur);
        }
        if (etat == null || depart == null || arrivee == null) { //si etat, depart ou arrivee null lance exception
            throw new IllegalArgumentException("Etat, depart et arrivee sont obligatoires.");
        }
        this.identifiant = identifiant.trim();
        this.nom = nom.trim();
        this.longueur = longueur;
        this.etat = etat;
        this.depart = depart;
        this.arrivee = arrivee;
    }

    public String getIdentifiant() {
        return identifiant;
    } //lit identifiant arc

    public String getNom() {
        return nom;
    } //lit nom arc

    public int getLongueur() {
        return longueur;
    } //lit longueur arc

    public EtatArc getEtat() {
        return etat;
    } //lit etat arc

    public void setEtat(EtatArc etat) { //modification etat arc
        if (etat != null) {
            this.etat = etat;//met a jour l'etat de l'arc
        }
    }

    public PointDomaine getDepart() {
        return depart;
    } //lit pt depart arc

    public PointDomaine getArrivee() {
        return arrivee;
    } //lit pt arrivee arc

    public boolean estOuvert() {
        return etat == EtatArc.OUVERT;
    } //indique si arc ouvert (true=ouvert, false=ferme)

    /**
     * Calcule dénivelé = difference d'altitude entre le point de depart et le point d'arrivee
     * =>  valeur absolue de depart - arrivee
     * Retourne denivele en metres
     */
    public int denivele() {
        return depart.getAltitude() - arrivee.getAltitude();
    }

    public abstract double duree(); //duree de parcours de l'arc en min

    @Override //redefinit methode equals
    public boolean equals(Object o) { 
        if (this == o) return true;//si memes objets = egaux
        if (!(o instanceof Arc)) return false; //si objets differents = pas egaux
        Arc arc = (Arc) o;
        return identifiant.equals(arc.identifiant);//deux arcs egaux si meme id
    }

    @Override //redefinit methode hashCode
    public int hashCode() {
        return Objects.hash(identifiant);
    }//genere numero grace a id pour que hashmap et hashset retrouve l'arc
}
