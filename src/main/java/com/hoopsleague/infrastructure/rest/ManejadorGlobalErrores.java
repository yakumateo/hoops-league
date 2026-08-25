package com.hoopsleague.infrastructure.rest;

import com.hoopsleague.domain.shared.ExcepcionDeDominio;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.stream.Collectors;

/**
 * Único punto de traducción de excepciones a respuestas {@code application/problem+json} (RFC 7807).
 * El dominio solo nombra la violación con un {@code codigo} estable; aquí se decide el HTTP:
 * <ul>
 *   <li><b>409</b> cuando el estado actual del recurso impide la operación,</li>
 *   <li><b>422</b> cuando los datos son válidos pero rompen una regla de negocio,</li>
 *   <li><b>400</b> para fallas de formato,</li>
 *   <li><b>404</b> cuando el recurso no existe.</li>
 * </ul>
 * Nunca se devuelven stacktraces ni mensajes crudos de Spring.
 */
@RestControllerAdvice
class ManejadorGlobalErrores {

    /** Todas las violaciones de dominio comparten forma: llevan un {@code codigo} que fija el HTTP. */
    @ExceptionHandler(ExcepcionDeDominio.class)
    ResponseEntity<ProblemDetail> dominio(ExcepcionDeDominio ex) {
        HttpStatus estado = estadoPara(ex.codigo());
        return problema(estado, ex.codigo(), ex.getMessage());
    }

    /** Falla de validación de un @RequestBody: datos mal formados → 400. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> "%s: %s".formatted(e.getField(), e.getDefaultMessage()))
                .collect(Collectors.joining("; "));
        return problema(HttpStatus.BAD_REQUEST, "datos-invalidos",
                detalle.isBlank() ? "Datos inválidos" : detalle);
    }

    /** Cuerpo ilegible o con un valor de enum inválido (p. ej. una posición inexistente) → 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> cuerpoIlegible(HttpMessageNotReadableException ex) {
        return problema(HttpStatus.BAD_REQUEST, "datos-invalidos",
                "El cuerpo de la petición es inválido o está mal formado");
    }

    /** Parámetro o variable de ruta con tipo incorrecto (p. ej. un UUID mal escrito) → 400. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    ResponseEntity<ProblemDetail> tipoInvalido(MethodArgumentTypeMismatchException ex) {
        return problema(HttpStatus.BAD_REQUEST, "datos-invalidos",
                "El valor de '%s' no tiene el formato esperado".formatted(ex.getName()));
    }

    /** Red de seguridad: cualquier otra cosa es un 500 sin filtrar detalles internos. */
    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> inesperado(Exception ex) {
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "error-interno",
                "Ocurrió un error inesperado");
    }

    private ResponseEntity<ProblemDetail> problema(HttpStatus estado, String codigo, String detalle) {
        ProblemDetail cuerpo = ProblemDetail.forStatusAndDetail(estado, detalle);
        cuerpo.setTitle(titulo(codigo));
        cuerpo.setProperty("codigo", codigo);
        return ResponseEntity.status(estado).body(cuerpo);
    }

    private HttpStatus estadoPara(String codigo) {
        return switch (codigo) {
            case "datos-invalidos" -> HttpStatus.BAD_REQUEST;
            case "dorsal-ocupado", "roster-completo", "documento-ya-activo",
                 "conflicto-de-agenda", "transicion-no-permitida", "nombre-equipo-duplicado" -> HttpStatus.CONFLICT;
            case "roster-insuficiente", "equipos-identicos",
                 "fecha-en-el-pasado", "marcador-empatado" -> HttpStatus.UNPROCESSABLE_ENTITY;
            default -> codigo.endsWith("-no-encontrado")
                    ? HttpStatus.NOT_FOUND
                    : HttpStatus.UNPROCESSABLE_ENTITY;
        };
    }

    /** Título legible a partir del código: "dorsal-ocupado" → "Dorsal ocupado". */
    private String titulo(String codigo) {
        String texto = codigo.replace('-', ' ');
        return texto.substring(0, 1).toUpperCase() + texto.substring(1);
    }
}
