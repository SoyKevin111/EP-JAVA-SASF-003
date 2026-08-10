package com.microservicelab.accounting.repository;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.accounting.model.CuentaContable;

@ApplicationScoped
public class CuentaContableRepository implements PanacheRepository<CuentaContable> {

    // Solo las cuentas de 12 dígitos son elegibles para creación de asientos.
    public List<CuentaContable> listPara12Digitos() {
        return list("length(numCuenta) = 12");
    }
}
