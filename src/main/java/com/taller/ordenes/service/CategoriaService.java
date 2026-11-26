package com.taller.ordenes.service;

import java.util.List;
import java.util.NoSuchElementException;

import com.taller.ordenes.entity.CategoriaServicio;
import com.taller.ordenes.repository.CategoriaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository repository;

    public CategoriaService(CategoriaRepository repository) {
        this.repository = repository;
    }

    public List<Categoria> listar() {
        return repository.findAll(Sort.by("id")).stream()
                .map(Categoria::desde)
                .toList();
    }

    public Categoria obtener(Long id) {
        return Categoria.desde(buscarEntidad(id));
    }

    @Transactional
    public Categoria crear(String nombre) {
        if (nombre == null || nombre.isBlank() || nombre.strip().length() > 255) {
            throw new IllegalArgumentException("El nombre debe tener entre 1 y 255 caracteres.");
        }
        return Categoria.desde(repository.save(new CategoriaServicio(nombre.strip())));
    }

    CategoriaServicio buscarEntidad(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe la categoría " + id + "."));
    }

    public record Categoria(Long id, String nombre) {
        private static Categoria desde(CategoriaServicio entidad) {
            return new Categoria(entidad.getId(), entidad.getNombre());
        }
    }
}
