package com.microservicelab.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsientoResponseDTO {

    private Integer id;
    private LocalDate fecha;
    private Long dptoId;
    private String descDpto;
    private String descripcion;
    private BigDecimal totalDebito;
    private BigDecimal totalCredito;
    private boolean cuadrado;
    private List<MovimientoResponseDTO> movimientos;
}
