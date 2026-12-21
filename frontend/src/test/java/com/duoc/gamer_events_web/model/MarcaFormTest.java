package com.duoc.gamer_events_web.model;

import com.duoc.gamer_events_web.client.Respuestas;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MarcaFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validaNombreDescripcionYSecciones() {
        MarcaForm form = new MarcaForm();
        form.setNombre("");
        form.setDescripcion("x".repeat(301));
        form.setSecciones(List.of("PORTADA"));
        assertThat(validator.validate(form)).extracting(v -> v.getPropertyPath().toString().replaceAll("\\[.*", ""))
                .containsOnly("nombre", "descripcion", "secciones");
        form.setNombre("PixelForge");
        form.setDescripcion("Perifericos");
        form.setSecciones(List.of("INICIO", "EVENTOS"));
        assertThat(validator.validate(form)).isEmpty();
    }

    @Test
    void seCargaDesdeUnaMarcaYSeEnviaComoPeticion() {
        MarcaForm form = MarcaForm.de(new Respuestas.Marca(1L, "PixelForge", "Perifericos", List.of("INICIO"),
                List.of(new Respuestas.EventoResumen(3L, "LAN Party"))));
        assertThat(form.getEventos()).containsExactly(3L);
        assertThat(form.aPeticion()).containsEntry("nombre", "PixelForge").containsEntry("secciones", List.of("INICIO"))
                .containsEntry("eventos", List.of(3L));
        form.setSecciones(null);
        form.setEventos(null);
        Map<String, Object> peticion = form.aPeticion();
        assertThat(peticion).containsEntry("secciones", List.of()).containsEntry("eventos", List.of());
    }
}
