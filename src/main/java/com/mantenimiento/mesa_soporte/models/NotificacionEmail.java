/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.NotificacionEmail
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
@Table(name="notificaciones_email")
public class NotificacionEmail {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name="ticket_id", nullable=false)
    private Ticket ticket;
    @Column(nullable=false)
    private String destinatario;
    @Column(nullable=false)
    private String asunto;
    @Column(columnDefinition="TEXT", nullable=false)
    private String contenido;
    @Column(nullable=false)
    private String tipo;
    @Column(nullable=false)
    private Boolean enviado = false;
    @Column(name="fecha_creacion", nullable=false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();
    @Column(name="fecha_envio")
    private LocalDateTime fechaEnvio;
    @Column(name="error_mensaje")
    private String errorMensaje;
    @Column(name="intentos_envio")
    private Integer intentosEnvio = 0;

    public NotificacionEmail() {
    }

    public NotificacionEmail(Ticket ticket, String destinatario, String asunto, String contenido, String tipo) {
        this();
        this.ticket = ticket;
        this.destinatario = destinatario;
        this.asunto = asunto;
        this.contenido = contenido;
        this.tipo = tipo;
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

    public String getDestinatario() {
        return this.destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getAsunto() {
        return this.asunto;
    }

    public void setAsunto(String asunto) {
        this.asunto = asunto;
    }

    public String getContenido() {
        return this.contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getTipo() {
        return this.tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Boolean getEnviado() {
        return this.enviado;
    }

    public void setEnviado(Boolean enviado) {
        this.enviado = enviado;
    }

    public LocalDateTime getFechaCreacion() {
        return this.fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaEnvio() {
        return this.fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public String getErrorMensaje() {
        return this.errorMensaje;
    }

    public void setErrorMensaje(String errorMensaje) {
        this.errorMensaje = errorMensaje;
    }

    public Integer getIntentosEnvio() {
        return this.intentosEnvio;
    }

    public void setIntentosEnvio(Integer intentosEnvio) {
        this.intentosEnvio = intentosEnvio;
    }

    public void marcarComoEnviado() {
        this.enviado = true;
        this.fechaEnvio = LocalDateTime.now();
    }

    public void registrarError(String error) {
        this.errorMensaje = error;
        Integer n = this.intentosEnvio;
        this.intentosEnvio = this.intentosEnvio + 1;
    }
}

