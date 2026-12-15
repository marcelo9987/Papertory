package org.marcesoft.backend.papertory.modelo;

import jakarta.persistence.*;
import org.hibernate.annotations.Type;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuario;
import org.marcesoft.backend.papertory.modelo.enums.RolUsuarioType;

import java.util.Objects;

/**
 * Entidad que representa a un usuario del sistema Papertory.
 * Los usuarios con historial de movimientos no se borran físicamente:
 * se anonimizan y desactivan ({@code activo = false}).
 */
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "correo", nullable = false, unique = true, length = 254)
    private String correo;

    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    @Type(RolUsuarioType.class)
    @Column(name = "rol", nullable = false, columnDefinition = "usuario_rol")
    private RolUsuario rol = RolUsuario.OPERADOR;

    @Column(name = "activo", nullable = false)
    private Boolean activo = Boolean.TRUE;

    public Usuario() {
    }

    public Usuario(String nombre, String correo, String contrasena, RolUsuario rol) {
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = contrasena;
        this.rol = rol != null ? rol : RolUsuario.OPERADOR;
        this.activo = Boolean.TRUE;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public boolean estaActivo() {
        return Boolean.TRUE.equals(activo);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Usuario other)) return false;
        return idUsuario != null && Objects.equals(idUsuario, other.idUsuario);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
