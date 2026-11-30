package co.edu.udea.eap07.certificacion.bancodigital.tasks.topes;

import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionEntorno;
import co.edu.udea.eap07.certificacion.bancodigital.config.ConfiguracionRest;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.Endpoints;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;
import net.serenitybdd.screenplay.rest.interactions.Get;

/** Consulta los topes aplicables al cliente autenticado (HU17). */
public class ConsultarTopesTransferencia implements Task {

    // Publica y no final: Serenity instrumenta las Tasks sin parámetros.
    public ConsultarTopesTransferencia() {
    }

    public static ConsultarTopesTransferencia actual() {
        return new ConsultarTopesTransferencia();
    }

    @Override
    public <T extends Actor> void performAs(T actor) {
        ConfiguracionEntorno entorno = ConfiguracionEntorno.desdeEntorno();
        String token = actor.recall(ClavesMemoria.JWT);
        actor.attemptsTo(Get.resource(Endpoints.TOPES_TRANSFERENCIAS)
                .withNoReporting()
                .withRequest(ConfiguracionRest.conToken(entorno, token)));
    }
}
