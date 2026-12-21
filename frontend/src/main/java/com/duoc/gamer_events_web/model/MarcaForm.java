package com.duoc.gamer_events_web.model;

import com.duoc.gamer_events_web.client.Respuestas;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Formulario de la empresa para publicar una marca: informacion, secciones donde se muestra y eventos donde estara
@Getter
@Setter
@NoArgsConstructor
public class MarcaForm {

    @NotBlank(message = "El nombre de la marca es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    private String nombre;

    @Size(max = 300, message = "La descripcion no puede superar 300 caracteres")
    private String descripcion;

    private List<@Pattern(regexp = "INICIO|EVENTOS", message = "Seccion no valida") String> secciones = new ArrayList<>();

    private List<Long> eventos = new ArrayList<>();

    // Carga una marca existente para editarla
    public static MarcaForm de(Respuestas.Marca marca) {
        MarcaForm form = new MarcaForm();
        form.setNombre(marca.nombre());
        form.setDescripcion(marca.descripcion());
        form.setSecciones(new ArrayList<>(marca.secciones()));
        form.setEventos(new ArrayList<>(marca.eventos().stream().map(Respuestas.EventoResumen::id).toList()));
        return form;
    }

    public Map<String, Object> aPeticion() {
        Map<String, Object> peticion = new LinkedHashMap<>();
        peticion.put("nombre", nombre);
        peticion.put("descripcion", descripcion);
        peticion.put("secciones", secciones == null ? List.of() : secciones);
        peticion.put("eventos", eventos == null ? List.of() : eventos);
        return peticion;
    }
}
