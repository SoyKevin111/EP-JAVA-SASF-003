package com.microservicelab.accounting.dto;

import java.math.BigDecimal;

import com.microservicelab.accounting.model.TipoMovimiento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoResponseDTO {

    private Long id;
    private Long cuentaId;
    private String numCuenta;
    private String descripcion;
    private BigDecimal valor;
    private TipoMovimiento tipo;
}
