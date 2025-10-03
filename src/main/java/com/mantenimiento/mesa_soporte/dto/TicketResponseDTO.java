/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.TicketResponseDTO
 *  com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 */
package com.mantenimiento.mesa_soporte.dto;

import com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket;
import com.mantenimiento.mesa_soporte.models.Ticket;
import java.time.LocalDateTime;

public class TicketResponseDTO {
    private Long id;
    private String titulo;
    private String descripcion;
    private CategoriaTicket categoria;
    private String estado;
    private String prioridad;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private String nombreUsuario;
    private Long usuarioId;
    private String nombreTecnico;
    private Long tecnicoId;

    public TicketResponseDTO() {
    }

    public TicketResponseDTO(Ticket ticket) {
        this.id = ticket.getId();
        this.titulo = ticket.getTitulo();
        this.descripcion = ticket.getDescripcion();
        this.categoria = ticket.getCategoria();
        this.estado = ticket.getEstado().name();
        this.prioridad = ticket.getPrioridad().name();
        this.fechaCreacion = ticket.getFechaCreacion();
        this.fechaActualizacion = ticket.getFechaActualizacion();
        if (ticket.getUsuario() != null) {
            this.nombreUsuario = ticket.getUsuario().getNombre();
            this.usuarioId = ticket.getUsuario().getId();
        }
        if (ticket.getAdmin() != null) {
            this.nombreTecnico = ticket.getAdmin().getNombre();
            this.tecnicoId = ticket.getAdmin().getId();
        }
    }

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return this.titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public CategoriaTicket getCategoria() {
        return this.categoria;
    }

    public void setCategoria(CategoriaTicket categoria) {
        this.categoria = categoria;
    }

    public String estado() {
        return this.estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPrioridad() {
        return this.prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    public LocalDateTime getFechaCreacion() {
        return this.fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return this.fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getNombreUsuario() {
        return this.nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public Long getUsuarioId() {
        return this.usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNombreTecnico() {
        return this.nombreTecnico;
    }

    public void setNombreTecnico(String nombreTecnico) {
        this.nombreTecnico = nombreTecnico;
    }

    public Long getTecnicoId() {
        return this.tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }
}

