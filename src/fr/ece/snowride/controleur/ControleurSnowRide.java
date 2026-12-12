package fr.ece.snowride.controleur;

// importation des algorithmes que le controleur appelle
import fr.ece.snowride.algorithme.AnalyseAccessibilite;
import fr.ece.snowride.algorithme.RechercheItineraire;
import fr.ece.snowride.algorithme.RechercheParcours;

// importation des exceptions
import fr.ece.snowride.exception.ArcInconnuException;
import fr.ece.snowride.exception.ChargementDomaineException;
import fr.ece.snowride.exception.PointInconnuException;

// importation du chargeur de fichiers
import fr.ece.snowride.io.ChargeurDomaineCSV;

// importation des classes du modele
import fr.ece.snowride.modele.AnalyseGoulots;
import fr.ece.snowride.modele.CritereRecherche;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.IndicateurRemontee;
import fr.ece.snowride.modele.Itineraire;
import fr.ece.snowride.modele.PointDomaine;
import fr.ece.snowride.modele.RemonteeMecanique;

// importation des classes pour les fichiers
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// importation des collections java.util
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Classe qui est le controleur MVC : elle fait le lien entre le modele metier
 * (DomaineSkiable et algorithmes) et la vue console (ou toute autre interface graphique).
 * La vue lui envoie les demandes de l'usager ou du gestionnaire, le controleur appelle
 * les bons algorithmes et renvoie les resultats a la vue. Il n'affiche rien lui-meme.
 */
public class ControleurSnowRide {

    // Attributs 
    private final Path dossierRacineDonnees; // dossier qui contient tous les domaines
    private final ChargeurDomaineCSV chargeur; //objet qui lit les fichiers CSV
    private final RechercheItineraire rechercheItineraire; //algorithme du PCC (Dijkstra)
    private final RechercheParcours rechercheParcours;
    private final AnalyseAccessibilite analyseAccessibilite;
    private final AnalyseGoulots analyseGoulots;
    private DomaineSkiable domaineActif;//domaine actuellement charge (null tant qu'aucun domaine n'est charge)

    //Constructeur : cree le controleur et les objets dont il se sert
    public ControleurSnowRide(Path dossierRacineDonnees) {
        this.dossierRacineDonnees = dossierRacineDonnees;
        this.chargeur = new ChargeurDomaineCSV();
        this.rechercheItineraire = new RechercheItineraire();
        this.rechercheParcours = new RechercheParcours();
        this.analyseAccessibilite = new AnalyseAccessibilite();
        this.analyseGoulots = new AnalyseGoulots();
    }

    // ----- Choix et chargement du domaine -----

    /**
     * Methode qui liste les domaines skiables disponibles, c'est-a-dire les sous-dossiers
     * du dossier de donnees. Les dossiers dont le nom commence par "erreurs"
     * (jeux de donnees volontairement faux, utilises pour les tests) sont ignores.
     * retourne : liste des noms de dossiers (vide si le dossier est absent/illisible)
     */
    public List<String> listerDomainesDisponibles() {
        List<String> noms = new ArrayList<>();
        // si le dossier de donnees n'existe pas, on renvoie une liste vide
        if (dossierRacineDonnees == null || !Files.isDirectory(dossierRacineDonnees)) {
            return noms;
        }
        try (var stream = Files.list(dossierRacineDonnees)) { // on liste le contenu du dossier ; try (...) ferme automatiquement la lecture a la fin
            stream.filter(Files::isDirectory).filter(p -> !p.getFileName().toString().startsWith("erreurs")).sorted().forEach(p -> noms.add(p.getFileName().toString()));
        } catch (IOException ignored) {
            return Collections.emptyList();   // probleme de lecture : on renvoie une liste vide
        }
        return noms;
    }

    /**
     * Methode qui charge un domaine skiable a partir du nom de son dossier et le rend actif
     * parametre nomDossier : nom du dossier sous le dossier de donnees
     * retourne : le domaine charge
     * exception ChargementDomaineException : en cas d'erreur de chargement ou de validation des fichiers
     */
    public DomaineSkiable chargerDomaine(String nomDossier) throws ChargementDomaineException {
        Path chemin = dossierRacineDonnees.resolve(nomDossier);   // chemin complet du dossier du domaine
        this.domaineActif = chargeur.charger(chemin);  // lecture des fichiers CSV
        return this.domaineActif;
    }

     // getter
    public DomaineSkiable getDomaineActif() {
        return domaineActif;
    }

    //setter
    public void setDomaineActif(DomaineSkiable domaine) {
        this.domaineActif = domaine;
    }

    // Cas d'utilisation du gestionnaire : etat des arcs

    /**
     * Methode qui ferme une piste ou une remontee puis recalcule l'accessibilite du domaine par BFS.
     * parametre idArc : identifiant de l'arc a fermer
     * retourne : resultat de l'analyse d'accessibilite apres la fermeture
     * exception ArcInconnuException : si l'identifiant n'existe pas
     */
    public AnalyseAccessibilite.ResultatAccessibilite fermerArc(String idArc) throws ArcInconnuException {
        verifierDomaineCharge();  // on verifie qu'un domaine est charge
        domaineActif.fermerArc(idArc); // on ferme l'arc
        return analyseAccessibilite.analyserDepuisSource(domaineActif);  // on recalcule les points atteignables
    }

    /**
     * Methode qui ouvre une piste ou une remontee puis recalcule l'accessibilite du domaine par BFS.
     * parametre idArc : identifiant de l'arc a ouvrir
     * retourne : resultat de l'analyse d'accessibilite apres la reouverture
     * exception ArcInconnuException : si l'identifiant n'existe pas
     */
    public AnalyseAccessibilite.ResultatAccessibilite ouvrirArc(String idArc) throws ArcInconnuException {
        verifierDomaineCharge();
        domaineActif.ouvrirArc(idArc);// on ouvre l'arc
        return analyseAccessibilite.analyserDepuisSource(domaineActif);
    }

    /**
     * Methode qui modifie la capacite horaire d'une remontee mecanique 
     * parametre idRemontee : identifiant de la remontee
     * parametre nouvelleCapacite : nouvelle capacite en skieurs par heure
     * exception ArcInconnuException : si l'identifiant n'existe pas
     */
    public void modifierCapaciteRemontee(String idRemontee, int nouvelleCapacite) throws ArcInconnuException {
        verifierDomaineCharge();
        var arc = domaineActif.getArc(idRemontee);   // on recupere l'arc (var : Java devine le type)
        // si l'arc n'est pas une remontee (c'est une piste), on refuse
        if (!(arc instanceof RemonteeMecanique)) {
            throw new IllegalArgumentException(idRemontee + " n'est pas une remontee mecanique.");
        }
        // conversion (cast) en remontee, puis on change sa capacite
        ((RemonteeMecanique) arc).setCapaciteHoraire(nouvelleCapacite);
    }

    //Cas d'utilisation de l'usager : recherches 

    /**
     * Methode qui recherche un itineraire optimal entre deux pts avec Dijkstra.
     * parametre idDepart : identifiant du point de depart
     * parametre idArrivee : identifiant du point d'arrivee
     * parametre critere : preferences de l'usager
     * retourne : l'itineraire trouve (null s'il n'y en a pas)
     * exception PointInconnuException : si un des deux points n'existe pas
     */
    public Itineraire rechercherItineraire(String idDepart, String idArrivee, CritereRecherche critere)
            throws PointInconnuException {
        verifierDomaineCharge();
        PointDomaine dep = domaineActif.getPoint(idDepart);   // pt de depart
        PointDomaine arr = domaineActif.getPoint(idArrivee);  // pt d'arrivee
        return rechercheItineraire.trouverPlusCourtChemin(domaineActif, dep, arr, critere);
    }

    /**
     * Methode qui recherche des parcours de glisse (balade ou boucle) avec le DFS borne.
     * parametre idDepart : identifiant du point de depart
     * parametre critere : preferences de l'usager (niveau, duree max, nombre de descentes...)
     * retourne : liste des parcours trouves (vide s'il n'y en a pas)
     * exception PointInconnuException : si le point n'existe pas
     */
    public List<Itineraire> rechercherParcours(String idDepart, CritereRecherche critere)
            throws PointInconnuException {
        verifierDomaineCharge();
        PointDomaine dep = domaineActif.getPoint(idDepart);
        return rechercheParcours.rechercherParcours(domaineActif, dep, critere);
    }

    /**
     * Methode qui analyse l'accessibilite actuelle depuis la source, ou depuis un point donne.
     * parametre idPointReference : identifiant du point de reference (null ou vide : on part de la source)
     * retourne : resultat avec les points atteignables et inaccessibles
     * exception PointInconnuException : si le point n'existe pas
     */
    public AnalyseAccessibilite.ResultatAccessibilite analyserAccessibilite(String idPointReference)
            throws PointInconnuException {
        verifierDomaineCharge();
        PointDomaine ref;
        if (idPointReference == null || idPointReference.isEmpty()) {
            ref = domaineActif.getSource(); // aucun point donne : on part de la source
        } else {
            ref = domaineActif.getPoint(idPointReference);  // sinon on part du point demande
        }
        return analyseAccessibilite.analyserDepuis(domaineActif, ref);
    }

    // goulots d'etranglement

    /**
     * Methode : analyse la capacite horaire des remontees et identifie les goulots d'etranglement.
     * parametre itineraires : liste d'itineraires a prendre en compte (null : analyse automatique)
     * parametre fluxPersonnalises : flux impose par remontee, en skieurs par heure (null : flux estime)
     * retourne : liste des indicateurs, classes de la remontee la plus saturee a la moins saturee
     */
    public List<IndicateurRemontee> analyserGoulots(List<Itineraire> itineraires, Map<String, Integer> fluxPersonnalises) {
        verifierDomaineCharge();
        // aucune donnee fournie : analyse automatique de tout le domaine
        if (itineraires == null && fluxPersonnalises == null) {
            return analyseGoulots.classerRemontees(domaineActif.analyserCapacites());
        }
        // si aucune liste d'itineraires n'est donnee, on utilise une liste vide
        List<Itineraire> listeItineraires;
        if (itineraires != null) {
            listeItineraires = itineraires;
        } else {
            listeItineraires = Collections.emptyList();
        }
        List<IndicateurRemontee> res = analyseGoulots.analyserCapacites(domaineActif, listeItineraires, fluxPersonnalises);
        return analyseGoulots.classerRemontees(res);   // tri du plus sature au moins sature
    }

    /**
     * Methode : verifie qu'un domaine est charge avant toute operation.
     * Si ce n'est pas le cas, elle arrete l'operation avec un message d'erreur.
     */
    private void verifierDomaineCharge() {
        if (domaineActif == null) {
            throw new IllegalStateException("Aucun domaine skiable n'est actuellement charge.");
        }
    }
}
