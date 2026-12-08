package pe.utp.sanroque.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.sanroque.model.Cliente;

import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    List<Cliente> findAllByOrderByNombreAsc();
}
