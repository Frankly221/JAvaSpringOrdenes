package com.taller.ordenes.service;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

import com.taller.ordenes.entity.CategoriaServicio;
import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.entity.OrdenReparacion;
import com.taller.ordenes.repository.OrdenRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class OrdenService {

    private final OrdenRepository repository;
    private final CategoriaService categoriaService;

    public OrdenService(OrdenRepository repository, CategoriaService categoriaService) {
        this.repository = repository;
        this.categoriaService = categoriaService;
    }

    public List<Orden> listar(EstadoOrden estado) {
        List<OrdenReparacion> ordenes = estado == null
                ? repository.findAll(Sort.by("id"))
                : repository.findByEstadoOrderByIdAsc(estado);
        return ordenes.stream().map(Orden::desde).toList();
    }

    public Orden obtener(Long id) {
        return Orden.desde(repository.findById(id).orElseThrow(() -> ordenNoEncontrada(id)));
    }

    @Transactional
    public Orden crear(String nombreCliente, String equipo, String problemaReportado, Long categoriaId) {
        String cliente = textoObligatorio(nombreCliente, "nombreCliente", 255);
        String equipoValidado = textoObligatorio(equipo, "equipo", 255);
        String problema = textoObligatorio(problemaReportado, "problemaReportado", 1000);
        if (categoriaId == null || categoriaId <= 0) {
            throw new IllegalArgumentException("categoriaId debe ser un identificador positivo.");
        }

        CategoriaServicio categoria = categoriaService.buscarEntidad(categoriaId);
        OrdenReparacion orden = new OrdenReparacion(cliente, equipoValidado, problema, LocalDate.now(), categoria);
        return Orden.desde(repository.save(orden));
    }

    @Transactional
    public Orden cambiarEstado(Long id, EstadoOrden nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El estado es obligatorio.");
        }
        OrdenReparacion orden = repository.findForUpdateById(id).orElseThrow(() -> ordenNoEncontrada(id));
        EstadoOrden estadoActual = orden.getEstado();
        boolean transicionValida = switch (estadoActual) {
            case PENDIENTE -> nuevoEstado == EstadoOrden.EN_REPARACION;
            case EN_REPARACION -> nuevoEstado == EstadoOrden.LISTA;
            case LISTA -> false;
        };
        if (!transicionValida) {
            throw new TransicionInvalidaException(estadoActual, nuevoEstado);
        }

        orden.cambiarEstado(nuevoEstado);
        return Orden.desde(orden);
    }

    private static NoSuchElementException ordenNoEncontrada(Long id) {
        return new NoSuchElementException("No existe la orden " + id + ".");
    }

    private static String textoObligatorio(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank() || valor.strip().length() > maximo) {
            throw new IllegalArgumentException(campo + " debe tener entre 1 y " + maximo + " caracteres.");
        }
        return valor.strip();
    }

    public record Orden(Long id, String nombreCliente, String equipo, String problemaReportado,
            LocalDate fechaIngreso, EstadoOrden estado, Long categoriaId) {
        private static Orden desde(OrdenReparacion entidad) {
            return new Orden(entidad.getId(), entidad.getNombreCliente(), entidad.getEquipo(),
                    entidad.getProblemaReportado(), entidad.getFechaIngreso(), entidad.getEstado(),
                    entidad.getCategoria().getId());
        }
    }

    public static class TransicionInvalidaException extends RuntimeException {
        private TransicionInvalidaException(EstadoOrden actual, EstadoOrden solicitado) {
            super("No se puede cambiar el estado de " + actual + " a " + solicitado + ".");
        }
    }
}
