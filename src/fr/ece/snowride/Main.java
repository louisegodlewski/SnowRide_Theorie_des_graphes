package fr.ece.snowride; //déclaration package

//on importe le controleur et la vue console
import fr.ece.snowride.controleur.ControleurSnowRide;
import fr.ece.snowride.vue.VueConsole;

//on importe Path et Paths pour manipuler chemins d'accès aux dossiers
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Point d'entree principal de l'application SnowRide (architecture MVC).
 * Permet de lancer l'application en initialisant controleur et vue
 */

public class Main {
    public static void main(String[] args) {
        Path dossierDonnees = Paths.get("data"); //data = dossier de données par défaut
        if (args.length > 0 && args[0] != null && !args[0].trim().isEmpty()) { //on verifie si un chemin vers un dossier de donnees est fourni et n'est pas null ou vide
            dossierDonnees = Paths.get(args[0].trim()); //si chemin fourni, on l'utilise
        }//trim = supprimer espaces au début et à la fin

        //on crée objet controleur en lui donnant le chemin du dossier avec donnees
        ControleurSnowRide controleur = new ControleurSnowRide(dossierDonnees);

        //on crée objet vue en lui donnant controleur
        VueConsole vue = new VueConsole(controleur);
        vue.demarrer(); //on lance l'application
    }
}
