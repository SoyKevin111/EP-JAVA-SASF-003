package com.microservicelab.accounting.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Asiento {

    @EmbeddedId
    private AsientoId id;

    @Column(name = "dpto_id", nullable = false)
    private Long dptoId;

    @Column(nullable = false, length = 200)
    private String descripcion;
}
