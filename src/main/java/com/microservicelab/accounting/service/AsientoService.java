package com.microservicelab.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import com.microservicelab.accounting.dto.AsientoRequestDTO;
import com.microservicelab.accounting.dto.AsientoResponseDTO;
import com.microservicelab.accounting.dto.MovimientoRequestDTO;
import com.microservicelab.accounting.dto.MovimientoResponseDTO;
import com.microservicelab.accounting.exception.AsientoException;
import com.microservicelab.accounting.mapper.AccountingMapper;
import com.microservicelab.accounting.model.Asiento;
import com.microservicelab.accounting.model.AsientoId;
import com.microservicelab.accounting.model.CuentaContable;
import com.microservicelab.accounting.model.Departamento;
import com.microservicelab.accounting.model.Movimiento;
import com.microservicelab.accounting.model.TipoMovimiento;
import com.microservicelab.accounting.repository.AsientoRepository;
import com.microservicelab.accounting.repository.CuentaContableRepository;
import com.microservicelab.accounting.repository.DepartamentoRepository;
import com.microservicelab.accounting.repository.MovimientoRepository;

@ApplicationScoped
public class AsientoService {

    private final AsientoRepository asientoRepository;
    private final MovimientoRepository movimientoRepository;
    private final DepartamentoRepository departamentoRepository;
    private final CuentaContableRepository cuentaContableRepository;
    private final AccountingMapper mapper;

    public AsientoService(AsientoRepository asientoRepository, MovimientoRepository movimientoRepository,
            DepartamentoRepository departamentoRepository, CuentaContableRepository cuentaContableRepository,
            AccountingMapper mapper) {
        this.asientoRepository = asientoRepository;
        this.movimientoRepository = movimientoRepository;
        this.departamentoRepository = departamentoRepository;
        this.cuentaContableRepository = cuentaContableRepository;
        this.mapper = mapper;
    }

    /**
     * Crea la cabecera y sus movimientos en una sola transacción: si algo
     * falla (descuadre, cuenta/departamento inexistente, error de inserción)
     * no queda nada persistido. El id es incremental por día: se calcula acá
     * dentro de la misma transacción para evitar una carrera con otro
     * asiento del mismo día.
     */
    @Transactional
    public AsientoResponseDTO crear(AsientoRequestDTO dto) {
        Departamento departamento = departamentoRepository.findByIdOptional(dto.getDptoId())
                .orElseThrow(() -> AsientoException.departamentoNoExiste(dto.getDptoId()));

        Set<Long> cuentaIds = dto.getMovimientos().stream().map(MovimientoRequestDTO::getCuentaId)
                .collect(Collectors.toSet());
        Map<Long, CuentaContable> cuentas = cuentaContableRepository.list("cuentaId in ?1", cuentaIds).stream()
                .collect(Collectors.toMap(CuentaContable::getCuentaId, c -> c));
        for (Long cuentaId : cuentaIds) {
            if (!cuentas.containsKey(cuentaId)) {
                throw AsientoException.cuentaNoExiste(cuentaId);
            }
        }

        BigDecimal totalDebito = sumaPorTipo(dto.getMovimientos(), TipoMovimiento.DEBITO);
        BigDecimal totalCredito = sumaPorTipo(dto.getMovimientos(), TipoMovimiento.CREDITO);
        if (totalDebito.compareTo(totalCredito) != 0) {
            throw AsientoException.descuadrado(totalDebito, totalCredito);
        }

        LocalDate fecha = LocalDate.now();
        int id = asientoRepository.nextIdFor(fecha);

        Asiento asiento = new Asiento(new AsientoId(id, fecha), dto.getDptoId(), dto.getDescripcion());
        asientoRepository.persist(asiento);

        List<Movimiento> movimientos = dto.getMovimientos().stream().map(m -> {
            // Si el movimiento no trae descripción propia, hereda la del asiento.
            String descripcion = (m.getDescripcion() == null || m.getDescripcion().isBlank()) ? dto.getDescripcion()
                    : m.getDescripcion();
            return new Movimiento(null, id, fecha, m.getCuentaId(), descripcion, m.getValor(), m.getTipo());
        }).toList();
        movimientoRepository.persist(movimientos);

        return toResponseDTO(asiento, departamento, movimientos, cuentas);
    }

    public List<AsientoResponseDTO> buscar(LocalDate fecha, Long dptoId, String descripcion) {
        return asientoRepository.buscar(fecha, dptoId, descripcion).stream().map(this::toResumenDTO).toList();
    }

    public AsientoResponseDTO detalle(Integer id, LocalDate fecha) {
        Asiento asiento = asientoRepository.findByIdOptional(new AsientoId(id, fecha))
                .orElseThrow(() -> AsientoException.notFound(id, fecha));
        Departamento departamento = departamentoRepository.findById(asiento.getDptoId());
        List<Movimiento> movimientos = movimientoRepository.findByAsiento(id, fecha);
        Map<Long, CuentaContable> cuentas = cuentasDe(movimientos);
        return toResponseDTO(asiento, departamento, movimientos, cuentas);
    }

    private AsientoResponseDTO toResumenDTO(Asiento asiento) {
        Departamento departamento = departamentoRepository.findById(asiento.getDptoId());
        List<Movimiento> movimientos = movimientoRepository.findByAsiento(asiento.getId().getId(),
                asiento.getId().getFecha());
        return toResponseDTO(asiento, departamento, movimientos, Map.of());
    }

    private Map<Long, CuentaContable> cuentasDe(List<Movimiento> movimientos) {
        Set<Long> cuentaIds = movimientos.stream().map(Movimiento::getCuentaId).collect(Collectors.toSet());
        if (cuentaIds.isEmpty()) {
            return Map.of();
        }
        return cuentaContableRepository.list("cuentaId in ?1", cuentaIds).stream()
                .collect(Collectors.toMap(CuentaContable::getCuentaId, c -> c));
    }

    private AsientoResponseDTO toResponseDTO(Asiento asiento, Departamento departamento, List<Movimiento> movimientos,
            Map<Long, CuentaContable> cuentas) {
        BigDecimal totalDebito = movimientos.stream().filter(m -> m.getTipo() == TipoMovimiento.DEBITO)
                .map(Movimiento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredito = movimientos.stream().filter(m -> m.getTipo() == TipoMovimiento.CREDITO)
                .map(Movimiento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<MovimientoResponseDTO> movimientosDTO = movimientos.stream().map(m -> {
            CuentaContable cuenta = cuentas.get(m.getCuentaId());
            String numCuenta = cuenta != null ? cuenta.getNumCuenta() : null;
            return mapper.toResponseDTO(m, numCuenta);
        }).toList();

        AsientoResponseDTO response = new AsientoResponseDTO();
        response.setId(asiento.getId().getId());
        response.setFecha(asiento.getId().getFecha());
        response.setDptoId(asiento.getDptoId());
        response.setDescDpto(departamento != null ? departamento.getDescDpto() : null);
        response.setDescripcion(asiento.getDescripcion());
        response.setTotalDebito(totalDebito);
        response.setTotalCredito(totalCredito);
        response.setCuadrado(totalDebito.compareTo(totalCredito) == 0);
        response.setMovimientos(movimientosDTO);
        return response;
    }

    private BigDecimal sumaPorTipo(List<MovimientoRequestDTO> movimientos, TipoMovimiento tipo) {
        return movimientos.stream().filter(m -> m.getTipo() == tipo).map(MovimientoRequestDTO::getValor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
