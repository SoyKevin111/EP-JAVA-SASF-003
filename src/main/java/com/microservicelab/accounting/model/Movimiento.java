package com.microservicelab.accounting.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "movimiento")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Se referencia por columnas planas (no @ManyToOne) en vez de por la
    // entidad Asiento: mismo enfoque simple que StockReservation en
    // product-service, sin necesidad de navegar la relación.
    @Column(name = "asiento_id", nullable = false)
    private Integer asientoId;

    @Column(name = "asiento_fecha", nullable = false)
    private LocalDate asientoFecha;

    @Column(name = "cuenta_id", nullable = false)
    private Long cuentaId;

    @Column(length = 200)
    private String descripcion;

    @Column(nullable = false)
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoMovimiento tipo;
}
