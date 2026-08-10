package com.microservicelab.accounting.repository;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.accounting.model.Departamento;

@ApplicationScoped
public class DepartamentoRepository implements PanacheRepository<Departamento> {
}
