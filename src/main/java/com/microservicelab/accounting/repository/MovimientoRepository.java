package com.microservicelab.accounting.repository;

import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.accounting.model.Movimiento;

@ApplicationScoped
public class MovimientoRepository implements PanacheRepository<Movimiento> {

    public List<Movimiento> findByAsiento(Integer asientoId, LocalDate asientoFecha) {
        return list("asientoId = ?1 and asientoFecha = ?2", asientoId, asientoFecha);
    }
}
