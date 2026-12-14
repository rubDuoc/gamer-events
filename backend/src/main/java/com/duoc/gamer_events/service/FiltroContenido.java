package com.duoc.gamer_events.service;

import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// Detecta lenguaje ofensivo o contenido ilegal en los comentarios antes de publicarlos.
// Compara PALABRAS completas (no fragmentos), para no bloquear textos legitimos que contienen
// una palabra prohibida dentro de otra (por ejemplo "computadora" o "disputa").
@Component
public class FiltroContenido {

    // Insultos y lenguaje ofensivo
    private static final Set<String> PALABRAS = Set.of(
            "idiota", "imbecil", "estupido", "estupida", "tarado", "tarada", "weon", "weona", "aweonao",
            "conchetumare", "ctm", "culiao", "maricon", "puta", "puto", "mierda", "basura");

    // Contenido ilegal: frases de dos o mas palabras
    private static final List<List<String>> FRASES = List.of(
            List.of("venta", "de", "drogas"), List.of("vendo", "drogas"), List.of("vendo", "cuentas"),
            List.of("cuentas", "robadas"), List.of("tarjetas", "clonadas"), List.of("descarga", "pirata"),
            List.of("juegos", "piratas"), List.of("crack", "del", "juego"));

    // Reemplazos tipicos para evadir filtros (por ejemplo "1d10t4")
    private static final Map<Character, Character> REEMPLAZOS = Map.of(
            '0', 'o', '1', 'i', '3', 'e', '4', 'a', '5', 's', '@', 'a', '$', 's');

    public boolean esInapropiado(String texto) {
        if (texto == null || texto.isBlank()) {
            return false;
        }
        List<String> palabras = Arrays.asList(normalizar(texto).split("[^a-z]+"));
        return palabras.stream().anyMatch(PALABRAS::contains)
                || FRASES.stream().anyMatch(frase -> Collections.indexOfSubList(palabras, frase) >= 0);
    }

    // Minusculas, sin tildes y con los reemplazos de numeros y simbolos por letras
    static String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.chars()
                .mapToObj(c -> String.valueOf(REEMPLAZOS.getOrDefault((char) c, (char) c)))
                .collect(Collectors.joining());
    }
}
