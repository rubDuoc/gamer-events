package com.duoc.gamer_events.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RolTest {

    @Test
    void existenLosDosRoles() {
        assertThat(Rol.values()).containsExactly(Rol.USER, Rol.ADMIN, Rol.EMPRESA);
        assertThat(Rol.valueOf("ADMIN")).isEqualTo(Rol.ADMIN);
    }
}
