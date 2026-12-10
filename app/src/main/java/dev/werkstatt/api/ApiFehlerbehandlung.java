package dev.werkstatt.api;

import dev.werkstatt.leistung.LeistungNichtGefundenException;
import dev.werkstatt.leistung.NameBereitsVergebenException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Fehlerantworten der REST-API als ProblemDetail (RFC 9457).
 * Feldfehler stehen in der Eigenschaft {@code errors} (Feldname → Meldung).
 */
@RestControllerAdvice(basePackageClasses = ApiFehlerbehandlung.class)
public class ApiFehlerbehandlung extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> fehler = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fehler.merge(fe.getField(), fe.getDefaultMessage(), (a, b) -> a + " " + b);
        }
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Die Eingaben sind ungültig.");
        problem.setTitle("Validierungsfehler");
        problem.setProperty("errors", fehler);
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(LeistungNichtGefundenException.class)
    ProblemDetail nichtGefunden(LeistungNichtGefundenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Nicht gefunden");
        return problem;
    }

    @ExceptionHandler(NameBereitsVergebenException.class)
    ProblemDetail nameVergeben(NameBereitsVergebenException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Name bereits vergeben");
        problem.setProperty("errors", Map.of("name", ex.getMessage()));
        return problem;
    }
}
