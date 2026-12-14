package com.duoc.gamer_events;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

// El metodo main arranca Spring Boot con la clase de la aplicacion
class GamerEventsApplicationTest {

    @Test
    void mainIniciaLaAplicacion() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            GamerEventsApplication.main(new String[]{"--prueba"});
            spring.verify(() -> SpringApplication.run(GamerEventsApplication.class, "--prueba"));
        }
    }
}
