package ma.dev.gestionuniversite.exception;

/**
 * Exception métier lancée quand une entité est introuvable.
 */
public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) {
        super(message);
    }
}
