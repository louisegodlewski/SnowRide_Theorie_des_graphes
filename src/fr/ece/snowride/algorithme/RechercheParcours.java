package fr.ece.snowride.algorithme;

// importation des classes du modele
import fr.ece.snowride.modele.Arc;
import fr.ece.snowride.modele.CritereRecherche;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.Itineraire;
import fr.ece.snowride.modele.Piste;
import fr.ece.snowride.modele.PointDomaine;

// importation des collections java.util
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 Classe qui recherche un parcours de glisse (balade) avec le DFS
 Il respecte les criteres de l'usager (duree max, niveau max et nbre min de descentes)
 */
public class RechercheParcours {
    private static final int MAX_RESULTATS = 50; // limite : 50 parcours max
    private static final int MAX_PROFONDEUR = 20; // limite : 20 arcs max

    /** Methode qui prepare la recherche du parcours de glisse puis lance le DFS :
     * parametre domaine : domaine skiable
     * parametre depart :point de depart (et aussi d'arrivee si on veut revenir au depart)
     * parametre critere : criteres de l'usager
     * retourne : liste des parcours valides (vide si aucun)
     */
    public List<Itineraire> rechercherParcours(DomaineSkiable domaine, PointDomaine depart, CritereRecherche critere) {
        List<Itineraire> resultats = new ArrayList<>();
        if (domaine == null || depart == null) {
            return resultats;
        }
        // Si aucun critere on utilise criteres par defaut
        CritereRecherche crit;
        if (critere != null) {
            crit = critere;
        } else {
            crit = new CritereRecherche();
        }

        List<Arc> cheminCourant = new ArrayList<>();
        Set<String> arcsUtilises = new HashSet<>();

        // On part du depart avec une duree de 0 et 0 descente
        dfsBorne(domaine, depart, depart, crit, cheminCourant, arcsUtilises, 0.0, 0, resultats);
        return resultats;
    }

    /** Methode  qui explore tous les prolongements possibles du chemin courant
     * Parametre domaine :le domaine skiable
     * Parametre pointDepart :le point de depart de la balade
     * Parametre courant: le point ou l'on se trouve actuellement
     * Parametre crit : les criteres de l'usager
     * Parametre cheminCourant : les arcs pris depuis le depart
     * Parametre arcsUtilises : les identifiants des arcs deja pris
     * Parametre dureeCumulee :la duree du chemin courant, en minutes
     * Parametre nbDescentes : le nombre de pistes deja prises
     * Parametre resultats : la liste ou l'on range les parcours valides
     */
    private void dfsBorne(DomaineSkiable domaine, PointDomaine pointDepart, PointDomaine courant, CritereRecherche crit, List<Arc> cheminCourant, Set<String> arcsUtilises, double dureeCumulee, int nbDescentes, List<Itineraire> resultats) {
        if (resultats.size() >= MAX_RESULTATS) {
            return;
        }

        if (!cheminCourant.isEmpty() && nbDescentes >= crit.getNbreDescentesSouhaite()) {
            boolean conditionArrivee = !crit.isRetourAuDepart() || courant.equals(pointDepart);
            if (conditionArrivee) {
                resultats.add(new Itineraire(cheminCourant));
                //Sans retour au depart on ne s'arrete pas : on continue pour trouver des parcours plus longs
                if (crit.isRetourAuDepart()) {
                    return;
                }
            }
        }

        if (cheminCourant.size() >= MAX_PROFONDEUR) {
            return;
        }

        // Exploration des successeurs
        for (Arc arc : domaine.getGraphe().arcsSortants(courant)) {
            // on saute les arcs interdits (ferme, niveau trop difficile...)
            if (!crit.accepte(arc)) {
                continue;
            }
            // On ne prend jamais deux fois le meme arc
            if (arcsUtilises.contains(arc.getIdentifiant())) {
                continue;
            }
            double nouvelleDuree = dureeCumulee + arc.duree();
            if (nouvelleDuree > crit.getDureeMax()) {
                continue;
            }
            //ici la descente est une piste pas une remontee
            int nouvellesDescentes = nbDescentes;
            if (arc instanceof Piste) {
                nouvellesDescentes = nbDescentes + 1;
            }

            arcsUtilises.add(arc.getIdentifiant());
            cheminCourant.add(arc);

            // On continue depuis le point d'arrivee de l'arc
            dfsBorne(domaine, pointDepart, arc.getArrivee(), crit, cheminCourant, arcsUtilises, nouvelleDuree, nouvellesDescentes, resultats);
            // Retour arriere : on annule l'essai pour pouvoir tester l'arc suivant
            cheminCourant.remove(cheminCourant.size() - 1);
            arcsUtilises.remove(arc.getIdentifiant());
        }
    }
}
