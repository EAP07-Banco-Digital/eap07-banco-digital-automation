package co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.topes;

import co.edu.udea.eap07.certificacion.bancodigital.models.topes.SolicitudConfiguracionTopes;
import co.edu.udea.eap07.certificacion.bancodigital.stepdefinitions.PreparacionApi;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConfigurarTopesGlobales;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesGlobales;
import co.edu.udea.eap07.certificacion.bancodigital.tasks.topes.ConsultarTopesTransferencia;
import co.edu.udea.eap07.certificacion.bancodigital.utils.ImportesRespuesta;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.actors.OnStage;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

public class ConfiguracionTopesStepDefinitions {

    private static final String MENSAJE_SIN_TOPES =
            "No fue posible respaldar los topes globales; la prueba se aborta antes de modificarlos";

    private Actor administrador;
    private Actor cliente;
    private Response respuestaConfiguracion;
    private SolicitudConfiguracionTopes nuevaConfiguracion;
    private BigDecimal topeIndividualOriginal;
    private BigDecimal topeAcumuladoOriginal;
    private String periodoOriginal;

    @Given("an administrator is signed in with a backup of the current global limits")
    public void unAdministradorHaIniciadoSesionYRespaldoLosTopesGlobales() {
        this.administrador = OnStage.theActorCalled("Administrador");
        PreparacionApi.autenticarAdministrador(administrador);

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        Response respaldo = PreparacionApi.ultimaRespuesta(administrador);
        assertThat(MENSAJE_SIN_TOPES, respaldo.statusCode(), equalTo(200));

        this.topeIndividualOriginal = ImportesRespuesta.importe(respaldo, "montoMaximoPorTransferencia");
        this.topeAcumuladoOriginal = ImportesRespuesta.importe(respaldo, "montoMaximoAcumuladoPeriodo");
        this.periodoOriginal = respaldo.path("periodo");
        assertThat(MENSAJE_SIN_TOPES,
                topeIndividualOriginal != null && topeAcumuladoOriginal != null, equalTo(true));
        assertThat(MENSAJE_SIN_TOPES, periodoOriginal != null && !periodoOriginal.isBlank(), equalTo(true));
        PreparacionApi.verificarTopesActivos(respaldo, periodoOriginal);
    }

    @When("the administrator configures new valid global transfer limits")
    public void elAdministradorConfiguraNuevosTopesGlobalesValidos() {
        this.nuevaConfiguracion = nuevosValidos(topeIndividualOriginal, topeAcumuladoOriginal);

        administrador.attemptsTo(ConfigurarTopesGlobales.con(nuevaConfiguracion));
        this.respuestaConfiguracion = PreparacionApi.ultimaRespuesta(administrador);
        PreparacionApi.verificarTopes(respuestaConfiguracion,
                nuevaConfiguracion.getMontoMaximoPorTransferencia(),
                nuevaConfiguracion.getMontoMaximoAcumuladoPeriodo(), periodoOriginal, false);
    }

    @Then("the new global limits should be active for customers")
    public void losNuevosTopesDebenEstarActivosParaLosClientes() {
        BigDecimal individualEsperado = nuevaConfiguracion.getMontoMaximoPorTransferencia();
        BigDecimal acumuladoEsperado = nuevaConfiguracion.getMontoMaximoAcumuladoPeriodo();

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        PreparacionApi.verificarTopes(PreparacionApi.ultimaRespuesta(administrador),
                individualEsperado, acumuladoEsperado, periodoOriginal, false);

        this.cliente = OnStage.theActorCalled("ClienteTopes");
        PreparacionApi.registrarYAutenticarCliente(cliente);
        cliente.attemptsTo(ConsultarTopesTransferencia.actual());
        PreparacionApi.verificarTopes(PreparacionApi.ultimaRespuesta(cliente),
                individualEsperado, acumuladoEsperado, periodoOriginal, false);
    }

    /** Equivalente a un finally: restaura los topes aunque falle una aserción del escenario. */
    @After(order = 20_000)
    public void restaurarTopesGlobalesOriginales() {
        if (respuestaConfiguracion == null || respuestaConfiguracion.statusCode() != 200) {
            return;
        }
        if (topeIndividualOriginal == null || topeAcumuladoOriginal == null || periodoOriginal == null) {
            throw new AssertionError("No fue posible restaurar los topes: el respaldo no está disponible");
        }

        administrador.attemptsTo(ConfigurarTopesGlobales.con(new SolicitudConfiguracionTopes(
                topeIndividualOriginal, topeAcumuladoOriginal)));
        PreparacionApi.verificarTopes(PreparacionApi.ultimaRespuesta(administrador),
                topeIndividualOriginal, topeAcumuladoOriginal, periodoOriginal, false);

        administrador.attemptsTo(ConsultarTopesGlobales.actuales());
        PreparacionApi.verificarTopes(PreparacionApi.ultimaRespuesta(administrador),
                topeIndividualOriginal, topeAcumuladoOriginal, periodoOriginal, false);
    }

    private static SolicitudConfiguracionTopes nuevosValidos(BigDecimal individualActual,
                                                             BigDecimal acumuladoActual) {
        BigDecimal individual = individualActual.setScale(2, RoundingMode.HALF_UP).add(BigDecimal.ONE);
        BigDecimal acumulado = acumuladoActual.setScale(2, RoundingMode.HALF_UP).add(BigDecimal.ONE);
        if (acumulado.compareTo(individual) < 0) {
            acumulado = individual.add(BigDecimal.ONE);
        }
        return new SolicitudConfiguracionTopes(individual, acumulado);
    }
}
