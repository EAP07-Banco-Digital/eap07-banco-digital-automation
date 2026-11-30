package co.edu.udea.eap07.certificacion.bancodigital.models.administracion;

import java.util.Objects;

/** Cuerpo de la petición de cambio de rol (HU9). */
public final class SolicitudCambioRol {

    private final String rol;

    public SolicitudCambioRol(String rol) {
        this.rol = Objects.requireNonNull(rol, "El rol es obligatorio");
        if (rol.isBlank()) {
            throw new IllegalArgumentException("El rol no puede estar vacío");
        }
    }

    public String getRol() {
        return rol;
    }

    @Override
    public String toString() {
        return "SolicitudCambioRol{rol='" + rol + "'}";
    }
}
