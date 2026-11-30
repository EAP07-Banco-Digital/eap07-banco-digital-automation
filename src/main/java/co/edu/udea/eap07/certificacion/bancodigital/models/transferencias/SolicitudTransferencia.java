
package co.edu.udea.eap07.certificacion.bancodigital.models.transferencias;

import java.math.BigDecimal;

public final class SolicitudTransferencia {

    private final String numeroCuentaOrigen;
    private final String numeroCuentaDestino;
    private final BigDecimal monto;
    private final String descripcion;

    public SolicitudTransferencia(
            String numeroCuentaOrigen,
            String numeroCuentaDestino,
            BigDecimal monto,
            String descripcion) {
        this.numeroCuentaOrigen = numeroCuentaOrigen;
        this.numeroCuentaDestino = numeroCuentaDestino;
        this.monto = monto;
        this.descripcion = descripcion;
    }

    public String getNumeroCuentaOrigen() {
        return numeroCuentaOrigen;
    }

    public String getNumeroCuentaDestino() {
        return numeroCuentaDestino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getDescripcion() {
        return descripcion;
    }
}

