package com.microservicelab.accounting.exception;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.ws.rs.core.Response;

import lombok.Getter;

@Getter
public class AsientoException extends RuntimeException {

    private final Response.Status status;

    public AsientoException(Response.Status status, String message) {
        super(message);
        this.status = status;
    }

    public static AsientoException notFound(Integer id, LocalDate fecha) {
        return new AsientoException(Response.Status.NOT_FOUND, "Asiento " + id + "/" + fecha + " no existe");
    }

    public static AsientoException departamentoNoExiste(Long dptoId) {
        return new AsientoException(Response.Status.BAD_REQUEST, "Departamento " + dptoId + " no existe");
    }

    public static AsientoException cuentaNoExiste(Long cuentaId) {
        return new AsientoException(Response.Status.BAD_REQUEST, "Cuenta " + cuentaId + " no existe");
    }

    public static AsientoException descuadrado(BigDecimal totalDebito, BigDecimal totalCredito) {
        return new AsientoException(Response.Status.CONFLICT,
                "Asiento descuadrado: débito=" + totalDebito + ", crédito=" + totalCredito);
    }
}
