package com.taller.ordenes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.Optional;

import com.taller.ordenes.entity.CategoriaServicio;
import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.entity.OrdenReparacion;
import com.taller.ordenes.repository.OrdenRepository;
import com.taller.ordenes.service.OrdenService.TransicionInvalidaException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrdenServiceTest {

    @Mock
    private OrdenRepository repository;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private OrdenService service;

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, EN_REPARACION",
            "EN_REPARACION, LISTA"
    })
    void permiteAvanzarAlSiguienteEstado(EstadoOrden inicial, EstadoOrden siguiente) {
        var orden = ordenConEstado(inicial);
        when(repository.findForUpdateById(1L)).thenReturn(Optional.of(orden));

        var resultado = service.cambiarEstado(1L, siguiente);

        assertEquals(siguiente, resultado.estado());
        assertEquals(siguiente, orden.getEstado());
    }

    @ParameterizedTest
    @CsvSource({
            "PENDIENTE, PENDIENTE",
            "PENDIENTE, LISTA",
            "EN_REPARACION, PENDIENTE",
            "EN_REPARACION, EN_REPARACION",
            "LISTA, PENDIENTE",
            "LISTA, EN_REPARACION",
            "LISTA, LISTA"
    })
    void rechazaUnaTransicionInvalidaYConservaElEstado(EstadoOrden inicial, EstadoOrden solicitado) {
        var orden = ordenConEstado(inicial);
        when(repository.findForUpdateById(1L)).thenReturn(Optional.of(orden));

        assertThrows(TransicionInvalidaException.class, () -> service.cambiarEstado(1L, solicitado));
        assertEquals(inicial, orden.getEstado());
    }

    @Test
    void rechazaUnCambioSinEstadoAntesDeConsultarLaBase() {
        assertThrows(IllegalArgumentException.class, () -> service.cambiarEstado(1L, null));
        verifyNoInteractions(repository);
    }

    @Test
    void rechazaElCambioDeUnaOrdenInexistente() {
        when(repository.findForUpdateById(99L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.cambiarEstado(99L, EstadoOrden.EN_REPARACION));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaCrearUnaOrdenSinProblemaReportado(String problema) {
        assertThrows(IllegalArgumentException.class, () -> service.crear("Ana", "Lenovo", problema, 1L));
        verifyNoInteractions(repository, categoriaService);
    }

    private static OrdenReparacion ordenConEstado(EstadoOrden estado) {
        var categoria = new CategoriaServicio("Hardware");
        var orden = new OrdenReparacion("Ana", "Lenovo", "No enciende", LocalDate.of(2026, 11, 26), categoria);
        orden.cambiarEstado(estado);
        return orden;
    }
}
