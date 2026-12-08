package pe.utp.sanroque.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.utp.sanroque.model.Rol;
import pe.utp.sanroque.model.Usuario;
import pe.utp.sanroque.repository.RolRepository;
import pe.utp.sanroque.repository.UsuarioRepository;

import java.util.LinkedHashMap;
import java.util.Map;

/** Crea los usuarios de prueba (una cuenta por rol) la primera vez que se inicia la aplicacion. */
@Component
public class DataInitializer implements CommandLineRunner {

    static final String CLAVE_DEMO = "SanRoque2026";

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;

    public DataInitializer(UsuarioRepository usuarioRepo, RolRepository rolRepo, PasswordEncoder encoder) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        // usuario -> [rol, nombre completo]
        Map<String, String[]> demo = new LinkedHashMap<>();
        demo.put("almacen", new String[]{"ALMACEN", "Responsable de Almacen"});
        demo.put("logistica", new String[]{"LOGISTICA", "Responsable de Logistica"});
        demo.put("vendedor", new String[]{"VENDEDOR", "Vendedor de Campo"});
        demo.put("distribuidor", new String[]{"DISTRIBUIDOR", "Distribuidor Autorizado"});
        demo.put("produccion", new String[]{"PRODUCCION", "Jefe de Produccion"});

        demo.forEach((username, datos) -> {
            if (usuarioRepo.findByUsername(username).isEmpty()) {
                Rol rol = rolRepo.findByNombre(datos[0]).orElseGet(() -> {
                    Rol nuevo = new Rol();
                    nuevo.setNombre(datos[0]);
                    return rolRepo.save(nuevo);
                });
                Usuario u = new Usuario();
                u.setUsername(username);
                u.setPassword(encoder.encode(CLAVE_DEMO));
                u.setNombre(datos[1]);
                u.setActivo(true);
                u.setRol(rol);
                usuarioRepo.save(u);
            }
        });
    }
}
