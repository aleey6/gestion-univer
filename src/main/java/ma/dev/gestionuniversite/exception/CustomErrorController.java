package ma.dev.gestionuniversite.exception;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Remplace la page Whitelabel — retourne JSON (plus de Thymeleaf).
 * Les erreurs 404/500 sont affichées par Svelte côté client.
 */
@RestController
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<?> handleError(HttpServletRequest request) {
        Object statusObj = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = (statusObj != null) ? Integer.parseInt(statusObj.toString()) : 500;

        Object messageObj = request.getAttribute(RequestDispatcher.ERROR_MESSAGE);
        String message = (messageObj != null && !messageObj.toString().isEmpty())
                ? messageObj.toString() : "Erreur interne";

        return ResponseEntity.status(status).body(Map.of(
            "error",  message,
            "code",   status,
            "path",   request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI) != null
                      ? request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI).toString()
                      : ""
        ));
    }
}
