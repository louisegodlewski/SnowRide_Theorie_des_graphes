package fr.ece.snowride.exception;

/**
 * Exception levee quand une donnee est invalide.
 */
public class DonneeInvalideException extends IllegalArgumentException { // herite de IllegalArgumentException = invalide
    public DonneeInvalideException(String message) {
        super(message);
    } //appelle constructeur
}
