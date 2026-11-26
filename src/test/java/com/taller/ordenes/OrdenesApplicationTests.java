package com.taller.ordenes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.service.CategoriaService;
import com.taller.ordenes.service.OrdenService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
class OrdenesApplicationTests {

    @Autowired
    private CategoriaService categoriaService;

    @Autowired
    private OrdenService ordenService;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @Transactional
    void guardaLaOrdenConSuCategoriaYActualizaElEstadoEnPostgresql() {
        var categoria = categoriaService.crear("Hardware de prueba");
        var orden = ordenService.crear("Ana", "Lenovo", "No enciende", categoria.id());
        entityManager.flush();
        entityManager.clear();

        var guardada = ordenService.obtener(orden.id());
        assertEquals(categoria.id(), guardada.categoriaId());
        assertEquals(EstadoOrden.PENDIENTE, guardada.estado());
        assertTrue(ordenService.listar(EstadoOrden.PENDIENTE).stream()
                .anyMatch(resultado -> resultado.id().equals(orden.id())));

        ordenService.cambiarEstado(orden.id(), EstadoOrden.EN_REPARACION);
        ordenService.cambiarEstado(orden.id(), EstadoOrden.LISTA);
        entityManager.flush();
        entityManager.clear();

        assertEquals(EstadoOrden.LISTA, ordenService.obtener(orden.id()).estado());
        assertFalse(ordenService.listar(EstadoOrden.PENDIENTE).stream()
                .anyMatch(resultado -> resultado.id().equals(orden.id())));

        String nombreCategoria = jdbcTemplate.queryForObject("""
                SELECT c.nombre
                FROM ordenes o
                JOIN categorias c ON c.id = o.categoria_id
                WHERE o.id = ?
                """, String.class, orden.id());
        assertEquals(categoria.nombre(), nombreCategoria);
    }
}
