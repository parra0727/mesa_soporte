/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.dto.CrearTicketDTO
 */
package com.mantenimiento.mesa_soporte.dto;

public class CrearTicketDTO {
    private String titulo;
    private String descripcion;
    private Long usuarioId;

    public CrearTicketDTO() {
    }

    public CrearTicketDTO(String titulo, String descripcion, Long usuarioId) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.usuarioId = usuarioId;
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

    public Long getUsuarioId() {
        return this.usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String toString() {
        return "CrearTicketDTO{titulo='" + this.titulo + "', descripcion='" + this.descripcion + "', usuarioId=" + this.usuarioId + "}";
    }
}

