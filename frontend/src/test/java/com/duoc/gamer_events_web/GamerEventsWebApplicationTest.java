package com.duoc.gamer_events_web;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class GamerEventsWebApplicationTest {

    @Test
    void mainIniciaLaAplicacion() {
        try (MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            GamerEventsWebApplication.main(new String[]{});
            spring.verify(() -> SpringApplication.run(GamerEventsWebApplication.class));
        }
    }
}
