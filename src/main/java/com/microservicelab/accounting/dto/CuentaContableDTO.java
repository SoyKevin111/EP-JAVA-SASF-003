package com.microservicelab.accounting.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaContableDTO {

    private Long cuentaId;
    private String numCuenta;
}
