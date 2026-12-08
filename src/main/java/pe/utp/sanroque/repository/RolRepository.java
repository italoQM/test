package pe.utp.sanroque.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.utp.sanroque.model.Rol;

import java.util.Optional;

public interface RolRepository extends JpaRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
}
