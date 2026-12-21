package com.duoc.gamer_events.controller.api;

import com.duoc.gamer_events.dto.ErrorResponse;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

// Los errores se responden en JSON sin exponer detalles internos
class ApiExceptionHandlerTest {

    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test
    void credencialesInvalidasNoRevelanSiLaCuentaExiste() {
        ResponseEntity<ErrorResponse> r = handler.credencialesInvalidas(new BadCredentialsException("clave mala"));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(r.getBody().error()).isEqualTo("Correo o contraseña incorrectos");
    }

    @Test
    void validacionDevuelveElPrimerErrorDeCadaCampo() throws Exception {
        BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(new Object(), "form");
        resultado.addError(new FieldError("form", "email", "Correo invalido"));
        resultado.addError(new FieldError("form", "email", "Otro error"));
        MethodParameter parametro = new MethodParameter(Object.class.getMethod("toString"), -1);
        ResponseEntity<ErrorResponse> r = handler.validacion(new MethodArgumentNotValidException(parametro, resultado));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(r.getBody().detalles()).containsExactlyEntriesOf(java.util.Map.of("email", "Correo invalido"));
    }

    @Test
    void otrosErroresConocidos() {
        assertThat(handler.archivoInvalido(new MissingServletRequestPartException("archivo")).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(handler.jsonInvalido(new HttpMessageNotReadableException("x", new MockHttpInputMessage(new byte[0])))
                .getBody().error()).contains("JSON");
        assertThat(handler.estado(new ResponseStatusException(HttpStatus.CONFLICT, "Duplicado")).getBody())
                .isEqualTo(new ErrorResponse(409, "Duplicado"));
    }

    @Test
    void parametroAusenteOInvalidoEsUnErrorDelCliente() {
        assertThat(handler.parametroInvalido(new org.springframework.web.bind.MissingServletRequestParameterException(
                "seccion", "Seccion")).getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void unErrorInesperadoNoMuestraElDetalleInterno() {
        ResponseEntity<ErrorResponse> r = handler.inesperado(new IllegalStateException("SQL: select * from usuarios"));
        assertThat(r.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(r.getBody().error()).isEqualTo("Error interno del servidor").doesNotContain("SQL");
    }
}
