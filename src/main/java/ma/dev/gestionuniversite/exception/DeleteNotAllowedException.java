package ma.dev.gestionuniversite.exception;

/**
 * Exception métier lancée quand une suppression est impossible
 * à cause de dépendances (ex: filière avec des étudiants).
 */
public class DeleteNotAllowedException extends RuntimeException {
    public DeleteNotAllowedException(String message) {
        super(message);
    }
}
