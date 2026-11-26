package com.taller.ordenes.repository;

import java.util.List;
import java.util.Optional;

import com.taller.ordenes.entity.EstadoOrden;
import com.taller.ordenes.entity.OrdenReparacion;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface OrdenRepository extends JpaRepository<OrdenReparacion, Long> {

    List<OrdenReparacion> findByEstadoOrderByIdAsc(EstadoOrden estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<OrdenReparacion> findForUpdateById(Long id);
}
