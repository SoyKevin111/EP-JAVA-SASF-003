package com.microservicelab.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import com.microservicelab.accounting.dto.AsientoRequestDTO;
import com.microservicelab.accounting.dto.AsientoResponseDTO;
import com.microservicelab.accounting.dto.MovimientoRequestDTO;
import com.microservicelab.accounting.dto.MovimientoResponseDTO;
import com.microservicelab.accounting.exception.ApiException;
import com.microservicelab.accounting.model.Asiento;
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

    public AsientoService(AsientoRepository asientoRepository, MovimientoRepository movimientoRepository,
            DepartamentoRepository departamentoRepository, CuentaContableRepository cuentaContableRepository) {
        this.asientoRepository = asientoRepository;
        this.movimientoRepository = movimientoRepository;
        this.departamentoRepository = departamentoRepository;
        this.cuentaContableRepository = cuentaContableRepository;
    }

    /**
     * Crea la cabecera y sus movimientos en una sola transacción: si algo
     * falla (descuadre, cuenta/departamento inexistente) no queda nada
     * persistido.
     */
    @Transactional
    public AsientoResponseDTO crear(AsientoRequestDTO dto) {
        Departamento departamento = departamentoRepository.findByIdOptional(dto.getDptoId())
                .orElseThrow(() -> new ApiException(Response.Status.BAD_REQUEST, "Departamento no existe"));

        // Validar existencia de cuentas
        dto.getMovimientos().stream()
                .filter(m -> cuentaContableRepository.findByIdOptional(m.getCuentaId()).isEmpty()).findFirst()
                .ifPresent(m -> {
                    throw new ApiException(Response.Status.BAD_REQUEST, "Cuenta no existe");
                });

        BigDecimal totalDebito = sumaPorTipo(dto.getMovimientos(), TipoMovimiento.DEBITO);
        BigDecimal totalCredito = sumaPorTipo(dto.getMovimientos(), TipoMovimiento.CREDITO);
        if (totalDebito.compareTo(totalCredito) != 0) {
            throw new ApiException(Response.Status.CONFLICT, "Asiento descuadrado");
        }

        LocalDate fecha = LocalDate.now();
        Asiento asiento = new Asiento(null, asientoRepository.nextNumero(fecha), fecha, departamento,
                dto.getDescripcion());
        asientoRepository.persist(asiento);

        List<Movimiento> movimientos = dto.getMovimientos().stream()
                .map(m -> new Movimiento(null, asiento, cuentaContableRepository.findById(m.getCuentaId()),
                        descripcionEfectiva(dto, m), m.getValor(), m.getTipo()))
                .toList();
        movimientoRepository.persist(movimientos);

        return toResponseDTO(asiento, movimientos);
    }

    public List<AsientoResponseDTO> buscar(LocalDate fecha, Long dptoId, String descripcion) {
        return asientoRepository.buscar(fecha, dptoId, descripcion).stream()
                .map(a -> toResponseDTO(a, movimientoRepository.findByAsientoId(a.getId()))).toList();
    }

    // Si el movimiento no trae descripción propia, hereda la del asiento.
    private String descripcionEfectiva(AsientoRequestDTO asiento, MovimientoRequestDTO movimiento) {
        return (movimiento.getDescripcion() == null || movimiento.getDescripcion().isBlank())
                ? asiento.getDescripcion()
                : movimiento.getDescripcion();
    }

    private AsientoResponseDTO toResponseDTO(Asiento asiento, List<Movimiento> movimientos) {
        BigDecimal totalDebito = movimientos.stream().filter(m -> m.getTipo() == TipoMovimiento.DEBITO)
                .map(Movimiento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredito = movimientos.stream().filter(m -> m.getTipo() == TipoMovimiento.CREDITO)
                .map(Movimiento::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);

        List<MovimientoResponseDTO> movimientosDTO = movimientos.stream()
                .map(m -> new MovimientoResponseDTO(m.getId(), m.getCuentaContable().getCuentaId(),
                        m.getCuentaContable().getNumCuenta(), m.getDescripcion(), m.getValor(), m.getTipo()))
                .toList();

        AsientoResponseDTO response = new AsientoResponseDTO();
        response.setId(asiento.getNumero());
        response.setFecha(asiento.getFecha());
        response.setDptoId(asiento.getDepartamento().getDptoId());
        response.setDescDpto(asiento.getDepartamento().getDescDpto());
        response.setDescripcion(asiento.getDescripcion());
        response.setTotalDebito(totalDebito);
        response.setTotalCredito(totalCredito);
        response.setCuadrado(totalDebito.compareTo(totalCredito) == 0);
        response.setMovimientos(movimientosDTO);
        return response;
    }

    private BigDecimal sumaPorTipo(List<MovimientoRequestDTO> movimientos, TipoMovimiento tipo) {
        return movimientos.stream().filter(m -> m.getTipo() == tipo)
                .map(MovimientoRequestDTO::getValor) // obtener el valor de cada mov
                .reduce(BigDecimal.ZERO, BigDecimal::add); // sumar todos empezando en 0
    }
}
