package fr.ece.snowride.vue;

import fr.ece.snowride.algorithme.AnalyseAccessibilite;
import fr.ece.snowride.controleur.ControleurSnowRide;
import fr.ece.snowride.exception.ArcInconnuException;
import fr.ece.snowride.exception.ChargementDomaineException;
import fr.ece.snowride.exception.PointInconnuException;
import fr.ece.snowride.modele.CritereRecherche;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.IndicateurRemontee;
import fr.ece.snowride.modele.Itineraire;
import fr.ece.snowride.modele.Niveau;
import fr.ece.snowride.modele.Piste;
import fr.ece.snowride.modele.PointDomaine;
import fr.ece.snowride.modele.RemonteeMecanique;
import fr.ece.snowride.modele.TypeCritere;
import fr.ece.snowride.modele.TypeRemontee;

import java.util.List;
import java.util.Scanner;

/**
 * MVC : Vue = Gère l'affichage et saisie de l'utilisateur (skieur&gestionnaire) puis appelle controleur pour la logique/algorithmes
 */
public class VueConsole {
    private final ControleurSnowRide controleur; //attribut controleur
    private final Scanner scanner;

    public VueConsole(ControleurSnowRide controleur) { // constructeur
        this.controleur = controleur;
        this.scanner = new Scanner(System.in);
    }

  
    public void demarrer() { // lance l'interface
        System.out.println("============================================================");
        System.out.println("         SNOWRIDE - Gestion d'un Domaine Skiable");
        System.out.println("============================================================");

        if (!selectionnerDomaineInitial()) { //si aucun domaine chargé
            System.out.println("Aucun domaine charge. Arret de l'application.");
            return;
        }

        boolean quitter = false;
        while (!quitter) { //tant que l'utilisateur veut pas quitter
            DomaineSkiable domaine = controleur.getDomaineActif(); //accède au domaine
            System.out.println("\n--- Menu Principal [" + domaine.getNom() + "] ---");//affcihe menu avec infos du domaine
            System.out.println("1. Espace Usager (Borne interactive)");
            System.out.println("2. Espace Gestionnaire du domaine");
            System.out.println("3. Changer de domaine skiable");
            System.out.println("0. Quitter");

            int choix = lireEntier("Votre choix : ", 0, 3); //choix menu
            switch (choix) {
                case 1:
                    menuUsager(); //ouvre menu usager (=voir pistes/remontees,itineraire)
                    break;
                case 2:
                    menuGestionnaire(); //ouvre menu gestionnaire (=gerer domaine)
                    break;
                case 3:
                    selectionnerDomaineInitial(); //change et charge autre domaine
                    break;
                case 0:
                    quitter = true; //fermer application
                    break;
                default:
                    break;
            }
        }
        System.out.println("Merci d'avoir utilise SnowRide. Bonne glisse !");
    }

    private boolean selectionnerDomaineInitial() { //1-selectionner & charger un domaine
        List<String> domaines = controleur.listerDomainesDisponibles(); //liste des domaines
        if (domaines.isEmpty()) { //si aucun domaine
            System.out.println("Aucun dossier de domaine trouve dans le repertoire data.");
            return false;
        }
        System.out.println("\nDomaines disponibles :");
        for (int i = 0; i < domaines.size(); i++) { // affiche domaines disponibles numérptés
            System.out.printf("  %d. %s%n", i + 1, domaines.get(i));
        }
        int choix = lireEntier("Choisissez un domaine (1-" + domaines.size() + ") : ", 1, domaines.size()); //demande num domaine
        String nom = domaines.get(choix - 1); //recupere le nom du domaine
        try { //exception
            DomaineSkiable domaine = controleur.chargerDomaine(nom); //demande au controleur de charger domaine
            System.out.printf("Domaine '%s' charge (%d points, %d pistes, %d remontees).%n",
                    domaine.getNom(), domaine.getPoints().size(), //affiche nom & nb de points
                    domaine.getPistes().size(), domaine.getRemontees().size()); //affiche nb pistes & remontees
            if (!domaine.getAvertissements().isEmpty()) { // si avertissements lors du chargement
                System.out.println("Avertissements non bloquants :");
                for (String av : domaine.getAvertissements()) {
                    System.out.println("  ! " + av); //affcihe tout
                }
            }
            return true; //chargement réussi
        } catch (ChargementDomaineException e) { //si erreur pendant chargement lance l'exception
            System.out.println("Erreur bloquante lors du chargement : " + e.getMessage()); //affiche message erreur
            return controleur.getDomaineActif() != null; //revient au domaine d'avant?
        }
    }

    private void menuUsager() { //2-menu usager/skieur
        boolean retour = false; //dans le menu usager
        while (!retour) {
            System.out.println("\n--- Espace Usager ---"); //choix du menu
            System.out.println("1. Consulter les pistes et remontees actuellement ouvertes");
            System.out.println("2. Consulter tous les points du domaine");
            System.out.println("3. Rechercher un itineraire entre deux points (Dijkstra)");
            System.out.println("4. Rechercher un parcours de glisse / balade (DFS borne)");
            System.out.println("0. Retour au menu principal");

            int choix = lireEntier("Votre choix : ", 0, 4);// choix entre 0 et 4
            switch (choix) {
                case 1:
                    afficherArcsOuverts(); // affiche pistes & remonteées ouvertes
                    break;
                case 2:
                    afficherPoints(); //affiche points du domaine si accessibles ou non
                    break;
                case 3:
                    lancerRechercheItineraire(); //parcours + court
                    break;
                case 4:
                    lancerRechercheParcours();// parcours critères
                    break;
                case 0:
                    retour = true; //sort de la boucle
                    break;
                default:
                    break;
            }
        }
    }

    private void menuGestionnaire() { //menu gestionnaire
        boolean retour = false; //dans le menu gestionnaire
        while (!retour) { //affiche choix du menu
            System.out.println("\n--- Espace Gestionnaire ---");
            System.out.println("1. Consulter l'ensemble du domaine (pistes et remontees)");
            System.out.println("2. Fermer une piste ou une remontee");
            System.out.println("3. Rouvrir une piste ou une remontee");
            System.out.println("4. Etudier l'impact d'accessibilite (BFS depuis la source)");
            System.out.println("5. Analyser les capacites horaires et goulots d'etranglement");
            System.out.println("6. Modifier la capacite horaire d'une remontee");
            System.out.println("0. Retour au menu principal");

            int choix = lireEntier("Votre choix : ", 0, 6); // choix entre 0 et 6
            switch (choix) {
                case 1:
                    afficherToutLeDomaine();//affiche toutes les pistes & remontées
                    break;
                case 2:
                    basculerEtatArc(false); //ferme un arc & regarde accessibilité
                    break;
                case 3:
                    basculerEtatArc(true); //ouvre un arc & regarde accessibilité
                    break;
                case 4:
                    afficherAccessibilite(); //analyse accessibilité bfs & affiche le résultat
                    break;
                case 5:
                    afficherAnalyseGoulots(); // analyse goulots flux & affiche indicateurs
                    break;
                case 6:
                    modifierCapacite(); //modifie capacité horaire d'une remontée
                    break;
                case 0:
                    retour = true; // quitte le menu
                    break;
                default:
                    break;
            }
        }
    }

    private void afficherPoints() {  //affiche tous les pts du domaine
        System.out.println("\nPoints du domaine :");
        for (PointDomaine p : controleur.getDomaineActif().getPoints().values()) { // parcourt les points
            System.out.println("  - " + p + (p.isAccessible() ? "" : " [INACCESSIBLE]")); //affiche point & si inaccessible
        }
    }

    private void afficherArcsOuverts() { //affiche pistes et remontées ouvertes
        DomaineSkiable d = controleur.getDomaineActif();
        List<Piste> pistes = d.getPistesOuvertes(); //liste pistes ouvertes
        List<RemonteeMecanique> remontees = d.getRemonteesOuvertes(); //liste remontees ouvertes

        System.out.println("\nPistes ouvertes (" + pistes.size() + ") :"); //affiche nb de pistes ouvertes
        for (Piste p : pistes) { //parcourt pistes
            System.out.println("  - " + p); //affcihe chacune
        }
        System.out.println("\nRemontees ouvertes (" + remontees.size() + ") :"); //affiche nb de remontees ouvertes
        for (RemonteeMecanique r : remontees) { //parcourt remontees
            System.out.println("  - " + r); //affiche chacune
        }
    }

    private void afficherToutLeDomaine() { //affiche tous les pts et remontees du domaine
        DomaineSkiable d = controleur.getDomaineActif();
        System.out.println("\nToutes les pistes (" + d.getPistes().size() + ") :"); //affiche nb de pistes
        for (Piste p : d.getPistes()) {
            System.out.println("  - " + p); //affiche chacune
        }
        System.out.println("\nToutes les remontees (" + d.getRemontees().size() + ") :"); //affiche nb de remontees
        for (RemonteeMecanique r : d.getRemontees()) {
            System.out.println("  - " + r); //affiche chacune
        }
    }

    private void lancerRechercheItineraire() { //chercher un itinéraire entre deux points
        afficherPoints();
        String idDep = lirePointValide("Identifiant du point de depart (ex: P1) : "); //id pt depart
        String idArr = lirePointValide("Identifiant du point d'arrivee (ex: P3) : "); //id pt d'arrivee
        CritereRecherche critere = saisirCriteres(false); //critères : niveau max, type remontée, + court?

        try {
            Itineraire it = controleur.rechercherItineraire(idDep, idArr, critere); //recherche itinéraire
            if (it == null) { // si trouve pas d'itinéraire affiche message
                System.out.println("\naucun itineraire trouve avec les criteres specifies.");
            } else { // si trouve itinéraire affiche itinéraire
                System.out.println("\n" + it);
            }
        } catch (PointInconnuException e) { //si pt inconnu lance exception
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void lancerRechercheParcours() { //cherche itinéraire balade
        afficherPoints();
        String idDep = lirePointValide("Identifiant du point de depart (ex: P1) : "); //id pt depart
        CritereRecherche critere = saisirCriteres(true); //criteres

        try { //essaye de trouver parcours qui correspond
            List<Itineraire> parcours = controleur.rechercherParcours(idDep, critere); //liste parcours controleur
            if (parcours.isEmpty()) { //si aucun
                System.out.println("\naucun parcours trouve correspondant a vos contraintes.");
            } else { // si il trouve affiche nb de resultats
                System.out.println("\n" + parcours.size() + " parcours trouve(s) :");
                for (int i = 0; i < parcours.size(); i++) { //parcourt liste
                    System.out.println("--- Parcours #" + (i + 1) + " ---"); //affiche chaque parcours
                    System.out.print(parcours.get(i));
                }
            }
        } catch (PointInconnuException e) { //si pt inconnu lance exception
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private CritereRecherche saisirCriteres(boolean modeParcours) { //objet CritereRecharche à partir des demandes du skieur
        CritereRecherche critere = new CritereRecherche();

        System.out.println("Niveau maximal autorise (1=vert, 2=bleu, 3=rouge, 4=noir) :"); //demande niveau max
        int niv = lireEntier("Choix : ", 1, 4);
        critere.setNiveauMax(Niveau.values()[niv - 1]);

        System.out.println("Type de remontee (0=tous, 1=teleski, 2=telesiege, 3=telecabine) :"); //demande type de remontée
        int type = lireEntier("Choix : ", 0, 3);//entre 0 et 3 (si 0 :tous=NULL)
        if (type == 1) critere.setTypeRemontee(TypeRemontee.TELESKI);
        else if (type == 2) critere.setTypeRemontee(TypeRemontee.TELESIEGE);
        else if (type == 3) critere.setTypeRemontee(TypeRemontee.TELECABINE);

        if (modeParcours) { // si mode balade
            int desc = lireEntier("Nombre minimal de descentes souhaitees : ", 1, 20);
            critere.setNbreDescentesSouhaite(desc);
            int duree = lireEntier("Duree maximale en minutes (0 = illimitee) : ", 0, 600);
            if (duree > 0) critere.setDureeMax(duree);
            int retour = lireEntier("Retour obligatoire au point de depart ? (1=Oui, 0=Non) : ", 0, 1);
            critere.setRetourAuDepart(retour == 1);
        } else { //si mode itineraire
            System.out.println("Critere d'optimisation (1=Duree minimale, 2=Longueur minimale, 3=Multicritere) :");
            int opt = lireEntier("Choix : ", 1, 3);
            if (opt == 1) critere.setCritere(TypeCritere.DUREE);
            else if (opt == 2) critere.setCritere(TypeCritere.LONGUEUR);
            else { ///si multicritère
                critere.setCritere(TypeCritere.MULTICRITERE);
                int eviter = lireEntier("Eviter les remontees a faible capacite ? (1=Oui, 0=Non) : ", 0, 1);
                critere.setEviterSaturees(eviter == 1);
            }
        }
        return critere; //renvoie critere au controleur
    }

    private void basculerEtatArc(boolean ouvrir) { //ouvre/ferme une piste/remontee puis accessibilité
        afficherToutLeDomaine(); //affiche tous les arcs du domaine
        System.out.print("Identifiant de l'arc a " + (ouvrir ? "ouvrir" : "fermer") + " (ex: S3 ou R1) : "); //demande utilisateur quel arc ouvrir/fermer
        String id = scanner.nextLine().trim(); //lit id et enleve espaces inutiles
        try {
            AnalyseAccessibilite.ResultatAccessibilite res = ouvrir //si ouvrir=true :ouvrir arc, si ouvrir=false : fermer arc
                    ? controleur.ouvrirArc(id) //ouvre l'arc puis analyse accessibilité
                    : controleur.fermerArc(id); //ferme l'arc puis analyse accessibilité
            System.out.println("Arc " + id + " " + (ouvrir ? "ouvert" : "ferme") + " avec succes.");
            afficherResultatAccessibilite(res); //affcihe pts mis a jour
        } catch (ArcInconnuException e) { //si arc inconnu lance exception
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void afficherAccessibilite() { //analyse accessibilité depuis source
        try {
            AnalyseAccessibilite.ResultatAccessibilite res = controleur.analyserAccessibilite(null); //analyse accessibilite (null=depuis source)
            afficherResultatAccessibilite(res); //affiche les pts atteignables et inaccessibles
        } catch (PointInconnuException e) { // si source point inconnu lance exception
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private void afficherResultatAccessibilite(AnalyseAccessibilite.ResultatAccessibilite res) {
        System.out.println("\nAccessibilite depuis la source (" +
                (res.getPointDepart() != null ? res.getPointDepart().getIdentifiant() : "?") + ") :"); //affiche id pt de départ
        System.out.print("  Atteignables (" + res.getPointsAtteignables().size() + ") : "); //nb de pts atteignables
        for (PointDomaine p : res.getPointsAtteignables()) { //parcourt points atteignables
            System.out.print(p.getIdentifiant() + " "); //affiche chaque id
        }
        System.out.println();
        if (res.getPointsInaccessibles().isEmpty()) { //si aucun pt inaccessible
            System.out.println("  Aucun point inaccessible.");
        } else {
            System.out.print("  INACCESSIBLES (" + res.getPointsInaccessibles().size() + ") : "); //nb de pts inaccessibles
            for (PointDomaine p : res.getPointsInaccessibles()) { // parcourt pts inaccessibles
                System.out.print(p.getIdentifiant() + " (" + p.getNom() + ") "); //affiche id & nom
            }
            System.out.println();
        }
    }

    private void afficherAnalyseGoulots() { //affiche goulot et capacité horaire
        List<IndicateurRemontee> indicateurs = controleur.analyserGoulots(null, null); //demande au controleur indicateur des remontées
        System.out.println("\nAnalyse des capacites des remontees mecaniques :");
        for (IndicateurRemontee ind : indicateurs) {//parcourt indicateurs de remontée
            System.out.println("  - " + ind);//affiche capcité des remontées
        }
    }

    private void modifierCapacite() { //modifier capacité horaire d'une remontée
        System.out.print("Identifiant de la remontee (ex: R3) : ");//demande id remontee à changer
        String id = scanner.nextLine().trim(); //lit id
        int cap = lireEntier("Nouvelle capacite horaire (skieurs/heure) : ", 1, 10000);//lit capacité
        try {
            controleur.modifierCapaciteRemontee(id, cap);//modifie capacité avec controleur
            System.out.println("Capacite de " + id + " mise a jour a " + cap + " sk/h.");
        } catch (ArcInconnuException | IllegalArgumentException e) { //si arc inconnu lance exception
            System.out.println("Erreur : " + e.getMessage());
        }
    }

    private String lirePointValide(String invite) { // vérifier qu'un point existe
        while (true) {
            System.out.print(invite); //demande saisie point utilisateur
            String saisie = scanner.nextLine().trim();//lit le point
            if (controleur.getDomaineActif().getPoints().containsKey(saisie)) { //verifie que le pt existe dans le domaine
                return saisie; //si existe renvoie saisie
            }
            System.out.println("Erreur : point inconnu " + saisie + ". Veuillez ressaisir.");//sinon erreur recommencer
        }
    }

    private int lireEntier(String invite, int min, int max) { //vérifier qu'un entier est dans les bornes
        while (true) {
            System.out.print(invite); //demande saisie entier utilisateur
            String ligne = scanner.nextLine().trim(); //lit entier
            try {
                int val = Integer.parseInt(ligne);
                if (val >= min && val <= max) {
                    return val; //si dans les bornes renvoie la valeur
                }
                System.out.printf("Erreur : veuillez saisir un entier entre %d et %d.%n", min, max);//sinon recommence
            } catch (NumberFormatException e) { //si lettres lance exception
                System.out.println("Erreur : saisie non numerique, veuillez saisir un nombre entier.");
            }
        }
    }
}
