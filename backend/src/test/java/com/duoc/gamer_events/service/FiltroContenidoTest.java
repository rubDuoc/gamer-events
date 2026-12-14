package com.duoc.gamer_events.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

// El filtro debe rechazar lo ofensivo o ilegal SIN discriminar textos legitimos (sesgo del filtro)
class FiltroContenidoTest {

    private final FiltroContenido filtro = new FiltroContenido();

    @ParameterizedTest
    @ValueSource(strings = {"Eres un idiota", "IMBÉCIL", "que weon mas lento", "1d10t4", "esto es una mierda",
            "Vendo cuentas de Valorant", "link de descarga pirata aqui", "venta de drogas en el evento"})
    void rechazaLenguajeOfensivoYContenidoIlegal(String texto) {
        assertThat(filtro.esInapropiado(texto)).isTrue();
    }

    // Palabras que CONTIENEN una palabra prohibida pero son legitimas: no se deben bloquear
    @ParameterizedTest
    @ValueSource(strings = {"Llevare mi computadora al torneo", "Hubo una disputa sana en la final",
            "Me encanto el evento", "La cuenta regresiva empieza a las 10", "Gran trabajo del equipo de Concepcion",
            "Vendo entradas oficiales a precio normal", "Felicitaciones a todas y todos los jugadores"})
    void noBloqueaTextosLegitimos(String texto) {
        assertThat(filtro.esInapropiado(texto)).isFalse();
    }

    @Test
    void textoVacioONuloNoEsInapropiado() {
        assertThat(filtro.esInapropiado(null)).isFalse();
        assertThat(filtro.esInapropiado("   ")).isFalse();
    }

    @Test
    void normalizaTildesMayusculasYNumeros() {
        assertThat(FiltroContenido.normalizar("ÉSTÚP1D0 $")).isEqualTo("estupido s");
    }
}
