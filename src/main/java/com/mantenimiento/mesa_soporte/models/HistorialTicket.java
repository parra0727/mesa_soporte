/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.HistorialTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.Table
 */
package com.mantenimiento.mesa_soporte.models;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Ticket;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="historial_tickets")
public class HistorialTicket {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="ticket_id", nullable=false)
    private Ticket ticket;
    @ManyToOne
    @JoinColumn(name="admin_id")
    private Administrador administrador;
    @Column(nullable=false)
    private String accion;
    @Column(name="estado_anterior")
    private String estadoAnterior;
    @Column(name="estado_nuevo")
    private String estadoNuevo;
    @Column(columnDefinition="TEXT")
    private String comentario;
    @Column(nullable=false)
    private LocalDateTime fecha = LocalDateTime.now();

    public HistorialTicket() {
    }

    public HistorialTicket(Ticket ticket, Administrador administrador, String accion) {
        this();
        this.ticket = ticket;
        this.administrador = administrador;
        this.accion = accion;
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ticket getTicket() {
        return this.ticket;
    }

    public void setTicket(Ticket ticket) {
        this.ticket = ticket;
    }

    public Administrador getAdministrador() {
        return this.administrador;
    }

    public void setAdministrador(Administrador administrador) {
        this.administrador = administrador;
    }

    public String getAccion() {
        return this.accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getEstadoAnterior() {
        return this.estadoAnterior;
    }

    public void setEstadoAnterior(String estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public String getEstadoNuevo() {
        return this.estadoNuevo;
    }

    public void setEstadoNuevo(String estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getComentario() {
        return this.comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDateTime getFecha() {
        return this.fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}

