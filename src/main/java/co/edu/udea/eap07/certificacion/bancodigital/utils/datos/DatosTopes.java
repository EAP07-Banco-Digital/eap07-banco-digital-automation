package co.edu.udea.eap07.certificacion.bancodigital.utils.datos;

import co.edu.udea.eap07.certificacion.bancodigital.models.topes.SolicitudConfiguracionTopes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Datos sintéticos del dominio de topes de transferencia (HU17, HU18). */
public final class DatosTopes {

    public static final String PERIODO_DIARIO = "DIARIO";
    private static final BigDecimal INCREMENTO = BigDecimal.ONE;

    private DatosTopes() {
    }

    /**
     * Construye una configuración válida y distinta de la actual. El acumulado siempre
     * es mayor o igual que el tope individual, según el contrato del backend.
     */
    public static SolicitudConfiguracionTopes nuevosValidosDistintos(
            BigDecimal individualActual, BigDecimal acumuladoActual) {
        Objects.requireNonNull(individualActual, "El tope individual actual es obligatorio");
        Objects.requireNonNull(acumuladoActual, "El tope acumulado actual es obligatorio");

        BigDecimal individual = individualActual.setScale(2, RoundingMode.HALF_UP).add(INCREMENTO);
        BigDecimal acumulado = acumuladoActual.setScale(2, RoundingMode.HALF_UP).add(INCREMENTO);
        if (acumulado.compareTo(individual) < 0) {
            acumulado = individual.add(INCREMENTO);
        }
        return new SolicitudConfiguracionTopes(individual, acumulado);
    }
}
