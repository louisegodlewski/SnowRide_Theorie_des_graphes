package fr.ece.snowride.algorithme;

// importation des classes arc, domaineskiable, pointdomaine
import fr.ece.snowride.modele.Arc;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.PointDomaine;

// importation des collections java.util
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/**
 * accessibilite du domaine : BFS (pb 3: points atteignables/inaccessibles si fermeture arc)
 */
public class AnalyseAccessibilite {
    /**
     * Classe qui regroupe pt de départ, pts accessibles ou non
     */
    public static class ResultatAccessibilite {
        private final PointDomaine pointDepart; //point départ de type PointDomaine
        private final List<PointDomaine> pointsAtteignables; // liste des point atteignables
        private final List<PointDomaine> pointsInaccessibles; // liste des points inaccessibles

        public ResultatAccessibilite(PointDomaine pointDepart,
                                     List<PointDomaine> pointsAtteignables,
                                     List<PointDomaine> pointsInaccessibles) { //constructeur
            this.pointDepart = pointDepart;
            this.pointsAtteignables = Collections.unmodifiableList(pointsAtteignables); //UnsupportedOperationException si modification
            this.pointsInaccessibles = Collections.unmodifiableList(pointsInaccessibles);
        }

        public PointDomaine getPointDepart() {
            return pointDepart;
        } //lit pt de départ

        public List<PointDomaine> getPointsAtteignables() {
            return pointsAtteignables;
        } //lit pts atteignables

        public List<PointDomaine> getPointsInaccessibles() {
            return pointsInaccessibles;
        } //lit pts innaccessibles
    }

    /**
     * BFS depuis le pt source du domaine pour verifier accessibilité
     * parametres : domaine domaine skiable
     * retourne : resultat listant points atteignables et points inaccessibles
     */
    public ResultatAccessibilite analyserDepuisSource(DomaineSkiable domaine) {
        return analyserDepuis(domaine, domaine.getSource());
    }

    /**
     * BFS depuis un point pour vérifier les arcs qu'on peut atteindre (=arcs sortants/montée)
     * parametres : domaine skiable depart point de reference
     * retourne resultat d'accessibilite
     */
    public ResultatAccessibilite analyserDepuis(DomaineSkiable domaine, PointDomaine depart) {
        if (domaine == null || depart == null) { //si null renvoie resultat vide (eviter erreur)
            return new ResultatAccessibilite(null, Collections.emptyList(), Collections.emptyList());
        }

        Set<String> visites = new HashSet<>(); //hashset(=evite doublons) qui contient les id des pts deja visités
        Queue<PointDomaine> file = new ArrayDeque<>(); // nv file

        visites.add(depart.getIdentifiant()); //pt de départ déjà visité car premier
        file.add(depart); // ajoute pt de départ dans la file

        while (!file.isEmpty()) { // tant que file pas vide
            PointDomaine courant = file.poll(); //defile le pt
            for (Arc arc : domaine.getGraphe().arcsSortants(courant)) { //parcourt arcs du points
                if (!arc.estOuvert()) { // si remontée/piste fermée
                    continue; //passe à l'arc suivant
                }
                PointDomaine voisin = arc.getArrivee(); // pt d'arrivée = voisin
                if (!visites.contains(voisin.getIdentifiant())) { //si voisin pas encore visité
                    visites.add(voisin.getIdentifiant()); // marquer le voisin
                    file.add(voisin); // ajoute à la file (enfile)
                }
            }
        }

        //MAJ des points
        List<PointDomaine> atteignables = new ArrayList<>(); // liste des pts atteignables (tri)
        List<PointDomaine> inaccessibles = new ArrayList<>(); // liste des pts inacccessibles (tri)

        for (PointDomaine p : domaine.getPoints().values()) { // parcourt points
            boolean estAtteignable = visites.contains(p.getIdentifiant()); // pt atteignable si point atteint avec bfs
            p.setAccessible(estAtteignable); //maj de l'étatt du point
            if (estAtteignable) {
                atteignables.add(p); // ajouter à la liste des pts accessibles
            } else {
                inaccessibles.add(p); //ajouter à la liste des pts inaccessibles
            }
        }

        return new ResultatAccessibilite(depart, atteignables, inaccessibles); //resultat pts accessibles ou non
    }

    /**
     * Parcours à l'envers pour trouver si pistes/ remontées fermées (=arcs entrants/descentes)
     * parametres : domaine skiable cible point de retour souhaite (ex: source)
     * retourne : liste des points ne pouvant plus rejoindre cible
     */
    public List<PointDomaine> pointsSansRetourVers(DomaineSkiable domaine, PointDomaine cible) {
        if (domaine == null || cible == null) { //si null retourne liste vide au lieu d'une erreur
            return Collections.emptyList();
        }
        Set<String> peuventRevenir = new HashSet<>(); // pts d'ou on peut aller a la cible (hashset:pas de doublons)
        Queue<PointDomaine> file = new ArrayDeque<>(); //file
        peuventRevenir.add(cible.getIdentifiant()); // on peut rejoindre la cible a partir de la cible
        file.add(cible); // enfile la cible

        while (!file.isEmpty()) { // tant que la file n'est pas vide
            PointDomaine courant = file.poll(); // defile le point
            for (Arc arcEntrant : domaine.getGraphe().arcsEntrants(courant)) { //utilise graphe transposé
                if (!arcEntrant.estOuvert()) { // si arc fermé ignore et passe au suivant
                    continue;
                }
                PointDomaine amont = arcEntrant.getDepart(); //récupere le pt de début de l'arc entrant
                if (!peuventRevenir.contains(amont.getIdentifiant())) { //si pt pas dans la liste peuventRevenir
                    peuventRevenir.add(amont.getIdentifiant()); // ajoute à la liste peuventRevenir (=pts d'ou l'on peut revenir)
                    file.add(amont); // ajoute à la file
                }
            }
        }

        List<PointDomaine> bloques = new ArrayList<>(); // liste des pts bloqués
        for (PointDomaine p : domaine.getPoints().values()) { //parcourt points du domaine
            if (!peuventRevenir.contains(p.getIdentifiant())) {//si le pt est pas dans la liste peuventrevenir
                bloques.add(p); //pt bloqué (on peut pas aller à ce point)
            }
        }
        return bloques;
    }
}
