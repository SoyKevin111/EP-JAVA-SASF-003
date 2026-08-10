package com.microservicelab.accounting.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.microservicelab.accounting.dto.AsientoRequestDTO;
import com.microservicelab.accounting.dto.AsientoResponseDTO;
import com.microservicelab.accounting.dto.MovimientoRequestDTO;
import com.microservicelab.accounting.exception.ApiException;
import com.microservicelab.accounting.model.Asiento;
import com.microservicelab.accounting.model.CuentaContable;
import com.microservicelab.accounting.model.Departamento;
import com.microservicelab.accounting.model.Movimiento;
import com.microservicelab.accounting.model.TipoMovimiento;
import com.microservicelab.accounting.repository.AsientoRepository;
import com.microservicelab.accounting.repository.CuentaContableRepository;
import com.microservicelab.accounting.repository.DepartamentoRepository;
import com.microservicelab.accounting.repository.MovimientoRepository;

/**
 * Unit test puro (sin contexto Quarkus): repositorios mockeados, igual
 * enfoque que ProductServiceTest en product-service.
 */
@ExtendWith(MockitoExtension.class)
class AsientoServiceTest {

    @Mock
    private AsientoRepository asientoRepository;
    @Mock
    private MovimientoRepository movimientoRepository;
    @Mock
    private DepartamentoRepository departamentoRepository;
    @Mock
    private CuentaContableRepository cuentaContableRepository;

    private AsientoService asientoService;

    @BeforeEach
    void setUp() {
        asientoService = new AsientoService(asientoRepository, movimientoRepository, departamentoRepository,
                cuentaContableRepository);
        lenient().when(cuentaContableRepository.findById(1L)).thenReturn(new CuentaContable(1L, "110323659874"));
        lenient().when(cuentaContableRepository.findById(2L)).thenReturn(new CuentaContable(2L, "256344456231"));
    }

    private AsientoRequestDTO dtoCuadrado() {
        AsientoRequestDTO dto = new AsientoRequestDTO();
        dto.setDptoId(1L);
        dto.setDescripcion("Asiento de prueba");
        dto.setMovimientos(List.of(movimiento(1L, TipoMovimiento.DEBITO, "10.00", null),
                movimiento(2L, TipoMovimiento.CREDITO, "10.00", "detalle propio")));
        return dto;
    }

    private MovimientoRequestDTO movimiento(Long cuentaId, TipoMovimiento tipo, String valor, String descripcion) {
        MovimientoRequestDTO m = new MovimientoRequestDTO();
        m.setCuentaId(cuentaId);
        m.setTipo(tipo);
        m.setValor(new BigDecimal(valor));
        m.setDescripcion(descripcion);
        return m;
    }

    @Test
    void crear_lanzaBadRequest_cuandoDepartamentoNoExiste() {
        when(departamentoRepository.findByIdOptional(1L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> asientoService.crear(dtoCuadrado()));
        assertEquals(400, ex.getStatus().getStatusCode());
        verify(asientoRepository, never()).persist(any(Asiento.class));
    }

    @Test
    void crear_lanzaBadRequest_cuandoCuentaNoExiste() {
        when(departamentoRepository.findByIdOptional(1L)).thenReturn(Optional.of(new Departamento(1L, "CO - Contabilidad")));
        when(cuentaContableRepository.findByIdOptional(1L)).thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class, () -> asientoService.crear(dtoCuadrado()));
        assertEquals(400, ex.getStatus().getStatusCode());
        verify(asientoRepository, never()).persist(any(Asiento.class));
    }

    @Test
    void crear_lanzaConflict_cuandoDescuadrado() {
        when(departamentoRepository.findByIdOptional(1L)).thenReturn(Optional.of(new Departamento(1L, "CO - Contabilidad")));
        when(cuentaContableRepository.findByIdOptional(1L)).thenReturn(Optional.of(new CuentaContable(1L, "110323659874")));
        when(cuentaContableRepository.findByIdOptional(2L)).thenReturn(Optional.of(new CuentaContable(2L, "256344456231")));

        AsientoRequestDTO dto = new AsientoRequestDTO();
        dto.setDptoId(1L);
        dto.setDescripcion("Descuadrado");
        dto.setMovimientos(List.of(movimiento(1L, TipoMovimiento.DEBITO, "10.00", null),
                movimiento(2L, TipoMovimiento.CREDITO, "5.00", null)));

        ApiException ex = assertThrows(ApiException.class, () -> asientoService.crear(dto));
        assertEquals(409, ex.getStatus().getStatusCode());
        verify(movimientoRepository, never()).persist(anyCollection());
    }

    @Test
    void crear_heredaDescripcionDelAsiento_cuandoMovimientoSinDescripcion() {
        when(departamentoRepository.findByIdOptional(1L)).thenReturn(Optional.of(new Departamento(1L, "CO - Contabilidad")));
        when(cuentaContableRepository.findByIdOptional(1L)).thenReturn(Optional.of(new CuentaContable(1L, "110323659874")));
        when(cuentaContableRepository.findByIdOptional(2L)).thenReturn(Optional.of(new CuentaContable(2L, "256344456231")));
        when(asientoRepository.nextNumero(LocalDate.now())).thenReturn(1);

        AsientoResponseDTO response = asientoService.crear(dtoCuadrado());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Movimiento>> captor = ArgumentCaptor.forClass(List.class);
        verify(movimientoRepository).persist(captor.capture());

        Movimiento sinDescripcionPropia = captor.getValue().stream()
                .filter(m -> m.getCuentaContable().getCuentaId().equals(1L)).findFirst().orElseThrow();
        assertEquals("Asiento de prueba", sinDescripcionPropia.getDescripcion());

        Movimiento conDescripcionPropia = captor.getValue().stream()
                .filter(m -> m.getCuentaContable().getCuentaId().equals(2L)).findFirst().orElseThrow();
        assertEquals("detalle propio", conDescripcionPropia.getDescripcion());

        assertEquals(1, response.getId());
        assertEquals(true, response.isCuadrado());
    }
}
