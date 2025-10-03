/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.FAQ
 *  jakarta.persistence.Column
 *  jakarta.persistence.Entity
 *  jakarta.persistence.GeneratedValue
 *  jakarta.persistence.GenerationType
 *  jakarta.persistence.Id
 *  jakarta.persistence.Table
 */
package com.mantenimiento.mesa_soporte.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="faqs")
public class FAQ {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private long id;
    @Column(name="pregunta", length=300, nullable=false)
    private String pregunta;
    @Column(name="respuesta", columnDefinition="TEXT", nullable=false)
    private String respuesta;
    @Column(name="categoria", length=50)
    private String categoria;
    @Column(name="palabras_clave", length=500)
    private String palabrasClave;
    @Column(name="veces_vista", nullable=false)
    private int vecesVista = 0;

    public FAQ() {
    }

    public FAQ(String pregunta, String respuesta, String categoria, String palabrasClave) {
        this.pregunta = pregunta;
        this.respuesta = respuesta;
        this.categoria = categoria;
        this.palabrasClave = palabrasClave;
    }

    public String getRespuesta() {
        return this.respuesta;
    }

    public void setRespuesta(String respuesta) {
        this.respuesta = respuesta;
    }

    public String getPregunta() {
        return this.pregunta;
    }

    public void setPregunta(String pregunta) {
        this.pregunta = pregunta;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCategoria() {
        return this.categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getPalabrasClave() {
        return this.palabrasClave;
    }

    public void setPalabrasClave(String palabrasClave) {
        this.palabrasClave = palabrasClave;
    }

    public int getVecesVista() {
        return this.vecesVista;
    }

    public void setVecesVista(int vecesVista) {
        this.vecesVista = vecesVista;
    }

    public void incrementarVistas() {
        ++this.vecesVista;
    }

    public String toString() {
        return "FAQ{id=" + this.id + ", pregunta='" + this.pregunta + "', respuesta='" + this.respuesta + "', categoria='" + this.categoria + "', palabrasClave='" + this.palabrasClave + "', vecesVista=" + this.vecesVista + "}";
    }
}

