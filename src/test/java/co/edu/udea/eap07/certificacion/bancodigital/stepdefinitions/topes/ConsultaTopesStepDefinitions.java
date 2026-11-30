package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes;

import co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.PreparacionApi;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesTransferencia;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

public class ConsultaTopesStepDefinitions {

    private Actor cliente;
    private Response respuestaTopes;

    @Given("I am a signed-in customer without custom transfer limits")
    public void soyUnClienteAutenticadoSinTopesPersonalizados() {
        this.cliente = OnStage.theActorCalled("Cliente");
        PreparacionApi.registrarYAutenticarCliente(cliente);
    }

    @When("I request my applicable transfer limits")
    public void solicitoMisTopesAplicables() {
        cliente.attemptsTo(ConsultarTopesTransferencia.actual());
        this.respuestaTopes = PreparacionApi.ultimaRespuesta(cliente);
    }

    @Then("I should see the active global transfer limits")
    public void deboVerLosTopesGlobalesVigentes() {
        PreparacionApi.verificarTopesActivos(respuestaTopes, PreparacionApi.PERIODO_DIARIO);
    }
}
