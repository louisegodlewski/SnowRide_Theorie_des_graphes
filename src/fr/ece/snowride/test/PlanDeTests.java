package fr.ece.snowride.test;

import fr.ece.snowride.algorithme.AnalyseAccessibilite;
import fr.ece.snowride.algorithme.RechercheItineraire;
import fr.ece.snowride.algorithme.RechercheParcours;
import fr.ece.snowride.controleur.ControleurSnowRide;
import fr.ece.snowride.exception.ChargementDomaineException;
import fr.ece.snowride.exception.PointInconnuException;
import fr.ece.snowride.io.ChargeurDomaineCSV;
import fr.ece.snowride.modele.AnalyseGoulots;
import fr.ece.snowride.modele.Arc;
import fr.ece.snowride.modele.CritereRecherche;
import fr.ece.snowride.modele.DomaineSkiable;
import fr.ece.snowride.modele.EtatArc;
import fr.ece.snowride.modele.IndicateurRemontee;
import fr.ece.snowride.modele.Itineraire;
import fr.ece.snowride.modele.Niveau;
import fr.ece.snowride.modele.Piste;
import fr.ece.snowride.modele.PointDomaine;
import fr.ece.snowride.modele.RemonteeMecanique;
import fr.ece.snowride.modele.TypeCritere;
import fr.ece.snowride.modele.TypeRemontee;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Classe qui contient le plan de tests du rendu 4.
 * Elle s'execute toute seule avec la methode main :
 * chaque test affiche [OK] ou [ECHEC], puis un bilan est affiche a la fin
 */
public class PlanDeTests {
    // attributs
    private static int passes = 0; // tests reussis
    private static int echecs = 0; // tests echoues

    /**
     * Methode : lance tous les tests les uns apres les autres puis affiche le bilan.
     * parametre args : arguments de la ligne de commande (non utilises)
     */
    public static void main(String[] args) throws Exception {
        // dossier qui contient les 3 fichiers CSV
        Path dossierRef = Paths.get("data", "domaine_reference");
        ChargeurDomaineCSV chargeur = new ChargeurDomaineCSV();

        System.out.println("============================================================");
        System.out.println("         SNOWRIDE - Execution du Plan de Tests ");
        System.out.println("============================================================\n");

        // 1) Tests unitaires des principales classes

        DomaineSkiable ref = chargeur.charger(dossierRef);

        // Test 1.1 : on verifie le denivele de la piste S1
        executerTest("1.1 Denivele d'un arc (S1: P2->P1 = 400m)", () -> {
            Arc s1 = ref.getArc("S1");  // on recupere la piste S1 (de P2 a P1)
            verifierEgal(400, s1.denivele(), "denivele S1"); // son denivele doit etre 400 m
        });

        // Test 1.2 : on verifie la duree et le type des remontees R1 et R3
        // Types de Remontees : R1 (telecabine) et R3 (teleski)
        executerTest("1.2 Duree et type d'une remontee (R1, R3)", () -> {
            RemonteeMecanique r1 = (RemonteeMecanique) ref.getArc("R1"); // on recupere R1 (c'est une remontee)
            RemonteeMecanique r3 = (RemonteeMecanique) ref.getArc("R3"); // on recupere R3
            verifierEgalDouble(7.0, r1.duree(), "R1.duree()"); // R1 dure 7 minutes
            verifierEgalDouble(5.0, r3.duree(), "R3.duree()"); // R3 dure 5 minutes
            verifierEgal(TypeRemontee.TELECABINE, r1.getType(), "R1.getType()"); // R1 est une telecabine
            verifierEgal(TypeRemontee.TELESKI, r3.getType(), "R3.getType()");// R3 est un teleski
        });

        // Test 1.3 : on verifie quels arcs le critere accepte ou refuse
        executerTest("1.3 Filtrage CritereRecherche.accepte()", () -> {
            // criteres : pistes jusqu'au niveau bleu, telecabine seulement
            CritereRecherche crit = new CritereRecherche(Niveau.BLEU, 0, TypeRemontee.TELECABINE, 1, TypeCritere.LONGUEUR);
            // on teste 4 arcs avec ce critere : S4, S3, R1 et R3
            Arc s4 = ref.getArc("S4"); // piste bleue
            Arc s3 = ref.getArc("S3"); // piste noire
            Arc r1 = ref.getArc("R1");// telecabine
            Arc r3 = ref.getArc("R3"); // teleski
            verifierVrai(crit.accepte(s4), "S4 bleue ouverte acceptee"); // bleue : acceptee
            verifierVrai(crit.accepte(r1), "R1 telecabine ouverte acceptee");// telecabine : acceptee
            verifierFaux(crit.accepte(s3), "S3 noire refusee"); // noire : trop difficile, refusee
            verifierFaux(crit.accepte(r3), "R3 teleski refuse"); // teleski : mauvais type, refuse
            s4.setEtat(EtatArc.FERME);// on ferme la piste S4
            verifierFaux(crit.accepte(s4), "S4 fermee refusee");
            s4.setEtat(EtatArc.OUVERT); // on rouvre S4 pour les autres tests
        });

        // Test 1.4 : les listes de successeurs et de predecesseurs du graphe
        // on vérifie le nbre d'arcs qui partent de P2 et qui arrivent a P1
        executerTest("1.4 Arcs sortants(P2) et entrants(P1) du Graphe", () -> {
            List<Arc> sortantsP2 = ref.getGraphe().arcsSortants(ref.getPoint("P2"));   // arcs qui partent de P2
            List<Arc> entrantsP1 = ref.getGraphe().arcsEntrants(ref.getPoint("P1"));   // arcs qui arrivent a P1
            verifierEgal(5, sortantsP2.size(), "arcsSortants(P2).size()");   // il doit y en avoir 5
            verifierEgal(5, entrantsP1.size(), "arcsEntrants(P1).size()");   // il doit y en avoir 5
        });

        // 2) Tests chargement et validation des donnees

        // Test 2.1 : chargement d'un domaine valide
        // On verifie qu'un domaine valide est charge en entier
        executerTest("2.1 Chargement domaine reference valide (6 pts, 9 pistes, 4 remontees)", () -> {
            DomaineSkiable d = chargeur.charger(dossierRef); // on charge le domaine
            verifierEgal(6, d.getPoints().size(), "nb points");// 6 pts
            verifierEgal(9, d.getPistes().size(), "nb pistes"); // 9 pistes
            verifierEgal(4, d.getRemontees().size(), "nb remontees");// 4 remontees
            verifierEgal("P1", d.getSource().getIdentifiant(), "source"); // le pt de depart est P1
        });

        // Test 2.2 : identifiant en double (ici piste)
        // On verifie qu'un doublon est repere et refusee
        executerTest("2.2 Erreur bloquante : Identifiant en double dans pistes.csv", () -> {
            Path tmp = creerDossierTempCopie(dossierRef);  // on copie les fichiers dans un dossier temporaire
            // on lit pistes.csv et on ajoute a la fin une piste qui s'appelle aussi S1
            String pistes = Files.readString(tmp.resolve("pistes.csv"), StandardCharsets.UTF_8) + "\nS1;Doublon;1200;ouvert;vert;P2;P1\n";
            //on recrit le fichier modifie
            Files.writeString(tmp.resolve("pistes.csv"), pistes, StandardCharsets.UTF_8);
            // le chargement doit echouer avec une erreur qui parle de pistes.csv
            verifierExceptionChargement(() -> chargeur.charger(tmp), "pistes.csv", "double");
        });

        // Test 2.3 : une piste qui monte doit etre refusee
        executerTest("2.3 Erreur bloquante : Piste qui monte (sens de circulation)", () -> {
            Path tmp = creerDossierTempCopie(dossierRef); // copie temporaire des fichiers
            // on ajoute une piste S99 qui va de P1 (en bas) vers P2 (en haut) : impossible pour une piste
            String pistes = Files.readString(tmp.resolve("pistes.csv"), StandardCharsets.UTF_8) + "\nS99;Piste Impossible;1000;ouvert;vert;P1;P2\n";
            Files.writeString(tmp.resolve("pistes.csv"), pistes, StandardCharsets.UTF_8);
            // le chargement doit echouer avec une erreur qui parle de pistes.csv
            verifierExceptionChargement(() -> chargeur.charger(tmp), "pistes.csv", "Sens de circulation");
        });

        // Test 2.4 : cas 1 : une capaciteHoraire de la remontee est nulle alors on bloque le chargement.
        // Et cas 2: un pt isole donne un avertissement
        executerTest("2.4 Capacite horaire nulle (bloquant) vs Point isole P7 (avertissement)", () -> {

            //  cas 1 : capacite de la remontee egale a 0
            Path tmpCap = creerDossierTempCopie(dossierRef);   // copie temporaire
            // dans remontees.csv, on remplace la capacite 2400 de R1 par 0
            String rem = Files.readString(tmpCap.resolve("remontees.csv"), StandardCharsets.UTF_8).replace("R1;Telecabine du Village;1600;ouvert;7.0;Telecabine;8;2400", "R1;Telecabine du Village;1600;ouvert;7.0;Telecabine;8;0");
            Files.writeString(tmpCap.resolve("remontees.csv"), rem, StandardCharsets.UTF_8);
            // le chargement doit echouer avec une erreur qui parle de remontees.csv
            verifierExceptionChargement(() -> chargeur.charger(tmpCap), "remontees.csv", "non strictement positive");

            // cas 2 : un point isole (P7) qui n'est pas relie
            Path tmpIsole = creerDossierTempCopie(dossierRef); // nouvelle copie temporaire
            // on ajoute le point P7 a la fin de points.csv, sans aucune piste ni remontee vers lui
            String pts = Files.readString(tmpIsole.resolve("points.csv"), StandardCharsets.UTF_8) + "\nP7;Point Isole;2000;;0\n";
            Files.writeString(tmpIsole.resolve("points.csv"), pts, StandardCharsets.UTF_8);
            DomaineSkiable dIsole = chargeur.charger(tmpIsole);   // ici pas d'erreur : le chargement continue
            verifierEgal(7, dIsole.getPoints().size(), "7 points charges"); // P7 est bien charge
            verifierVrai(!dIsole.getAvertissements().isEmpty(), "avertissement point isole present"); // mais un avertissement existe
        });

        // 3) Tests portant sur les algorithmes

        RechercheItineraire dijkstra = new RechercheItineraire();// algorithme du PCC
        RechercheParcours dfs = new RechercheParcours();// algorithme des parcours de glisse
        AnalyseAccessibilite bfs = new AnalyseAccessibilite();// algorithme d'accessibilite

        // Test 3.1 : Recherche PCC (Dijkstra) de P1 a P3
        executerTest("3.1 Dijkstra longueur minimale P1 -> P3 = R1 -> R2 (3600 m)", () -> {
            CritereRecherche c = new CritereRecherche();// criteres par defaut
            c.setCritere(TypeCritere.LONGUEUR); // on veut le chemin le plus court en metres
            Itineraire it = dijkstra.trouverPlusCourtChemin(ref, ref.getPoint("P1"), ref.getPoint("P3"), c);
            verifierEgal("R1 -> R2", it.resumeIds(), "chemin P1->P3"); // le chemin passe par R1 puis R2
            verifierEgal(3600, it.longueurTotale(), "longueur P1->P3"); // 3600 metres
            verifierEgalDouble(17.0, it.dureeTotale(), "duree P1->P3");// 17 min
            verifierEgal(0, it.nbDescentes(), "descentes P1->P3"); // aucune descente (que des remontees)
            verifierEgal(2, it.getRemontees().size(), "nb remontees"); // 2 remontees
        });

        // Test 3.2 : PCC de P3 a P1 selon le niveau maximal des pistes
        executerTest("3.2 Dijkstra P3 -> P1 selon niveauMax (noir, rouge, bleu, vert)", () -> {
            CritereRecherche c = new CritereRecherche();
            c.setCritere(TypeCritere.LONGUEUR);  // on cherche le plus court en metres
            PointDomaine p3 = ref.getPoint("P3"); // pt de depart
            PointDomaine p1 = ref.getPoint("P1"); // pt d'arrivee

            // niveau noir autorise : toutes les pistes sont permises
            c.setNiveauMax(Niveau.NOIR);
            Itineraire itNoir = dijkstra.trouverPlusCourtChemin(ref, p3, p1, c);
            verifierEgal("S3", itNoir.resumeIds(), "noir"); // la piste noire S3 directe
            verifierEgal(3500, itNoir.longueurTotale(), "longueur noir");

            // niveau rouge maximum : la noire est interdite
            c.setNiveauMax(Niveau.ROUGE);
            Itineraire itRouge = dijkstra.trouverPlusCourtChemin(ref, p3, p1, c);
            verifierEgal("S2 -> S1", itRouge.resumeIds(), "rouge");
            verifierEgal(4000, itRouge.longueurTotale(), "longueur rouge");

            // niveau bleu maximum : la rouge est interdite aussi
            c.setNiveauMax(Niveau.BLEU);
            Itineraire itBleu = dijkstra.trouverPlusCourtChemin(ref, p3, p1, c);
            verifierEgal("S6 -> S7 -> S8", itBleu.resumeIds(), "bleu");
            verifierEgal(4200, itBleu.longueurTotale(), "longueur bleu");

            // niveau vert maximum : aucune piste verte ne relie P3 a P1
            c.setNiveauMax(Niveau.VERT);
            Itineraire itVert = dijkstra.trouverPlusCourtChemin(ref, p3, p1, c);
            verifierVrai(itVert == null, "vert impossible"); // pas de chemin : le resultat est null
        });
