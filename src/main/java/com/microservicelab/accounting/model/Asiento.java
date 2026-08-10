package com.microservicelab.accounting.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "asiento", uniqueConstraints = @UniqueConstraint(columnNames = { "numero", "fecha" }))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Asiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // El número visible del asiento: se resetea a 1 cada día, por eso la
    // unicidad real es (numero, fecha) y no este id técnico.
    @Column(nullable = false)
    private Integer numero;

    @Column(nullable = false)
    private LocalDate fecha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dpto_id", nullable = false)
    private Departamento departamento;

    @Column(nullable = false, length = 200)
    private String descripcion;
}
