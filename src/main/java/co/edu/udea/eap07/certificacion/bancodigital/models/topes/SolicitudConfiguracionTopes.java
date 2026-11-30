package co.edu.udea.eap07.certificacion.bancodigital.models.topes;

import java.math.BigDecimal;
import java.util.Objects;

/** Cuerpo de la configuración global de topes de transferencia (HU18). */
public final class SolicitudConfiguracionTopes {

    private final BigDecimal montoMaximoPorTransferencia;
    private final BigDecimal montoMaximoAcumuladoPeriodo;

    public SolicitudConfiguracionTopes(BigDecimal montoMaximoPorTransferencia,
                                       BigDecimal montoMaximoAcumuladoPeriodo) {
        this.montoMaximoPorTransferencia = Objects.requireNonNull(
                montoMaximoPorTransferencia, "El monto máximo por transferencia es obligatorio");
        this.montoMaximoAcumuladoPeriodo = Objects.requireNonNull(
                montoMaximoAcumuladoPeriodo, "El monto máximo acumulado del periodo es obligatorio");
    }

    public BigDecimal getMontoMaximoPorTransferencia() {
        return montoMaximoPorTransferencia;
    }

    public BigDecimal getMontoMaximoAcumuladoPeriodo() {
        return montoMaximoAcumuladoPeriodo;
    }

    @Override
    public String toString() {
        return "SolicitudConfiguracionTopes{montoMaximoPorTransferencia=" + montoMaximoPorTransferencia
                + ", montoMaximoAcumuladoPeriodo=" + montoMaximoAcumuladoPeriodo + '}';
    }
}
