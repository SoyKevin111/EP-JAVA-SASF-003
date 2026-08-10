package com.microservicelab.accounting.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import com.microservicelab.accounting.model.TipoMovimiento;

import lombok.Data;

@Data
public class MovimientoRequestDTO {

    @NotNull(message = "cuenta es obligatoria")
    private Long cuentaId;

    @NotNull(message = "valor es obligatorio")
    @Positive(message = "valor debe ser mayor a 0")
    @Digits(integer = 17, fraction = 2, message = "valor admite hasta 2 decimales")
    private BigDecimal valor;

    @NotNull(message = "tipo es obligatorio")
    private TipoMovimiento tipo;

    @Size(max = 200, message = "descripcion no puede superar 200 caracteres")
    @Pattern(regexp = "^[^\"\\\\]*$", message = "descripcion no puede contener \" ni \\")
    private String descripcion;
}
