package com.microservicelab.accounting.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class AsientoRequestDTO {

    @NotNull(message = "departamento es obligatorio")
    private Long dptoId;

    @NotBlank(message = "descripcion es obligatoria")
    @Size(max = 200, message = "descripcion no puede superar 200 caracteres")
    @Pattern(regexp = "^[^\"\\\\]*$", message = "descripcion no puede contener \" ni \\")
    private String descripcion;

    @NotNull(message = "movimientos es obligatorio")
    @Size(min = 2, message = "un asiento requiere mínimo 2 movimientos")
    @Valid
    private List<MovimientoRequestDTO> movimientos;
}
