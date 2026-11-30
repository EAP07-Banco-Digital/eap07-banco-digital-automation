package co.edu.udea.eap07.certificacion.bancodigital.tasks.topes;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.models.topes.SolicitudConfiguracionTopes;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Put;

import java.util.Objects;

/** Configura los topes globales de transferencia con una sesión administrativa (HU18). */
public final class ConfigurarTopesGlobales implements Task {

    private final SolicitudConfiguracionTopes solicitud;

    private ConfigurarTopesGlobales(SolicitudConfiguracionTopes solicitud) {
        this.solicitud = Objects.requireNonNull(solicitud, "La configuración de topes es obligatoria");
    }

    public static ConfigurarTopesGlobales con(SolicitudConfiguracionTopes solicitud) {
        return new ConfigurarTopesGlobales(solicitud);
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Put.to(Endpoints.TOPES_ADMIN_TRANSFERENCIAS)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conTokenJson(entorno, token))
                .withRequest(especificacion -> especificacion.body(solicitud)));
    }
}
