/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket
 *  com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.models.Usuarios
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.EnumType
 *  jakarta.persistence.Enumerated
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.JoinColumn
 *  jakarta.persistence.ManyToOne
 *  jakarta.persistence.Table
 */
package com.mantenimiento.mesa_soporte.models;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.Enums.CategoriaTicket;
import com.mantenimiento.mesa_soporte.models.Enums.EstadoTicket;
import com.mantenimiento.mesa_soporte.models.Enums.PrioridadTicket;
import com.mantenimiento.mesa_soporte.models.Usuarios;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name="tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="titulo", length=200, nullable=false)
    private String titulo;
    @Column(name="descripcion", columnDefinition="TEXT", nullable=false)
    private String descripcion;
    @Enumerated(value=EnumType.STRING)
    @Column(name="categoria", nullable=false)
    private CategoriaTicket categoria;
    @Enumerated(value=EnumType.STRING)
    @Column(name="estado", nullable=false)
    private EstadoTicket estado;
    @Enumerated(value=EnumType.STRING)
    @Column(name="prioridad", nullable=false)
    private PrioridadTicket prioridad;
    @Column(name="fecha_creacion", nullable=false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    @Column(name="fecha_actualizacion")
    private LocalDateTime fechaActualizacion;
    @ManyToOne
    @JoinColumn(name="usuario_id", nullable=false)
    private Usuarios usuario;
    @ManyToOne
    @JoinColumn(name="admin_asignado_id")
    private Administrador adminAsignado;
    @Column(name="fecha_asignacion")
    private LocalDateTime fechaAsignacion;
    @Column(name="comentario_admin", columnDefinition="TEXT")
    private String comentarioAdmin;
    @Column(name="fecha_resolucion")
    private LocalDateTime fechaResolucion;

    public Ticket() {
        this.estado = EstadoTicket.ABIERTO;
        this.categoria = CategoriaTicket.SIN_CLASIFICAR;
        this.prioridad = PrioridadTicket.MEDIA;
    }

    public Ticket(String titulo, String descripcion, Usuarios usuario) {
        this();
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.usuario = usuario;
    }

    public Administrador getAdmin() {
        return this.adminAsignado;
    }

    public void setAdmin(Administrador adminAsignado) {
        this.adminAsignado = adminAsignado;
    }

    public LocalDateTime getFechaActualizacion() {
        return this.fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Usuarios getUsuario() {
        return this.usuario;
    }

    public void setUsuario(Usuarios usuario) {
        this.usuario = usuario;
    }

    public LocalDateTime getFechaCreacion() {
        return this.fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public PrioridadTicket getPrioridad() {
        return this.prioridad;
    }

    public void setPrioridad(PrioridadTicket prioridad) {
        this.prioridad = prioridad;
    }

    public EstadoTicket getEstado() {
        return this.estado;
    }

    public void setEstado(EstadoTicket estado) {
        this.estado = estado;
    }

    public CategoriaTicket getCategoria() {
        return this.categoria;
    }

    public void setCategoria(CategoriaTicket categoria) {
        this.categoria = categoria;
    }

    public String getDescripcion() {
        return this.descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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

    public LocalDateTime getFechaAsignacion() {
        return this.fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }

    public String getComentarioAdmin() {
        return this.comentarioAdmin;
    }

    public void setComentarioAdmin(String comentarioAdmin) {
        this.comentarioAdmin = comentarioAdmin;
    }

    public LocalDateTime getFechaResolucion() {
        return this.fechaResolucion;
    }

    public void setFechaResolucion(LocalDateTime fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public String toString() {
        return "Ticket{id=" + this.id + ", titulo='" + this.titulo + "', descripcion='" + this.descripcion + "', categoria=" + String.valueOf(this.categoria) + ", estado=" + String.valueOf(this.estado) + ", prioridad=" + String.valueOf(this.prioridad) + ", fechaCreacion=" + String.valueOf(this.fechaCreacion) + ", fechaActualizacion=" + String.valueOf(this.fechaActualizacion) + ", usuario=" + String.valueOf(this.usuario) + ", adminAsignado=" + String.valueOf(this.adminAsignado) + ", fechaAsignacion=" + String.valueOf(this.fechaAsignacion) + ", comentarioAdmin='" + this.comentarioAdmin + "', fechaResolucion=" + String.valueOf(this.fechaResolucion) + "}";
    }
}

