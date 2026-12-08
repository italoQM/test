package pe.utp.sanroque.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import pe.utp.sanroque.model.StockPlanta;

import java.util.List;
import java.util.Optional;

public interface StockPlantaRepository extends JpaRepository<StockPlanta, Long> {

    Optional<StockPlanta> findByProductoId(Long productoId);

    /** Bloqueo pesimista: evita que dos despachos descuenten el mismo stock a la vez (RNF-05). */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockPlanta s where s.producto.id = :productoId")
    Optional<StockPlanta> findForUpdate(Long productoId);

    List<StockPlanta> findAllByOrderByProductoNombreAsc();

    List<StockPlanta> findByCantidadLessThanOrderByCantidadAsc(Integer umbral);
}
