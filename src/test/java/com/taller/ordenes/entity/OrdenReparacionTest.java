package com.taller.ordenes.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class OrdenReparacionTest {

    @Test
    void unaOrdenNuevaEmpiezaPendiente() {
        var categoria = new CategoriaServicio("Hardware");

        var orden = new OrdenReparacion(
                "Ana", "Lenovo", "No enciende",
                LocalDate.of(2026, 11, 26), categoria);

        assertEquals(EstadoOrden.PENDIENTE, orden.getEstado());
    }
}
