package com.microservicelab.accounting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "cuenta_contable")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CuentaContable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cuenta_id")
    private Long cuentaId;

    // Entre 1 y 12 dígitos; solo las de 12 dígitos son elegibles para asientos
    // (ver CuentaContableRepository#listPara12Digitos).
    @Column(name = "num_cuenta", nullable = false, length = 12)
    private String numCuenta;
}
