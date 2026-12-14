package com.duoc.gamer_events_web.controller;

import com.duoc.gamer_events_web.client.BackendClient;
import com.duoc.gamer_events_web.model.RegistroForm;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ConcurrentModel;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.client.HttpClientErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class RegistroControllerTest {

    private final BackendClient backend = mock(BackendClient.class);
    private final RegistroController controller = new RegistroController(backend);

    @Test
    void registraYManejaElCorreoDuplicado() {
        ConcurrentModel model = new ConcurrentModel();
        assertThat(controller.formulario(model)).isEqualTo("registro");
        assertThat(model.getAttribute("registroForm")).isInstanceOf(RegistroForm.class);

        RegistroForm form = new RegistroForm();
        assertThat(controller.registrar(form, new BeanPropertyBindingResult(form, "registroForm"))).isEqualTo("redirect:/login?registrado");

        doThrow(HttpClientErrorException.create(HttpStatus.CONFLICT, "Conflict", HttpHeaders.EMPTY, new byte[0], null))
                .when(backend).registrar(form);
        BeanPropertyBindingResult resultado = new BeanPropertyBindingResult(form, "registroForm");
        assertThat(controller.registrar(form, resultado)).isEqualTo("registro");
        assertThat(resultado.getFieldError("email").getDefaultMessage()).contains("Ya existe");
    }
}
