package com.duoc.gamer_events_web.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class EventoFormTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void convierteElFormularioEnLaPeticionDeLaApi() {
        EventoForm form = new EventoForm();
        form.setNombre("Copa Gamer");
        form.setCategoria("Torneo");
        form.setFecha(LocalDate.of(2027, 1, 10));
        form.setHora(LocalTime.of(18, 30));
        form.setUbicacion("Santiago");
        form.setDireccion("Av. Matta 123");
        form.setDescripcion("Torneo abierto para toda la comunidad");
        form.setOrganizadores(" Club A , , Club B ");
        form.setEstacionamiento(true);
        Map<String, Object> peticion = form.aPeticion();
        assertThat(peticion.get("fecha")).isEqualTo("2027-01-10");
        assertThat(peticion.get("hora")).isEqualTo("18:30");
        assertThat(peticion.get("organizadores")).isEqualTo(List.of("Club A", "Club B"));
        assertThat(peticion.get("expositores")).isEqualTo(List.of());
        assertThat(peticion.get("estacionamiento")).isEqualTo(true);
        assertThat(validator.validate(form)).isEmpty();
    }

    @Test
    void sinFechaNiHoraYConDatosInvalidos() {
        EventoForm form = new EventoForm();
        form.setUbicacion("<script>");
        Map<String, Object> peticion = form.aPeticion();
        assertThat(peticion.get("fecha")).isNull();
        assertThat(peticion.get("hora")).isNull();
        assertThat(validator.validate(form)).isNotEmpty();
        assertThat(EventoForm.CATEGORIAS).contains("Torneo", "Taller");
    }
}
