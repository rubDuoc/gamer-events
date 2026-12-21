package com.duoc.gamer_events.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

// Marca de una empresa: su publicidad se muestra en las secciones elegidas y en los eventos donde estara presente
@Entity
@Table(name = "marcas")
@Getter
@Setter
@NoArgsConstructor
public class Marca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Column(length = 300)
    private String descripcion;

    // Correo de la empresa duena de la marca (solo ella puede modificarla)
    @Column(length = 150)
    private String empresaEmail;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "marca_secciones", joinColumns = @JoinColumn(name = "marca_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "seccion", length = 20)
    private Set<Seccion> secciones = new HashSet<>();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "marca_eventos", joinColumns = @JoinColumn(name = "marca_id"),
            inverseJoinColumns = @JoinColumn(name = "evento_id"))
    private Set<Evento> eventos = new HashSet<>();

    public Marca(String nombre, String descripcion, String empresaEmail, Set<Seccion> secciones) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.empresaEmail = empresaEmail;
        this.secciones = new HashSet<>(secciones);
    }
}
