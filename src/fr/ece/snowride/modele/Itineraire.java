package fr.ece.snowride.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classe qui represente une succession ordonnee d'arcs formant un itineraire ou un parcours de glisse
 */
public class Itineraire {
    // attribut
    private final ArrayList<Arc> arcs;

    /**
     * Constructeur : cree un itineraire vide qu'on remplit ensuite avec ajouterArc
     */
    public Itineraire() {
        this.arcs = new ArrayList<>();
    }
    
    /**constructeur qui crée un itinéraire a partir d'une liste d'arcs deja trouvee
    * parametre arcs : les arcs du trajet dans l'ordre
     */
    public Itineraire(List<Arc> arcs) {
        this.arcs = new ArrayList<>(arcs);
    }

    /**
     * methode qui ajoute un arc a la fin de l'itineraire
     * parametre arc : arc a ajouter
     */
    public void ajouterArc(Arc arc) {
        if (arc != null) {
            arcs.add(arc); // Un arc null est ignore pour eviter une erreur plus tard
        }
    }

    /**
     * Méthode -> getter : Renvoie la liste des arcs en lecture seule
     * unmodifiableList empeche l'exterieur de modifier notre liste (add, remove..) :car c'est la classe Itineraire qui controle son contenu
     * retourne : la liste non modifiable des arcs
     */
    public List<Arc> getArcs() {
        return Collections.unmodifiableList(arcs);
    }

    /**
     * Methode qui dit si l'itineraire ne contient aucun arc (ex : depart=arrivee)
     * retourne vrai si la liste d'arcs est vide
     */
    public boolean estVide() {
        return arcs.isEmpty();
    }

    /**
     * Methode qui calcule la duree totale en additionnant la duree de chaque arc
     * retourne : somme des durees des arcs en minutes
     */
    public double dureeTotale() {
        double total = 0.0;
        for (Arc arc : arcs) {
            total += arc.duree();
        }
        return Math.round(total * 100.0) / 100.0; // arrondi a 2 decimales
    }

    /**
     * Methode : calcule la longueur totale en additionnant la longueur de chaque arc
     * retourne : somme des longueurs des arcs en metres
     */
    public int longueurTotale() {
        int total = 0;
        for (Arc arc : arcs) {
            total += arc.getLongueur();
        }
        return total;
    }

    /**
     * Methode qui compte les descentes (pistes)
     * retourne : nbre de pistes empruntees dans cet itineraire
     */
    public int nbDescentes() {
        int count = 0;
        for (Arc arc : arcs) {
            if (arc instanceof Piste) {
                count++;      // cet arc est une piste : on compte une descente
            }
        }
        return count;
    }

    /**
     * Methode qui extrait uniquement les remontees de l'itineraire, dans l'ordre
     * Retourne : liste ordonnee des remontees mecaniques empruntees
     */
    public List<RemonteeMecanique> getRemontees() {
        List<RemonteeMecanique> remontees = new ArrayList<>();
        for (Arc arc : arcs) {
            if (arc instanceof RemonteeMecanique) { // test arc si c'est une RemonteeMecanique
                remontees.add((RemonteeMecanique) arc); // convertit arc dans RemonteeMecanique
            }
        }
        return remontees;
    }

    /**
     * Methode -> getter : renvoie le depart du premier arc
     * On ne le stocke pas a part, on le retrouve a partir des arcs
     * Retourne : le point de depart, ou null si l'itineraire est vide
     */
    public PointDomaine getDepart() {
        if (arcs.isEmpty()) {
            return null;  // pas d'arc : pas de depart
        } else {
            return arcs.get(0).getDepart(); // depart du premier arc
        }
    }

    /**
     *  Methode-> getter: Renvoie l'arrivee du dernier arc (taille - 1)
     * Retourne :le  point d'arrivee, ou null si l'itineraire est vide
     */
    public PointDomaine getArrivee() {
        if (arcs.isEmpty()) {
            return null; // pas d'arc : pas d'arrivee
        } else {
            return arcs.get(arcs.size() - 1).getArrivee();    // arrivee du dernier arc
        }
    }

    /**
     * Methode qui construit  la liste des identifiants des arcs dans l'ordre (ex : "R1 -> R2")
     * Retourne : les identifiants des arcs, ou "(itineraire vide)" s'il n'y en a pas
     */
    public String resumeIds() {
        if (arcs.isEmpty()) {
            return "(itineraire vide)";
        }
        String resultat = "";
        for (int i = 0; i < arcs.size(); i++) {
            if (i > 0) {
                resultat = resultat + " -> ";     // fleche entre deux identifiants
            }
            resultat = resultat + arcs.get(i).getIdentifiant();
        }
        return resultat;
    }

    /**
     * Methode : construit le texte affiche quand on fait :
     * System.out.println(itineraire) : une ligne de resume (identifiants, longueur, duree, descentes), puis le detail numerote de chaque arc
     * Retourne : texte decrivant l'itineraire
     */
    @Override
    public String toString() {
        if (arcs.isEmpty()) {
            return "Itineraire vide : 0 arc, 0 m, 0.0 min";
        }
        // ligne de resume
        String resultat = String.format("Itineraire [%s] | Longueur : %d m | Duree : %.2f min | Descentes : %d\n",
                resumeIds(), longueurTotale(), dureeTotale(), nbDescentes());
        // une ligne par arc (i + 1 car la numerotation affichee commence a 1)
        for (int i = 0; i < arcs.size(); i++) {
            resultat = resultat + String.format("  %d. %s\n", i + 1, arcs.get(i).toString());
        }
        return resultat;
    }
}
