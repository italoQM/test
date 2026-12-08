package pe.utp.sanroque.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.sanroque.model.Pedido;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuarioUsernameOrderByFechaDesc(String username);
    List<Pedido> findByEstadoOrderByFechaAsc(String estado);
    long countByEstado(String estado);
}
