
package es.safareyes.swapclosetmarlo.errores;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PerfilNoEncontrado.class)
    public ResponseEntity<ErrorResponse> handleNoEncontrado(
            PerfilNoEncontrado ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Recurso no encontrado",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }


    // Error de categoría no encontrada
    @ExceptionHandler(CategoriaNoEncontrada.class)
    public ResponseEntity<ErrorResponse> handleCategoriaNoEncontrada(
            CategoriaNoEncontrada ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Categoría no encontrada",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    // Error de mensaje no encontrado
    @ExceptionHandler(MensajesNoEncontrado.class)
    public ResponseEntity<ErrorResponse> handleMensajesNoEncontrado(
            MensajesNoEncontrado ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Mensaje no encontrado",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }



    //Error de Prenda
    @ExceptionHandler(PrendaNoEncontrada.class)
    public ResponseEntity<ErrorResponse> handlePrendaNoEncontrada(
            PrendaNoEncontrada ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Prenda no encontrada",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    @ExceptionHandler(SolicitudesNoEncontrada.class)
    public ResponseEntity<ErrorResponse> handleSolicitudesNoEncontrada(
            SolicitudesNoEncontrada ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Solicitud no encontrada",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ValoracionesNoEncontrada.class)
    public ResponseEntity<ErrorResponse> manejarValoracionNoEncontrada(
            ValoracionesNoEncontrada ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Valoración no encontrada",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    @ExceptionHandler(UsuarioNoEncontrado.class)
    public ResponseEntity<ErrorResponse> manejarUsuarioNoEncontrado(
            UsuarioNoEncontrado ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.NOT_FOUND.value(),
                "Usuario no encontrado",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }


    //Regla de negocio 4 RN-04
    @ExceptionHandler(ConflictoSolicitud.class)
    public ResponseEntity<ErrorResponse> handleConflictoSolicitud(
            ConflictoSolicitud ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Conflicto en la solicitud",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                //Aqui el httpStatusConflict representa el codigo http 409
                .status(HttpStatus.CONFLICT)
                .body(error);
    }


    @ExceptionHandler(SolicitudNoValida.class)
    public ResponseEntity<ErrorResponse> handleSolicitudNoValida(
            SolicitudNoValida ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                //Aqui el error 422 Unprocessable_Entity
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Solicitud no válida",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(error);
    }

    // Error de autorización de una prenda (403)
    @ExceptionHandler(PrendaNoAutorizada.class)
    public ResponseEntity<ErrorResponse> handlePrendaNoAutorizada(
            PrendaNoAutorizada ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FORBIDDEN.value(),
                "Acceso denegado",
                ex.getMessage(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(error);
    }


    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> handleValidacion(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {

        ErrorResponse error = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Error de validación",
                "Debes tener al menos 16 años",
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

}
