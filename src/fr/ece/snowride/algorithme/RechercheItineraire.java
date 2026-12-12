package fr.ece.snowride.algorithme; //déclaration package

//on importe classes du modele
import fr.ece.snowride.modele.Arc;
import fr.ece.snowride.modele.CritereRecherche;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.Itineraire;
import fr.ece.snowride.modele.PointDomaine;
import fr.ece.snowride.modele.RemonteeMecanique;
import fr.ece.snowride.modele.TypeCritere;

//on importe collections de java.util
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * Resolution du probleme 1 : recherche d'itineraire optimal entre deux points (Dijkstra sur graphe oriente pondere)
 * Complexite : O((n + m) log n) avec n = nb sommets et m = nb arcs
 */

public class RechercheItineraire {
    //classe interne qui stocke point du domaine et son cout depuis point depart
    private static class NoeudDijkstra {
        final PointDomaine point; //point du domaine = noeud
        final double cout; //cout du chemin pour aller du pt de depart jusqu'à ce point

        //constructeur
        NoeudDijkstra(PointDomaine point, double cout) {
            this.point = point;
            this.cout = cout;
        }
    }

    /**
     * Méthode qui calcule l'itineraire optimal entre point de depart et point d'arrivee en respectant les criteres du skieur
     * parametres : domaine skiable, point de depart, point d'arrivee, criteres du skieur
     * retourne l'itineraire optimal (null si aucun chemin n'existe)
     */

    public Itineraire trouverPlusCourtChemin(DomaineSkiable domaine,
                                              PointDomaine depart,
                                              PointDomaine arrivee,
                                              CritereRecherche critere) {
        //on verifie que tous les parametres necessaires sont renseignes
        if (domaine == null || depart == null || arrivee == null) {
            return null;
        }
        if (depart.equals(arrivee)) { //si depart = arrivee => pas de chemin à calculer
            return new Itineraire();
        }
        //si aucun critere => on utilise criteres par defaut
        CritereRecherche crit = (critere != null) ? critere : new CritereRecherche();

        //Map qui associe à chaque id de point le cout minimal depuis depart
        Map<String, Double> distances = new HashMap<>();

        //Map qui associe à chaque point l'arc utilise pour y arriver
        //permet de reconstruire chemin final
        Map<String, Arc> arcPrecedent = new HashMap<>();

        //ensemble des points dont le cout min a deja ete déterminé
        Set<String> traites = new HashSet<>();

        //boucle pour initialiser la distance de chaque point a l'infini
        for (String id : domaine.getPoints().keySet()) {
            distances.put(id, Double.POSITIVE_INFINITY);
        }

        //cout pour atteindre point de depart = 0
        distances.put(depart.getIdentifiant(), 0.0);

        //on cree une file de priorite qui classe les points selon leur cout
        //point avec le cout min => traité en premier
        PriorityQueue<NoeudDijkstra> file = new PriorityQueue<>(
                Comparator.comparingDouble(n -> n.cout));
        //on ajoute point de depart dans la file avec cout = 0
        file.add(new NoeudDijkstra(depart, 0.0));

        while (!file.isEmpty()) { //boucle : tant que la file n'est pas vide
            NoeudDijkstra courant = file.poll(); //on recupere le point ayant le cout min
            String idCourant = courant.point.getIdentifiant(); //on recupere son id pour avoir sa distance

            if (traites.contains(idCourant)) { //si point deja traite, on l'ignore
                continue;
            }

            traites.add(idCourant); //on marque point comme traité => cout maintenant definitif

            //si point d'arrivee atteint, on arrête la recherche
            if (courant.point.equals(arrivee)) {
                break;
            }

            //pour chaque arc qui part du point actuel
            for (Arc arc : domaine.getGraphe().arcsSortants(courant.point)) {
                if (!crit.accepte(arc)) { //on verifie si cet arc respecte les contraintes du critere de recherche
                    continue; //si pas le cas, on passe au suivant
                }
                //on recupere point atteint en empruntant l'arc concerné
                PointDomaine voisin = arc.getArrivee();
                //on recupere id de ce point
                String idVoisin = voisin.getIdentifiant();
                if (traites.contains(idVoisin)) { //si voisin a deja ete traite, on l'ignore
                    continue;
                }

                //on calcule poids de l'arc selon critere de recherche
                double poids = calculerPoidsArc(arc, crit);
                //on calcule cout du chemin passant par le point actuel
                //cout = cout pour atteindre point + poids de l'arc
                double nouveauCout = distances.get(idCourant) + poids;

                //on verifie si ce nouveau chemin est meilleur que le chemin connu actuellement
                if (nouveauCout < distances.getOrDefault(idVoisin, Double.POSITIVE_INFINITY)) {
                    //si nouveau chemin plus court, mise à jour du cout
                    distances.put(idVoisin, nouveauCout);
                    //on memorise l'arc utilise pour atteindre le voisin
                    //utile pour reconstruire itineraire final
                    arcPrecedent.put(idVoisin, arc);
                    //ajout du voisin dans la file avec nouveau cout
                    file.add(new NoeudDijkstra(voisin, nouveauCout));
                }
            }
        }

        //si aucun arc precedent n'a été enregistré pour l'arrivée,
        // cela signifie qu'aucun chemin n'a été trouvé
        if (!arcPrecedent.containsKey(arrivee.getIdentifiant())) {
            return null;
        }

        //liste avec les arcs qui constituent l'itineraire final
        List<Arc> chemin = new ArrayList<>();
        //on commence la reconstruction du chemin a partir du point d'arrivee
        PointDomaine curseur = arrivee;
        while (!curseur.equals(depart)) { //boucle : tant qu'on n'est pas arrive au point de depart
            //on recupere arc qui a permis d'atteindre point actuel
            Arc arc = arcPrecedent.get(curseur.getIdentifiant());
            if (arc == null) {//si aucun arc trouve, impossible de reconstruire chemin
                return null;
            }
            chemin.add(arc);//ajout de l'arc trouve à la liste
            curseur = arc.getDepart();//on revient au point precedent en recuperant depart de l'arc
        }
        //on inverse la liste pour avoir chemin dans le bon sens
        Collections.reverse(chemin);
        //on cree l'itineraire à partir de la liste d'arcs
        Itineraire resultat = new Itineraire(chemin);

        //on verifie que duree totale de l'itinéraire ne depasse pas durée max donnee par skieur dans les criteres
        if (crit.getDureeMax() < Double.POSITIVE_INFINITY && resultat.dureeTotale() > crit.getDureeMax()) {
            return null;
        }
        return resultat;//retourne l'itineraire final trouve
    }

    /**
     * Méthode qui calcule le poids d'un arc selon le critere retenu (DUREE, LONGUEUR ou MULTICRITERE)
     */

    private double calculerPoidsArc(Arc arc, CritereRecherche crit) {
        TypeCritere type = crit.getCritere(); //on recupere le critere de recherche selectionne
        if (type == TypeCritere.LONGUEUR) { //si critere = longueur => le poids correspond à la longueur de l'arc
            return arc.getLongueur();
        }
        if (type == TypeCritere.MULTICRITERE) { //si critere = multicritere, on combine parametres
            //on recupère duree de parcours de l'arc
            double normDuree = arc.duree();

            //on normalise la longueur en la divisant par 300
            //permet de la rendre comparable à la durée exprimée en minutes
            //=> 300 mètres correspondent approximativement à 1 minute
            double normLongueur = arc.getLongueur() / 300.0;

            //on initialise la penalite liée à saturation des remontees mecaniques
            double penaliteSaturation = 0.0;

            //on applique éventuellement une pénalité si le skieur souhaite éviter remontées ayant faible capacité horaire
            if (crit.isEviterSaturees() && arc instanceof RemonteeMecanique) {
                int cap = ((RemonteeMecanique) arc).getCapaciteHoraire(); //on convertit l'arc en RemonteeMecanique pour accéder à sa capacité horaire
                if (cap < 1500) {//si capacite inf à 1500 skieurs/h
                    penaliteSaturation = (1500.0 - cap) / 300.0;//calcul de penalite proportionnelle à l'écart avec ce seuil
                }
            }

            //on calcule poids final : poids duree + poids de la longueur + penalité éventuelle
            return crit.getPoidsDuree() * normDuree
                    + crit.getPoidsLongueur() * normLongueur
                    + penaliteSaturation;
        }
        //sinon, par defaut on utilise duree comme poids de l'arc
        return arc.duree();
    }
}
