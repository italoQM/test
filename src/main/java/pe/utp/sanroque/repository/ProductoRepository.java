package pe.utp.sanroque.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.sanroque.model.Producto;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByActivoTrueOrderByNombreAsc();
}
