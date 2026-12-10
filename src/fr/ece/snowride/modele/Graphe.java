package fr.ece.snowride.modele; //déclaration package

//on importe les collections
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Structure de donnees du multigraphe oriente representant le domaine skiable,
 * par double indexation de listes d'adjacence (arcs sortants et arcs entrants).
 * Complexite d'acces aux voisins en O(1) en moyenne.
 */

public class Graphe {
    //déclaration attributs
    private final Map<String, ArrayList<Arc>> sortants; //associe à chaque point la liste de ses arcs sortants
    private final Map<String, ArrayList<Arc>> entrants; //associe à chaque point la liste de ses arcs entrants

    //constructeur
    public Graphe() {
        this.sortants = new HashMap<>();
        this.entrants = new HashMap<>();
    }

    /**
     * Méthode qui enregistre un sommet dans les tables d'adjacence (utile pour les points isoles).
     * paramètre : point du domaine a initialiser
     */

    public void initialiserPoint(PointDomaine point) {
        if (point == null) return; //vérifie que point pas null
        sortants.computeIfAbsent(point.getIdentifiant(), k -> new ArrayList<>()); //crée une liste d'arcs sortants vide si le point n'existe pas déjà dans la Map
        entrants.computeIfAbsent(point.getIdentifiant(), k -> new ArrayList<>());// Crée une liste d'arcs entrants vide si le point n'existe pas déjà dans la Map
    }

    /**
     * Méthoque qui ajoute un arc oriente dans la liste des sortants du depart et dans la liste des entrants de l'arrivee
     * paramètre : arc a ajouter
     */

    public void ajouterArc(Arc arc) {
        if (arc == null) { //vérifie que l'arc pas null
            throw new IllegalArgumentException("Impossible d'ajouter un arc null.");
        }
        String idDep = arc.getDepart().getIdentifiant();//récupère l'id du point de départ de l'arc
        String idArr = arc.getArrivee().getIdentifiant();//récupère l'id du point d'arrivee de l'arc
        sortants.computeIfAbsent(idDep, k -> new ArrayList<>()).add(arc);//ajoute l'arc à la liste des arcs sortants du point de départ
        entrants.computeIfAbsent(idArr, k -> new ArrayList<>()).add(arc);//ajoute l'arc à la liste des arcs entrants du point d'arrivee
        //s'assure que chaque extremite possede ses entrees dans les deux tables
        sortants.computeIfAbsent(idArr, k -> new ArrayList<>());
        entrants.computeIfAbsent(idDep, k -> new ArrayList<>());
    }

    /**
     * Méthoque qui retourne les arcs qui partent du point donné (utilisé par Dijkstra, BFS, DFS)
     * paramètre : point de depart
     * retourne : liste non modifiable des arcs sortants
     */

    public List<Arc> arcsSortants(PointDomaine point) {
        if (point == null) { //vérifie que le point n'est pas null
            return Collections.emptyList();
        }
        List<Arc> liste = sortants.get(point.getIdentifiant()); //recupere la liste des arcs sortants associés à l'identifiant du point
        return liste == null ? Collections.emptyList() : Collections.unmodifiableList(liste); //retourne une liste vide si aucune liste n'existe, sinon retourne une liste non modifiable
    }

    /**
     * Méthode qui retourne les arcs qui arrivent au point donné (utilise pour l'exploration transposee en amont)
     * paramètre : point d'arrivee
     * retourne : liste non modifiable des arcs entrants
     */

    //même principe que la méthode précédente, mais pour récupérer les arcs entrants du point
    public List<Arc> arcsEntrants(PointDomaine point) {
        if (point == null) {
            return Collections.emptyList();
        }
        List<Arc> liste = entrants.get(point.getIdentifiant());
        return liste == null ? Collections.emptyList() : Collections.unmodifiableList(liste);
    }
}
