package com.microservicelab.accounting.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;

import io.quarkus.hibernate.orm.panache.PanacheRepository;

import com.microservicelab.accounting.model.Asiento;

@ApplicationScoped
public class AsientoRepository implements PanacheRepository<Asiento> {

    // El número de asiento se resetea a 1 cada día: el siguiente es la
    // cantidad de asientos que ya existen hoy, +1.
    public int nextNumero(LocalDate fecha) {
        return (int) count("fecha", fecha) + 1;
    }

    public Optional<Asiento> buscarPorNumeroYFecha(Integer numero, LocalDate fecha) {
        return find("numero = ?1 and fecha = ?2", numero, fecha).firstResultOptional();
    }

    public List<Asiento> buscar(LocalDate fecha, Long dptoId, String descripcion) {
        return listAll().stream()
                .filter(a -> fecha == null || a.getFecha().equals(fecha))
                .filter(a -> dptoId == null || a.getDepartamento().getDptoId().equals(dptoId))
                .filter(a -> descripcion == null || descripcion.isBlank()
                        || a.getDescripcion().toLowerCase().contains(descripcion.toLowerCase()))
                .toList();
    }
}
