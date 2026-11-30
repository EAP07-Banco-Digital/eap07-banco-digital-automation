package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes;

import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudInicioSesion;
import co.edu.udea.eap07.certificacion.bancodigital.models.autenticacion.SolicitudRegistro;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.IniciarSesion;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.autenticacion.RegistrarUsuario;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesTransferencia;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ClavesMemoria;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import co.edu.udea.eap07.certificacion.bancodigital.utils.datos.DatosRegistro;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;
import net.serenitybdd.screenplay.rest.questions.LastResponse;

import java.math.BigDecimal;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

public class ConsultaTopesStepDefinitions {

    private static final String PERIODO_DIARIO = "DIARIO";

    private Actor cliente;
    private Response respuestaTopes;

    @Given("I am a signed-in customer without custom transfer limits")
    public void soyUnClienteAutenticadoSinTopesPersonalizados() {
        this.cliente = OnStage.theActorCalled("Cliente");
        SolicitudRegistro registro = DatosRegistro.solicitudValida();

        cliente.attemptsTo(RegistrarUsuario.conDatos(registro));
        assertThat("Registro del cliente de prueba", ultimaRespuesta().statusCode(), equalTo(201));

        cliente.attemptsTo(IniciarSesion.conCredenciales(
                new SolicitudInicioSesion(registro.getEmail(), registro.getPassword())));
        assertThat("Inicio de sesión del cliente de prueba", ultimaRespuesta().statusCode(), equalTo(200));
        String token = cliente.recall(ClavesMemoria.JWT);
        assertThat("El cliente quedó autenticado", token != null && !token.isBlank(), equalTo(true));
    }

    @When("I request my applicable transfer limits")
    public void solicitoMisTopesAplicables() {
        cliente.attemptsTo(ConsultarTopesTransferencia.actual());
        this.respuestaTopes = ultimaRespuesta();
    }

    @Then("I should see the active global transfer limits")
    public void deboVerLosTopesGlobalesVigentes() {
        assertThat("Estado de la consulta de topes", respuestaTopes.statusCode(), equalTo(200));

        BigDecimal porTransferencia = ImportesRespuesta.importe(
                respuestaTopes, "montoMaximoPorTransferencia");
        BigDecimal acumuladoPeriodo = ImportesRespuesta.importe(
                respuestaTopes, "montoMaximoAcumuladoPeriodo");

        assertThat("Tope por transferencia informado", porTransferencia, notNullValue());
        assertThat("Tope acumulado informado", acumuladoPeriodo, notNullValue());
        assertThat("Tope por transferencia positivo", porTransferencia.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat("Tope acumulado positivo", acumuladoPeriodo.compareTo(BigDecimal.ZERO) > 0, equalTo(true));
        assertThat("El tope acumulado no es inferior al individual",
                acumuladoPeriodo.compareTo(porTransferencia) >= 0, equalTo(true));
        assertThat(respuestaTopes.path("periodo"), equalTo(PERIODO_DIARIO));
        assertThat(respuestaTopes.path("esPersonalizado"), equalTo(false));
    }

    private Response ultimaRespuesta() {
        return cliente.asksFor(LastResponse.received());
    }
}
