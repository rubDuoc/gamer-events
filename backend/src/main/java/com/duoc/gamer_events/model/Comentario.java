package com.duoc.gamer_events.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDateTime;

// Comentario de un usuario sobre un evento
@Entity
@Table(name = "comentarios")
@Getter
@NoArgsConstructor
public class Comentario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Evento evento;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Usuario usuario;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(nullable = false)
    private LocalDateTime fecha;

    // Moderacion: un ADMIN puede ocultar un comentario ofensivo o ilegal (deja de mostrarse en el evento)
    @Setter
    @Column(nullable = false)
    private boolean oculto;

    @Setter
    @Column(length = 200)
    private String motivoModeracion;

    public Comentario(Evento evento, Usuario usuario, String texto) {
        this.evento = evento;
        this.usuario = usuario;
        this.texto = texto;
        this.fecha = LocalDateTime.now();
    }
}
