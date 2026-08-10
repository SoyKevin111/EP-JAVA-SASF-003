package com.microservicelab.accounting.service;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;

import com.microservicelab.accounting.dto.CuentaContableDTO;
import com.microservicelab.accounting.mapper.AccountingMapper;
import com.microservicelab.accounting.repository.CuentaContableRepository;

@ApplicationScoped
public class CuentaContableService {

    private final CuentaContableRepository cuentaContableRepository;
    private final AccountingMapper mapper;

    public CuentaContableService(CuentaContableRepository cuentaContableRepository, AccountingMapper mapper) {
        this.cuentaContableRepository = cuentaContableRepository;
        this.mapper = mapper;
    }

    public List<CuentaContableDTO> listAll() {
        return cuentaContableRepository.listAll().stream().map(mapper::toDTO).toList();
    }

    // Solo las de 12 dígitos son elegibles para creación de asientos (regla del enunciado).
    public List<CuentaContableDTO> listPara12Digitos() {
        return cuentaContableRepository.listPara12Digitos().stream().map(mapper::toDTO).toList();
    }
}
