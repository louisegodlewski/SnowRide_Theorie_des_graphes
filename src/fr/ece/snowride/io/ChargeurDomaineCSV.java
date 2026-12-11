package fr.ece.snowride.io;//déclaration package

//on importe les classes du modèle
import fr.ece.snowride.algorithme.AnalyseAccessibilite;
import fr.ece.snowride.exception.ChargementDomaineException;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.EtatArc;
import fr.ece.snowride.modele.Niveau;
import fr.ece.snowride.modele.Piste;
import fr.ece.snowride.modele.PointDomaine;
import fr.ece.snowride.modele.RemonteeMecanique;
import fr.ece.snowride.modele.Telecabine;
import fr.ece.snowride.modele.Telesiege;
import fr.ece.snowride.modele.Teleski;
import fr.ece.snowride.modele.TypeRemontee;

//on importe des bibliothèques
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/**
 * Charge et valide un domaine skiable depuis un dossier contenant les trois fichiers CSV
 * Distingue les erreurs bloquantes (exception) des avertissements non bloquants
 */

public class ChargeurDomaineCSV {
    //constantes des 3 noms de fichiers
    private static final String FICHIER_POINTS = "points.csv";
    private static final String FICHIER_PISTES = "pistes.csv";
    private static final String FICHIER_REMONTEES = "remontees.csv";

    /**
     * Méthode qyi charge un domaine skiable complet depuis un repertoire
     * parametre : chemin du dossier contenant les 3 fichiers CSV
     * retourne : domaine skiable charge, valide et pret a l'emploi
     * lance ChargementDomaineException en cas d'erreur bloquante
     */

    public DomaineSkiable charger(Path dossier) throws ChargementDomaineException {
        if (dossier == null || !Files.isDirectory(dossier)) { //verifie que chemin du dossier pas null et est bien un répertoire
            throw new ChargementDomaineException(//sinon lève exception "ChargementDomaineException"
                    dossier == null ? "null" : dossier.toString(), 0,
                    "Dossier du domaine skiable introuvable.");
        }

        //recupere les chemins des fichiers csv contenant les infos du domaine
        Path cheminPoints = dossier.resolve(FICHIER_POINTS);
        Path cheminPistes = dossier.resolve(FICHIER_PISTES);
        Path cheminRemontees = dossier.resolve(FICHIER_REMONTEES);

        //verifie que chaque fichier existe bien
        verifierPresenceFichier(cheminPoints, FICHIER_POINTS);
        verifierPresenceFichier(cheminPistes, FICHIER_PISTES);
        verifierPresenceFichier(cheminRemontees, FICHIER_REMONTEES);

        String nomDomaine = dossier.getFileName() != null ? dossier.getFileName().toString() : "Domaine"; //recupere nom du dossier pour l'utiliser comme nom du domaine skiable
        DomaineSkiable domaine = new DomaineSkiable(nomDomaine);//on crée un nouvel objet DomaineSkiable avec nom trouve

        Set<String> idsPoints = new HashSet<>();//on crée un ensemble vide pour stocker les id des points (HashSet ==> pas de doublons)
        Set<String> idsArcs = new HashSet<>();//pareil pour les id des arcs

        chargerPoints(cheminPoints, domaine, idsPoints);//charge les points depuis le fichier CSV dans le domaine skiable
        if (domaine.getSource() == null) { //si il n'y a pas de point source dans le domaine => exception lancée
            throw new ChargementDomaineException(FICHIER_POINTS, 0,
                    "Aucun point source defini (exactement un point doit avoir source = 1).");
        }

        chargerPistes(cheminPistes, domaine, idsArcs);//charge les pistes depuis le fichier CSV dans le domaine skiable
        chargerRemontees(cheminRemontees, domaine, idsArcs);//charge les remontees mecaniques depuis le fichier CSV dans le domaine skiable

        // Verification non bloquante : recherche les points isoles
        for (PointDomaine p : domaine.getPoints().values()) {//boucle qui parcourt chaque point du domaine
            boolean aucunSortant = domaine.getGraphe().arcsSortants(p).isEmpty();//verifie si le point ne possede aucun arc sortant
            boolean aucunEntrant = domaine.getGraphe().arcsEntrants(p).isEmpty();//pareil pour arc entrant
            if (aucunSortant && aucunEntrant) {//si point n'a aucun arc entrant ET aucun arc sortant => isolé
                //ajoute un avertissement avec id et nom du point
                domaine.ajouterAvertissement("Avertissement : le point " + p.getIdentifiant() +
                        " (" + p.getNom() + ") est isole (relie a aucun arc).");
            }
        }

        //initialisation des infos d'accessibilite des points par BFS
        //l'analyse commence depuis le point source du domaine
        new AnalyseAccessibilite().analyserDepuisSource(domaine);

        return domaine;//retourne le domaine skiable
    }

    private void verifierPresenceFichier(Path chemin, String nomFichier) throws ChargementDomaineException {
        if (!Files.exists(chemin) || !Files.isReadable(chemin)) {//verifie que le fichier existe ET qu'il est accessible en lecture
            throw new ChargementDomaineException(nomFichier, 0, //si pas le cas, lance exception
                    "Fichier manquant ou illisible : " + nomFichier);
        }
    }

    /**
     * Méthode qui charge les points du domaine skiable depuis un fichier CSV
     * parametres : chemin du fichier CSV, domaine skiable dans lequel ajouter les points, ensemble des identifiants pour éviter les doublons
     * lance ChargementDomaineException si les données du fichier sont invalides
     */

    private void chargerPoints(Path chemin, DomaineSkiable domaine, Set<String> idsPoints)
            throws ChargementDomaineException {
        //ouverture du fichier en lecture avec l'encodage UTF-8 (fichier fermé à la fin du try)
        try (BufferedReader br = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            String ligne; //ligne actuellement lue
            int numLigne = 0; //compteur du numero de ligne actuel
            boolean enteteLue = false; //indique si la première ligne a été lue (0=non, 1=oui)

            while ((ligne = br.readLine()) != null) { //boucle lecture du fichier ligne par ligne
                numLigne++; //incrémente numero de ligne
                String trim = ligne.trim(); //supprime espaces au début et à la fin d'une ligne
                if (trim.isEmpty() || trim.startsWith("#")) { //ignore lignes vides ou lignes avec commentaires ("#")
                    continue;
                }
                if (!enteteLue) { //ignore la première ligne non vide et non commentée (c'est l'en-tête du csv)
                    enteteLue = true;
                    continue;
                }

                //decoupe la ligne en colonnes en utilisant le point-virgule comme séparateur
                // Le -1 permet de conserver les colonnes vides à la fin de la ligne
                String[] cols = trim.split(";", -1);

                //declaration des variables qui vont contenir les infos du point
                String id;
                String nom;
                String altStr;
                String pi;
                String sourceStr;

                //si ligne a 5 colonnes, recupere normalement les infos
                if (cols.length == 5) {
                    id = cols[0].trim(); //id du point
                    nom = cols[1].trim(); //nom du point
                    altStr = cols[2].trim(); // alt du point
                    pi = cols[3].trim(); //point interet
                    sourceStr = cols[4].trim();// indique si point est une source (0 ou 1)

                } else if (cols.length == 4 && ("0".equals(cols[3].trim()) || "1".equals(cols[3].trim()))) {
                    //tolerance si le champ facultatif pointInteret vide entre deux points-virgules
                    id = cols[0].trim();
                    nom = cols[1].trim();
                    altStr = cols[2].trim();
                    pi = ""; //aucun point d'interet renseigné
                    sourceStr = cols[3].trim();

                } else { //si le nombre de colonnes est incorrect, lance une exception
                    throw new ChargementDomaineException(FICHIER_POINTS, numLigne,
                            "Nombre de colonnes invalide (" + cols.length + " au lieu de 5).");
                }

                if (id.isEmpty() || nom.isEmpty()) {//verifie que l'id et nom du point ne sont pas vides sinon => exception
                    throw new ChargementDomaineException(FICHIER_POINTS, numLigne,
                            "Identifiant ou nom obligatoire manquant.");
                }

                //ajoute l'identifiant dans le HashSet
                if (!idsPoints.add(id)) {//si false, l'id existe déjà => lance exception
                    throw new ChargementDomaineException(FICHIER_POINTS, numLigne,
                            "Identifiant en double : " + id);
                }

                //convertit l'altitude en entier après verification qu'elle est positive ou nulle
                int altitude = parseEntierPositifOuNul(altStr, FICHIER_POINTS, numLigne, "altitude");

                boolean isSource;//determine si point est point source du domaine
                if ("1".equals(sourceStr)) {
                    isSource = true;//1 : point source
                } else if ("0".equals(sourceStr)) {
                    isSource = false;//0 : pas point source
                } else {//si ni 1, ni 0, valeur invalide => lance exception
                    throw new ChargementDomaineException(FICHIER_POINTS, numLigne,
                            "Valeur source invalide : " + sourceStr + " (attendu : 0 ou 1).");
                }

                //verifie qu'il n'existe pas déjà un autre point source
                if (isSource && domaine.getSource() != null) { //sinon => lance exception
                    throw new ChargementDomaineException(FICHIER_POINTS, numLigne,
                            "Plusieurs points sources definis (" + domaine.getSource().getIdentifiant() + " et " + id + ").");
                }
                //on crée un nouvel objet PointDomaine avec les infos recuperees
                //on ajoute ce point dans le domaine skiable
                domaine.ajouterPoint(new PointDomaine(id, nom, altitude, isSource, pi));
            }
        } catch (IOException e) {
            //si erreur de lecture du fichier, transforme IOException en ChargementDomaineException
            throw new ChargementDomaineException(FICHIER_POINTS, 0, "Erreur de lecture : " + e.getMessage());
        }
    }

    /**
     * Méthode qui charge les pistes du domaine skiable depuis un fichier CSV
     * parametres : chemin du fichier CSV, domaine skiable dans lequel ajouter les pistes, ensemble des identifiants pour éviter les doublons
     * lance ChargementDomaineException si les données du fichier sont invalides
     */

    //même principe que méthode précédente mais pour les pistes au lieu des points
    private void chargerPistes(Path chemin, DomaineSkiable domaine, Set<String> idsArcs)
            throws ChargementDomaineException {
        try (BufferedReader br = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            String ligne;
            int numLigne = 0;
            boolean enteteLue = false;

            while ((ligne = br.readLine()) != null) {
                numLigne++;
                String trim = ligne.trim();
                if (trim.isEmpty() || trim.startsWith("#")) {
                    continue;
                }
                if (!enteteLue) {
                    enteteLue = true;
                    continue;
                }

                String[] cols = trim.split(";", -1);
                if (cols.length != 7) {
                    throw new ChargementDomaineException(FICHIER_PISTES, numLigne,
                            "Nombre de colonnes invalide (" + cols.length + " au lieu de 7).");
                }

                String id = cols[0].trim(); //id de la piste
                String nom = cols[1].trim(); //nom
                String longStr = cols[2].trim(); //longueur
                String etatStr = cols[3].trim(); //état (ouverte ou fermee)
                String niveauStr = cols[4].trim(); //niveau piste
                String idDep = cols[5].trim(); //id point depart
                String idArr = cols[6].trim(); //id point arrivee

                if (id.isEmpty() || nom.isEmpty()) {
                    throw new ChargementDomaineException(FICHIER_PISTES, numLigne,
                            "Identifiant ou nom obligatoire manquant.");
                }
                if (!idsArcs.add(id)) {
                    throw new ChargementDomaineException(FICHIER_PISTES, numLigne,
                            "Identifiant en double : " + id);
                }

                //convertit la longueur (texte) en entier après verification qu'elle est strictement positive
                int longueur = parseEntierStrictementPositif(longStr, FICHIER_PISTES, numLigne, "longueur");

                //convertit la valeur textuelle de l'état en objet de type EtatArc
                EtatArc etat = parseEtat(etatStr, FICHIER_PISTES, numLigne);

                //declaration variable qui contient le niveau de difficulté
                Niveau niveau;
                try {
                    //convertit chaîne de caractères en valeur de l'énumération Niveau
                    niveau = Niveau.fromString(niveauStr);
                } catch (IllegalArgumentException e) {
                    throw new ChargementDomaineException(FICHIER_PISTES, numLigne, e.getMessage());
                }

                //recherche point de depart dans le domaine à partir de son id
                PointDomaine depart = resoudrePoint(domaine, idDep, FICHIER_PISTES, numLigne);
                //recherche point d'arrivee dans le domaine à partir de son id
                PointDomaine arrivee = resoudrePoint(domaine, idArr, FICHIER_PISTES, numLigne);

                //verifie que l'altitude du départ est strictement sup à celle de l'arrivee
                if (depart.getAltitude() <= arrivee.getAltitude()) { //exception si sens incorrect
                    throw new ChargementDomaineException(FICHIER_PISTES, numLigne,
                            "Sens de circulation invalide pour la piste " + id +
                                    " : l'altitude de depart (" + depart.getAltitude() +
                                    " m) doit etre strictement superieure a l'arrivee (" + arrivee.getAltitude() + " m).");
                }

                //on crée un nouvel objet Piste avec toutes les infos recuperees
                //on ajoute cette piste au domaine skiable
                domaine.ajouterArc(new Piste(id, nom, longueur, etat, niveau, depart, arrivee));
            }
        } catch (IOException e) {//si erreur pendant la lecture du fichier, transforme IOException en ChargementDomaineException
            throw new ChargementDomaineException(FICHIER_PISTES, 0, "Erreur de lecture : " + e.getMessage());
        }
    }

    /**
     * Méthode qui charge les remontées du domaine skiable depuis un fichier CSV
     * parametres : chemin du fichier CSV, domaine skiable dans lequel ajouter les remontees, ensemble des identifiants pour éviter les doublons
     * lance ChargementDomaineException si les données du fichier sont invalides
     */

    //même principe que méthode précédente mais pour les remontees
    private void chargerRemontees(Path chemin, DomaineSkiable domaine, Set<String> idsArcs)
            throws ChargementDomaineException {
        try (BufferedReader br = Files.newBufferedReader(chemin, StandardCharsets.UTF_8)) {
            String ligne;
            int numLigne = 0;
            boolean enteteLue = false;

            while ((ligne = br.readLine()) != null) {
                numLigne++;
                String trim = ligne.trim();
                if (trim.isEmpty() || trim.startsWith("#")) {
                    continue;
                }
                if (!enteteLue) {
                    enteteLue = true;
                    continue;
                }

                String[] cols = trim.split(";", -1);
                if (cols.length != 10) {
                    throw new ChargementDomaineException(FICHIER_REMONTEES, numLigne,
                            "Nombre de colonnes invalide (" + cols.length + " au lieu de 10).");
                }

                String id = cols[0].trim(); //id de la remontee
                String nom = cols[1].trim(); //nom
                String longStr = cols[2].trim(); //longueur
                String etatStr = cols[3].trim(); //etat
                String dureeStr = cols[4].trim(); //duree de trajet
                String typeStr = cols[5].trim(); //type de remontee (teleski, telesiege, telecabine)
                String detailStr = cols[6].trim(); //detail remontee
                String capaciteStr = cols[7].trim(); //capacite horaire
                String idDep = cols[8].trim(); //id du point de depart
                String idArr = cols[9].trim(); //id du point d'arrivee

                if (id.isEmpty() || nom.isEmpty()) {
                    throw new ChargementDomaineException(FICHIER_REMONTEES, numLigne,
                            "Identifiant ou nom obligatoire manquant.");
                }
                if (!idsArcs.add(id)) {
                    throw new ChargementDomaineException(FICHIER_REMONTEES, numLigne,
                            "Identifiant en double : " + id);
                }

                //convertit les textes en nombres et vérifie que les valeurs sont strictement positives
                int longueur = parseEntierStrictementPositif(longStr, FICHIER_REMONTEES, numLigne, "longueur");
                EtatArc etat = parseEtat(etatStr, FICHIER_REMONTEES, numLigne);
                double dureeTrajet = parseDecimalStrictementPositif(dureeStr, FICHIER_REMONTEES, numLigne, "dureeTrajet");

                //convertit le texte du type en une valeur de l'énumération TypeRemontee
                TypeRemontee type;
                try {
                    type = TypeRemontee.fromString(typeStr);
                } catch (IllegalArgumentException e) { //si type indiqué dans le CSV pas reconnu => déclenche une erreur de chargement.
                    throw new ChargementDomaineException(FICHIER_REMONTEES, numLigne, e.getMessage());
                }

                //convertit et verifie le détail et la capacité horaire
                int detail = parseEntierStrictementPositif(detailStr, FICHIER_REMONTEES, numLigne, "detailRemontee");
                int capacite = parseEntierStrictementPositif(capaciteStr, FICHIER_REMONTEES, numLigne, "capaciteHoraire");

                //recherche les points de depart et d'arrivee dans le domaine skiable grâce à leurs id
                PointDomaine depart = resoudrePoint(domaine, idDep, FICHIER_REMONTEES, numLigne);
                PointDomaine arrivee = resoudrePoint(domaine, idArr, FICHIER_REMONTEES, numLigne);

                //verifie que la remontée monte bien : altitude du départ doit être inf à celle de l'arrivee
                if (depart.getAltitude() >= arrivee.getAltitude()) {
                    throw new ChargementDomaineException(FICHIER_REMONTEES, numLigne,
                            "Sens de circulation invalide pour la remontee " + id +
                                    " : l'altitude de depart (" + depart.getAltitude() +
                                    " m) doit etre strictement inferieure a l'arrivee (" + arrivee.getAltitude() + " m).");
                }

                //déclaration d'une variable qui contient n'importe quel type de remontee mecanique
                RemonteeMecanique remontee;

                //crée l'objet correspondant au type de remontée indiqué dans le fichier csv
                switch (type) {
                    case TELESKI:
                        remontee = new Teleski(id, nom, longueur, etat, dureeTrajet, detail, capacite, depart, arrivee);
                        break;
                    case TELESIEGE:
                        remontee = new Telesiege(id, nom, longueur, etat, dureeTrajet, detail, capacite, depart, arrivee);
                        break;
                    case TELECABINE:
                    default:
                        remontee = new Telecabine(id, nom, longueur, etat, dureeTrajet, detail, capacite, depart, arrivee);
                        break;
                }
                //ajoute la remontee au domaine skiable et donc au graphe
                domaine.ajouterArc(remontee);
            }
        } catch (IOException e) {
            throw new ChargementDomaineException(FICHIER_REMONTEES, 0, "Erreur de lecture : " + e.getMessage());
        }
    }

    /**
     * Méthode qui recherche et retourne un point du domaine à partir de son id
     * Vérifie que l'identifiant est renseigné et que le point existe dans le domaine
     * En cas de problème, une exception est levée avec le nom du fichier et le numéro de ligne concernés
     */

    private PointDomaine resoudrePoint(DomaineSkiable domaine, String idPoint, String fichier, int numLigne)
            throws ChargementDomaineException {
        if (idPoint == null || idPoint.isEmpty()) { //verifie que id du point pas null ou vide
            throw new ChargementDomaineException(fichier, numLigne, "Identifiant de point manquant.");
        }
        PointDomaine p = domaine.getPoints().get(idPoint); //recherche du point dans la liste des points du domaine avec son id
        if (p == null) {//verifie que le point existe bien dans le domaine
            throw new ChargementDomaineException(fichier, numLigne, "Point inexistant : " + idPoint);
        }
        return p; //retourne le point trouve
    }


    /** Méthode qui convertit une chaîne de caractères en un état d'arc (ouvert ou fermé)
     * Si la valeur ne correspond pas à un état valide, une exception est levée avec le nom du fichier et le numéro de ligne concernés
     */

    private EtatArc parseEtat(String valeur, String fichier, int numLigne) throws ChargementDomaineException {
        try {
            return EtatArc.fromString(valeur);//convertit la chaine de caractères en valeur de type EtatArc
        } catch (IllegalArgumentException e) {//si aucun etat valide => intercepte l'erreur
            throw new ChargementDomaineException(fichier, numLigne, e.getMessage());//relance exception adaptee au chargement du domaine
        }
    }

    /**
     * Méthode qui convertit une chaîne de caractères en un entier positif ou nul
     * Vérifie que la valeur est bien un entier et qu'elle n'est pas négative
     * En cas d'erreur, une exception est levée avec le nom du fichier et le numéro de ligne concernés
     */

    private int parseEntierPositifOuNul(String valeur, String fichier, int numLigne, String champ)
            throws ChargementDomaineException {
        try {
            int val = Integer.parseInt(valeur);//convertit la chaine de caractères en entier
            if (val < 0) {//verifie que la valeur n'est pas negative
                throw new ChargementDomaineException(fichier, numLigne,
                        "Valeur negative interdite pour " + champ + " : " + val);
            }
            return val;//retourne l'entier si valeur valide
        } catch (NumberFormatException e) {//intercepte l'erreur
            throw new ChargementDomaineException(fichier, numLigne,
                    "Valeur entiere invalide pour " + champ + " : " + valeur);
        }
    }

    /**
     * Méthode qui convertit une chaîne de caractères en un entier strictement positif
     * Vérifie que la valeur est bien un entier supérieur à 0
     * En cas d'erreur, une exception est levée avec le nom du fichier et le numéro de ligne concernés
     */

    private int parseEntierStrictementPositif(String valeur, String fichier, int numLigne, String champ)
            throws ChargementDomaineException {
        try {
            int val = Integer.parseInt(valeur);//convertit la chaine de caracteres en entier
            if (val <= 0) {//verifie que la valeur est strictement superieure à 0
                throw new ChargementDomaineException(fichier, numLigne,
                        "Valeur non strictement positive pour " + champ + " : " + val);
            }
            return val;//retourne l'entier si valeur valide
        } catch (NumberFormatException e) {//intercepte l'erreur
            throw new ChargementDomaineException(fichier, numLigne,
                    "Valeur entiere invalide pour " + champ + " : " + valeur);
        }
    }

    /**
     * Méthode qui convertit une chaîne de caractères en un nombre décimal strictement positif
     * Vérifie que le séparateur décimal utilisé est un point et que la valeur est supérieure à 0
     * En cas d'erreur, une exception est levée avec le nom du fichier et le numéro de ligne concernés
     */

    private double parseDecimalStrictementPositif(String valeur, String fichier, int numLigne, String champ)
            throws ChargementDomaineException {
        if (valeur.contains(",")) {//verifie que la valeur utilise un point comme séparateur décimal et non une virgule
            throw new ChargementDomaineException(fichier, numLigne,
                    "Separateur decimal invalide pour " + champ + " (utilisez un point '.' au lieu de ',') : " + valeur);
        }
        try {
            double val = Double.parseDouble(valeur);//convertit la chaine de caractères en nombre decimal
            if (val <= 0) {//verifie que la valeur est strictement superieure à 0
                throw new ChargementDomaineException(fichier, numLigne,
                        "Valeur non strictement positive pour " + champ + " : " + val);
            }
            return val;//retourne nombre decimal si valeur valide
        } catch (NumberFormatException e) {//intercepte l'erreur
            throw new ChargementDomaineException(fichier, numLigne,
                    "Valeur decimale invalide pour " + champ + " : " + valeur);
        }
    }
}
