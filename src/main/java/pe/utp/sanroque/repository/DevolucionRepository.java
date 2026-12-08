package pe.utp.sanroque.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.sanroque.model.Devolucion;

import java.util.List;

public interface DevolucionRepository extends JpaRepository<Devolucion, Long> {
    List<Devolucion> findTop10ByOrderByFechaDesc();
}
