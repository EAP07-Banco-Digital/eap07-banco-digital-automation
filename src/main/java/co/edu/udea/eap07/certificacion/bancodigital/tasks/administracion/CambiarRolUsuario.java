package co.edu.udea.eap07.certificacion.bancodigital.tasks.administracion;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.models.administracion.SolicitudCambioRol;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Put;

import java.util.Objects;

/** Cambia el rol de un usuario con el JWT del actor que ejecuta la tarea (HU9). */
public final class CambiarRolUsuario implements Task {

    private final long usuarioId;
    private final SolicitudCambioRol solicitud;

    private CambiarRolUsuario(long usuarioId, SolicitudCambioRol solicitud) {
        if (usuarioId <= 0) {
            throw new IllegalArgumentException("El identificador del usuario debe ser positivo");
        }
        this.usuarioId = usuarioId;
        this.solicitud = Objects.requireNonNull(solicitud, "La solicitud de cambio de rol es obligatoria");
    }

    public static CambiarRolUsuario deUsuario(long usuarioId, SolicitudCambioRol solicitud) {
        return new CambiarRolUsuario(usuarioId, solicitud);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Put.to(Endpoints.ROL_USUARIO)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conTokenJson(entorno, token))
                .withRequest(especificacion -> especificacion.pathParam("id", usuarioId))
                .withRequest(especificacion -> especificacion.body(solicitud)));
    }
}
