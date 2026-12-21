package com.duoc.gamer_events.dto;

import com.duoc.gamer_events.dto.EmpresaDtos.MarcaPublica;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InicioResponseTest {

    @Test
    void guardaLosDatos() {
        List<MarcaPublica> marcas = List.of(new MarcaPublica("PixelForge", "Perifericos"));
        InicioResponse respuesta = new InicioResponse(List.of(), List.of(), marcas);
        assertThat(respuesta.marcas()).extracting(MarcaPublica::nombre).containsExactly("PixelForge");
        assertThat(respuesta).isEqualTo(new InicioResponse(List.of(), List.of(), marcas));
    }
}
