/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mantenimiento.mesa_soporte.models.Usuarios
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
@Table(name="usuarios")
public class Usuarios {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private long id;
    @Column(name="nombre", length=40, nullable=false)
    private String nombre;
    @Column(name="email", length=100, nullable=false, unique=true)
    private String email;
    @Column(name="telefono", length=10, nullable=false, unique=true)
    private String telefono;
    @Column(name="ciudad", length=50, nullable=true)
    private String ciudad;
    @Column(name="paswword", nullable=false)
    private String password;

    public Usuarios() {
    }

    public Usuarios(String nombre, String email, String telefono, String ciudad, String password) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
        this.ciudad = ciudad;
        this.password = password;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String paswword) {
        this.password = paswword;
    }

    public String getCiudad() {
        return this.ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = ciudad;
    }

    public String getTelefono() {
        return this.telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombre() {
        return this.nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String toString() {
        return "Usuarios{id=" + this.id + ", nombre='" + this.nombre + "', email='" + this.email + "', telefono='" + this.telefono + "', ciudad='" + this.ciudad + "', paswword='" + this.password + "'}";
    }
}

