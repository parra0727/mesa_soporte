/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Administrador
 *  com.mantenimiento.mesa_soporte.models.NotificacionEmail
 *  com.mantenimiento.mesa_soporte.models.Ticket
 *  com.mantenimiento.mesa_soporte.repositories.NotificacionEmailRepository
 *  com.mantenimiento.mesa_soporte.services.EmailService
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.mail.SimpleMailMessage
 *  org.springframework.mail.javamail.JavaMailSender
 *  org.springframework.stereotype.Service
 */
package com.mantenimiento.mesa_soporte.services;

import com.mantenimiento.mesa_soporte.models.Administrador;
import com.mantenimiento.mesa_soporte.models.NotificacionEmail;
import com.mantenimiento.mesa_soporte.models.Ticket;
import com.mantenimiento.mesa_soporte.repositories.NotificacionEmailRepository;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    @Autowired
    private NotificacionEmailRepository notificacionRepository;
    private static final String FROM_EMAIL = "abrahamparra2707@gmail.com";

    public void notificarCambioEstado(Ticket ticket, String estadoAnterior, String estadoNuevo) {
        String asunto = "Ticket #" + ticket.getId() + " - Cambio de Estado";
        String contenido = String.format("Hola %s,\n\nTu ticket #%d ha cambiado de estado:\n\nEstado anterior: %s\nEstado nuevo: %s\n\nT\u00edtulo: %s\nCategor\u00eda: %s\n\nPuedes ver m\u00e1s detalles en tu panel de usuario.\n\nSaludos,\nEquipo de Soporte", ticket.getUsuario().getNombre(), ticket.getId(), this.traducirEstado(estadoAnterior), this.traducirEstado(estadoNuevo), ticket.getTitulo(), this.traducirCategoria(String.valueOf(ticket.getCategoria())));
        this.enviarEmail(ticket, asunto, contenido, "CAMBIO_ESTADO");
    }

    public void notificarAsignacion(Ticket ticket, Administrador admin) {
        String asunto = "Ticket #" + ticket.getId() + " - Asignado a Soporte";
        String contenido = String.format("Hola %s,\n\nTu ticket #%d ha sido asignado a nuestro equipo de soporte.\n\nAgente asignado: %s\nT\u00edtulo: %s\nCategor\u00eda: %s\nPrioridad: %s\n\nPronto recibir\u00e1s una respuesta.\n\nSaludos,\nEquipo de Soporte", ticket.getUsuario().getNombre(), ticket.getId(), admin.getNombre(), ticket.getTitulo(), this.traducirCategoria(String.valueOf(ticket.getCategoria())), this.traducirPrioridad(String.valueOf(ticket.getPrioridad())));
        this.enviarEmail(ticket, asunto, contenido, "ASIGNACION");
    }

    public void enviarRespuestaAdmin(Ticket ticket, String comentario) {
        String asunto = "Ticket #" + ticket.getId() + " - Respuesta de Soporte";
        String contenido = String.format("Hola %s,\nHas recibido una respuesta a tu ticket #%d:\n\n---\n%s\n---\n\nT\u00edtulo: %s\nEstado: %s\n\nSi tienes m\u00e1s preguntas, responde a este correo o accede a tu panel.\n\nSaludos,\nEquipo de Soporte", ticket.getUsuario().getNombre(), ticket.getId(), comentario, ticket.getTitulo(), this.traducirEstado(String.valueOf(ticket.getEstado())));
        this.enviarEmail(ticket, asunto, contenido, "RESPUESTA_ADMIN");
    }

    public void notificarCierre(Ticket ticket, String motivoCierre) {
        String asunto = "Ticket #" + ticket.getId() + " - Cerrado";
        String contenido = String.format("Hola %s,\n\nTu ticket #%d ha sido cerrado.\n\nT\u00edtulo: %s\nMotivo de cierre: %s\nFecha de cierre: %s\n\nSi necesitas reabrir este caso o tienes m\u00e1s consultas, no dudes en crear un nuevo ticket.\n\nGracias por utilizar nuestro servicio.\n\nSaludos,\nEquipo de Soporte", ticket.getUsuario().getNombre(), ticket.getId(), ticket.getTitulo(), motivoCierre, DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").format(ticket.getFechaActualizacion()));
        this.enviarEmail(ticket, asunto, contenido, "CIERRE");
    }

    private void enviarEmail(Ticket ticket, String asunto, String contenido, String tipo) {
        block2: {
            try {
                NotificacionEmail notificacion = new NotificacionEmail(ticket, ticket.getUsuario().getEmail(), asunto, contenido, tipo);
                this.notificacionRepository.save((Object)notificacion);
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(FROM_EMAIL);
                message.setTo(ticket.getUsuario().getEmail());
                message.setSubject(asunto);
                message.setText(contenido);
                this.mailSender.send(message);
                notificacion.marcarComoEnviado();
                this.notificacionRepository.save((Object)notificacion);
                System.out.println("\u2705 Email enviado: " + asunto);
            }
            catch (Exception e) {
                System.err.println("\u274c Error al enviar email: " + e.getMessage());
                NotificacionEmail notificacion = this.notificacionRepository.findByTicketOrderByFechaCreacionDesc(ticket).stream().findFirst().orElse(null);
                if (notificacion == null) break block2;
                notificacion.registrarError(e.getMessage());
                this.notificacionRepository.save((Object)notificacion);
            }
        }
    }

    public void reintentarEnviosFallidos() {
        List emailsPendientes = this.notificacionRepository.findByEnviadoFalseAndIntentosEnvioLessThan(Integer.valueOf(3));
        for (NotificacionEmail notif : emailsPendientes) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(FROM_EMAIL);
                message.setTo(notif.getDestinatario());
                message.setSubject(notif.getAsunto());
                message.setText(notif.getContenido());
                this.mailSender.send(message);
                notif.marcarComoEnviado();
                this.notificacionRepository.save((Object)notif);
                System.out.println("\u2705 Reintento exitoso: " + notif.getAsunto());
            }
            catch (Exception e) {
                notif.registrarError(e.getMessage());
                this.notificacionRepository.save((Object)notif);
                System.err.println("\u274c Reintento fallido: " + e.getMessage());
            }
        }
    }

    private String traducirEstado(String estado) {
        return switch (estado) {
            case "ABIERTO" -> "Abierto";
            case "EN_PROCESO" -> "En Proceso";
            case "ESPERANDO_USUARIO" -> "Esperando Respuesta";
            case "RESUELTO" -> "Resuelto";
            case "CERRADO" -> "Cerrado";
            default -> estado;
        };
    }

    private String traducirCategoria(String categoria) {
        return switch (categoria) {
            case "CASO_1" -> "Consulta FAQ";
            case "CASO_2" -> "Problema de Software";
            case "CASO_3" -> "Problema de Hardware";
            default -> categoria;
        };
    }

    private String traducirPrioridad(String prioridad) {
        return switch (prioridad) {
            case "BAJA" -> "Baja";
            case "MEDIA" -> "Media";
            case "ALTA" -> "Alta";
            default -> prioridad;
        };
    }
}

