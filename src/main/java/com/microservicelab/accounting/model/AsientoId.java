package com.microservicelab.accounting.model;

import java.io.Serializable;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * La unicidad de un asiento es (id, fecha): el id es incremental pero se
 * resetea a 1 cada día, así que por sí solo no identifica el registro.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AsientoId implements Serializable {

    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "fecha", nullable = false)
    private LocalDate fecha;
}
