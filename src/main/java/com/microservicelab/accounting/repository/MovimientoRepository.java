package com.microservicelab.accounting.repository;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.accounting.model.Movimiento;

@ApplicationScoped
public class MovimientoRepository implements PanacheRepository<Movimiento> {

    public List<Movimiento> findByAsientoId(Long asientoId) {
        return list("asiento.id", asientoId);
    }
}
