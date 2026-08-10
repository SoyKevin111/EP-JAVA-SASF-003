package com.microservicelab.accounting.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.microservicelab.accounting.dto.DepartamentoDTO;
import com.microservicelab.accounting.mapper.AccountingMapper;
import com.microservicelab.accounting.repository.DepartamentoRepository;

@ApplicationScoped
public class DepartamentoService {

    private final DepartamentoRepository departamentoRepository;
    private final AccountingMapper mapper;

    public DepartamentoService(DepartamentoRepository departamentoRepository, AccountingMapper mapper) {
        this.departamentoRepository = departamentoRepository;
        this.mapper = mapper;
    }

    public List<DepartamentoDTO> listAll() {
        return departamentoRepository.listAll().stream().map(mapper::toDTO).toList();
    }
}
