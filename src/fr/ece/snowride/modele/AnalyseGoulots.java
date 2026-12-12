package fr.ece.snowride.modele;

// importation de l'algorithme du PCC (Dijkstra)
import fr.ece.snowride.algorithme.RechercheItineraire;

// importation des collections et outils java.util
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe qui analyse les capacites des remontees mecaniques afin d'identifier les goulots d'etranglement
 * Pour chaque remontee, elle estime le flux de skieurs, calcule le taux d'utilisation et construit un IndicateurRemontee
 */
public class AnalyseGoulots {

    //Attribut : flux estime (skieurs /h) pour chaque itineraire qui utilise une remontee
    private static final int FLUX_PAR_ITINERAIRE_DEFAUT = 400;

    /**
     * Methode qui analyse automatiquement toutes les remontees du domaine.
     * Cree un itineraire (PCC) depuis la source vers chaque autre point, puis analyse les capacites a partir de ces itineraires.
     * parametre domaine : domaine skiable a analyser
     * retourne : liste des indicateurs de remontee, un par remontee
     */
    public List<IndicateurRemontee> analyserCapacites(DomaineSkiable domaine) {
        List<Itineraire> itineraires = new ArrayList<>(); // les itineraires generes
        PointDomaine source = domaine.getSource(); // point de depart de la station
        if (source != null) {
            RechercheItineraire recherche = new RechercheItineraire(); // algorithme du PCC
            CritereRecherche critere = new CritereRecherche(); // criteres par defaut
            // on parcourt tous les points du domaine
            for (PointDomaine destination : domaine.getPoints().values()) {
                if (!destination.equals(source)) {  // on saute la source elle-meme
                    Itineraire it = recherche.trouverPlusCourtChemin(domaine, source, destination, critere);
                    // on garde l'itineraire seulement s'il existe et n'est pas vide
                    if (it != null && !it.estVide()) {
                        itineraires.add(it);
                    }
                }
            }
        }
        // on appelle la 2e methode avec ces itineraires et sans flux impose
        return analyserCapacites(domaine, itineraires, new HashMap<>());
    }

    /**
     * Methode qui analyse les capacites a partir d'un ensemble donne d'itineraires et de flux horaires estimes.
     * Pour chaque remontee : on compte les itineraires qui l'utilisent, on determine son flux
     * (celui impose s'il existe, sinon 400 skieurs par itineraire), puis on calcule son taux.
     * parametre : domaine skiable
     * parametre : liste d'itineraires enregistres ou simules
     * parametre fluxParId : dictionnaire facultatif qui associe l'identifiant d'une remontee a un flux (skieurs par heure)
     * retourne : liste des indicateurs calcules
     */
    public List<IndicateurRemontee> analyserCapacites(DomaineSkiable domaine, List<Itineraire> itineraires, Map<String, Integer> fluxParId) {
        List<IndicateurRemontee> indicateurs = new ArrayList<>();
        // on traite chaque remontee du domaine
        for (RemonteeMecanique r : domaine.getRemontees()) {
            int nbIt = compterItinerairesUtilisant(r, itineraires);   // nombre d'itineraires qui passent par r
            int flux;
            if (fluxParId != null && fluxParId.containsKey(r.getIdentifiant())) {
                flux = fluxParId.get(r.getIdentifiant());              // flux donne pour cette remontee
            } else {
                flux = nbIt * FLUX_PAR_ITINERAIRE_DEFAUT;              // sinon : 400 skieurs par itineraire
            }
            double taux = calculerTauxUtilisation(r, flux);            // taux d'utilisation en %
            indicateurs.add(new IndicateurRemontee(r, nbIt, flux, taux));
        }
        return indicateurs;
    }

    /**
     * Methode qui compte le nombre d'itineraires qui empruntent une remontee mecanique precise.
     * parametre remontee : remontee cible
     * parametre itineraires : liste d'itineraires a inspecter
     * retourne : nombre d'itineraires qui contiennent cette remontee
     */
    public int compterItinerairesUtilisant(RemonteeMecanique remontee, List<Itineraire> itineraires) {
        // si une des deux valeurs est absente, on ne peut rien compter
        if (remontee == null || itineraires == null) {
            return 0;
        }
        int count = 0;
        for (Itineraire it : itineraires) {
            // on regarde si la liste des remontees de cet itineraire contient la remontee cherchee
            if (it.getRemontees().contains(remontee)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Methode qui classe les remontees par taux d'utilisation decroissant, puis par capacite horaire croissante en cas d'egalite.
     * On trie une copie : la liste donnee n'est pas modifiee.
     * parametre indicateurs : liste d'indicateurs
     * retourne : nouvelle liste triee
     */
    public List<IndicateurRemontee> classerRemontees(List<IndicateurRemontee> indicateurs) {
        List<IndicateurRemontee> copie = new ArrayList<>(indicateurs);   // copie de la liste
        // 1er critere : taux d'utilisation, du plus grand au plus petit (reversed)
        // 2e critere : capacite horaire, de la plus petite a la plus grande
        copie.sort(Comparator.comparingDouble(IndicateurRemontee::getTauxUtilisation).reversed().thenComparingInt(IndicateurRemontee::getCapaciteHoraire));
        return copie;
    }

    /**
     * Methode qui identifie les remontees qui risquent de constituer des goulots d'etranglement,c-a-d celles dont le taux d'utilisation depasse le seuil.
     * parametre indicateurs : liste des indicateurs
     * retourne : liste des goulots, triee de la remontee la plus saturee a la moins saturee
     */
    public List<IndicateurRemontee> identifierGoulots(List<IndicateurRemontee> indicateurs) {
        List<IndicateurRemontee> goulots = new ArrayList<>();
        for (IndicateurRemontee ind : indicateurs) {
            if (ind.estGoulot()) {   // taux >= au seuil
                goulots.add(ind);
            }
        }
        return classerRemontees(goulots);   // on trie les goulots du plus critique au moins critique
    }

    /**
     * Methode qui calcule le taux d'utilisation d'une remontee en % :
     * taux d'utilisation = (fluxSkieurs / capaciteHoraire) * 100
     * parametre : remontee
     * parametre fluxSkieurs : flux horaire estime en skieurs par heure
     * retourne : taux d'utilisation en %
     */
    public double calculerTauxUtilisation(RemonteeMecanique remontee, int fluxSkieurs) {
        // remontee absente ou capacite nulle : pas de division par 0 alors
        if (remontee == null || remontee.getCapaciteHoraire() <= 0) {
            return 0.0;
        }
        // Math.max(0, ...) : un flux negatif est ramene a 0 ; (double) : division avec decimales
        double taux = ((double) Math.max(0, fluxSkieurs) / remontee.getCapaciteHoraire()) * 100.0;
        return Math.round(taux * 100.0) / 100.0;   // arrondi a 2 decimales
    }
}
