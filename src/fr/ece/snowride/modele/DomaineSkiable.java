package fr.ece.snowride.modele; //déclaration package

//on importe les exceptions
import fr.ece.snowride.exception.ArcInconnuException;
import fr.ece.snowride.exception.PointInconnuException;

//on importe les collections
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe racine du modele representant une station de ski complete.
 * Conserve les points (HashMap), les arcs (LinkedHashMap) et le graphe d'adjacence.
 */

public class DomaineSkiable {
    //attributs
    private final String nom;
    private final HashMap<String, PointDomaine> points;//associe chaque identifiant à son point du domaine correspondant
    private final LinkedHashMap<String, Arc> arcs;//associe chaque identifiant à son arc correspondant (en conservant l'ordre d'insertion)
    private final Graphe graphe;//graphe qui représente connexions entre points du domaine skiable
    private PointDomaine source;//source du graphe
    private final List<String> avertissements;//liste des avertissements générés lors du chargement du domaine

    //constructeur
    public DomaineSkiable(String nom) {
        this.nom = (nom == null || nom.trim().isEmpty()) ? "Domaine sans nom" : nom.trim();
        this.points = new HashMap<>();
        this.arcs = new LinkedHashMap<>();
        this.graphe = new Graphe();
        this.avertissements = new ArrayList<>();
    }

    //getters
    public String getNom() {
        return nom;
    }

    public Map<String, PointDomaine> getPoints() {
        return Collections.unmodifiableMap(points);
    }

    public Map<String, Arc> getArcs() {
        return Collections.unmodifiableMap(arcs);
    }

    public Graphe getGraphe() {
        return graphe;
    }

    public PointDomaine getSource() {
        return source;
    }

    public List<String> getAvertissements() {
        return Collections.unmodifiableList(avertissements);
    }

    //méthode qui ajoute un avertissement à la liste des avertissements du domaine skiable
    public void ajouterAvertissement(String avertissement) {
        if (avertissement != null && !avertissement.trim().isEmpty()) {
            avertissements.add(avertissement.trim());
        }
    }

    /**
     * Méthoque qui ajoute un point au domaine skiable
     * parametre : point a ajouter
     */

    public void ajouterPoint(PointDomaine point) {
        if (point == null) { //si point null --> exception lancée
            throw new IllegalArgumentException("Point null");
        }
        if (points.containsKey(point.getIdentifiant())) { //vérifie qu'il n'y a pas de doublons d'identifiants des points
            throw new IllegalArgumentException("Identifiant de point en double : " + point.getIdentifiant());
        }
        points.put(point.getIdentifiant(), point);//ajoute le point dans la HashMap
        graphe.initialiserPoint(point);//on initialise ce point
        if (point.isSource()) { //vérifie si le point ajouté est la source du graphe
            if (this.source != null) {
                throw new IllegalArgumentException("Plusieurs points sources definis : " +
                        this.source.getIdentifiant() + " et " + point.getIdentifiant());
            }
            this.source = point; //si aucune source n'existait, on ajoute ce point comme source
        }
    }

    /**
     * Méthode qui ajoute un arc (piste ou remontee) au domaine et au graphe
     * parametre : arc a ajouter
     */

    public void ajouterArc(Arc arc) {
        if (arc == null) { //si arc null --> exception lancée
            throw new IllegalArgumentException("Arc null");
        }
        if (arcs.containsKey(arc.getIdentifiant())) { //vérifie qu'il n'y a pas de doublons d'identifiants des arcs
            throw new IllegalArgumentException("Identifiant d'arc en double : " + arc.getIdentifiant());
        }
        arcs.put(arc.getIdentifiant(), arc); //ajoute l'arc dans la HashMap des arcs du domaine
        graphe.ajouterArc(arc); //ajoute l'arc dans le graphe
    }

    public PointDomaine getPoint(String identifiant) throws PointInconnuException {
        PointDomaine p = points.get(identifiant); //recherche le point correspondant à l'identifiant dans la HashMap
        if (p == null) { //si aucun point ne correspond --> lance une exception
            throw new PointInconnuException(identifiant);
        }
        return p;//retourne le point recherché
    }

    public Arc getArc(String identifiant) throws ArcInconnuException {
        Arc a = arcs.get(identifiant); //recherche l'arc correspondant à l'identifiant dans la HashMap
        if (a == null) { //si aucun arc ne correspond --> lance une exception
            throw new ArcInconnuException(identifiant);
        }
        return a;//retourne l'arc recherché
    }

    /** Méthode qui retourne la liste de toutes les pistes du domaine (ouvertes et fermees)
     */

    public List<Piste> getPistes() {
        List<Piste> pistes = new ArrayList<>();//crée une liste vide pour stocker les pistes
        for (Arc arc : arcs.values()) {//boucle qui parcourt tous les arcs du domaine
            if (arc instanceof Piste) {//verifie si l'arc est une piste
                pistes.add((Piste) arc);//convertit l'arc en Piste et l'ajoute à la liste
            }
        }
        return pistes;//retourne la liste de toutes les pistes trouvees
    }

    /** Méthode qui retourne la liste des pistes actuellement ouvertes
     */

    public List<Piste> getPistesOuvertes() {
        List<Piste> pistes = new ArrayList<>(); //crée une liste vide pour stocker les pistes ouvertes
        for (Arc arc : arcs.values()) {//boucle qui parcourt tous les arcs du domaine
            if (arc instanceof Piste && arc.estOuvert()) {//vérifie que l'arc est une piste ET qu'elle est ouverte
                pistes.add((Piste) arc);//convertit l'arc en Piste et l'ajoute à la liste
            }
        }
        return pistes;//retourne la liste de toutes les pistes ouvertes
    }

    /** Méthode qui retourne la liste de toutes les remontees mecaniques du domaine
     */
    public List<RemonteeMecanique> getRemontees() {
        List<RemonteeMecanique> remontees = new ArrayList<>(); //on crée une liste vide pour mettre les remontées mécaniques
        for (Arc arc : arcs.values()) {//boucle qui parcourt chaque arc du domaine
            if (arc instanceof RemonteeMecanique) {//verifie si l'arc actuel est une remontée mécanique
                remontees.add((RemonteeMecanique) arc);//convertit l'arc en RemonteeMecanique pour pouvoir l'ajouter à la liste
            }
        }
        return remontees;//retourne la liste avec toutes les remontées mécaniques trouvees
    }

    /** Méthode qui retourne la liste des remontees actuellement ouvertes
     */

    public List<RemonteeMecanique> getRemonteesOuvertes() {
        List<RemonteeMecanique> remontees = new ArrayList<>();//on crée une liste vide pour mettre les remontées mécaniques ouvertes
        for (Arc arc : arcs.values()) {//boucle qui parcourt chaque arc du domaine
            if (arc instanceof RemonteeMecanique && arc.estOuvert()) {//verifie que l'arc est une remontée mécanique ET qu'elle est ouverte
                remontees.add((RemonteeMecanique) arc);//convertit l'arc en RemonteeMecanique et l'ajoute à la liste
            }
        }
        return remontees;//retourne la liste des remontées mécaniques ouvertes
    }

    /**
     * Méthode qui retourne les points directement atteignables en un arc depuis le point donné
     * parametre : point de depart
     * retourne : la liste des successeurs directs
     */

    public List<PointDomaine> successeurs(PointDomaine point) {
        List<PointDomaine> res = new ArrayList<>();//création d'une liste vide pour contenir les points successeurs
        for (Arc arc : graphe.arcsSortants(point)) {//boucle qui parcourt chaque arc qui part du point donné
            if (!res.contains(arc.getArrivee())) {//verifie que le point d'arrivée de l'arc n'est pas déjà dans la liste
                res.add(arc.getArrivee());//ajoute le point d'arrivee à la liste des successeurs
            }
        }
        return res;//retourne la liste des points accessibles depuis le point de départ
    }

    /**
     * Méthode qui ferme un arc en memoire (sans modifier le fichier CSV source).
     * parametre : identifiant de la piste ou remontee
     * lance ArcInconnuException si l'arc n'existe pas
     */

    public void fermerArc(String idArc) throws ArcInconnuException {
        //recherche l'arc qui correspond à l'id donne
        //si aucun arc correspondant, lance une exception "ArcInconnuException"
        Arc arc = getArc(idArc);

        //modifie l'état de l'arc pour le mettre à FERME
        arc.setEtat(EtatArc.FERME);
    }

    /**
     * Méthoque qui ouvre un arc en memoire (sans modifier le fichier CSV source).
     * parametre : identifiant de la piste ou remontee
     * lance ArcInconnuException si l'arc n'existe pas
     */

    public void ouvrirArc(String idArc) throws ArcInconnuException {
        //recherche l'arc qui correspond à l'id donne
        //si aucun arc correspondant, lance une exception "ArcInconnuException"
        Arc arc = getArc(idArc);

        //modifie l'état de l'arc pour le mettre à OUVERT
        arc.setEtat(EtatArc.OUVERT);
    }

    /**
     * Méthoque qui lance l'analyse des capacites des remontees mecaniques
     * retourne : la liste des indicateurs produits
     */

    public List<IndicateurRemontee> analyserCapacites() {
        AnalyseGoulots analyse = new AnalyseGoulots(); //on crée un objet AnalyseGoulots pour analyser capacités des remontees
        return analyse.analyserCapacites(this);//on lance l'analyse des capacités sur le domaine actuel (this) et on retourne la liste des indicateurs obtenus
    }
}
