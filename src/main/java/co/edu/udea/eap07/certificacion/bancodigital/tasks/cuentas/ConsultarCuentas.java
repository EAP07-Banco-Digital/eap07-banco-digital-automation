package co.edu.udea.eap07.certificacion.bancodigital.tasks.cuentas;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Get;

/**
 * Consulta las cuentas del cliente identificado por el JWT del actor (HU11).
 * No envía {@code clienteId}: el backend resuelve el cliente desde el token.
 */
public class ConsultarCuentas implements Task {

    // Publica y no final: Serenity instrumenta las Tasks sin parametros (igual que ConsultarPerfil).
    public ConsultarCuentas() {
    }

    public static ConsultarCuentas delClienteAutenticado() {
        return new ConsultarCuentas();
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Get.resource(Endpoints.CUENTAS)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conToken(entorno, token)));
    }
}
