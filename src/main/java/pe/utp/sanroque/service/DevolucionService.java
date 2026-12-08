package pe.utp.sanroque.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.sanroque.model.*;
import pe.utp.sanroque.repository.*;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DevolucionService {

    private final DevolucionRepository devolucionRepo;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final StockPlantaRepository stockRepo;

    public DevolucionService(DevolucionRepository devolucionRepo, ClienteRepository clienteRepo,
                             ProductoRepository productoRepo, UsuarioRepository usuarioRepo,
                             StockPlantaRepository stockRepo) {
        this.devolucionRepo = devolucionRepo;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
        this.usuarioRepo = usuarioRepo;
        this.stockRepo = stockRepo;
    }

    /** CU: Registrar devolucion. El producto devuelto en buen estado reingresa al stock de planta. */
    @Transactional
    public Devolucion registrar(String username, Long clienteId, Long productoId, int cantidad, String motivo) {
        if (cantidad <= 0) {
            throw new NegocioException("La cantidad debe ser mayor a 0.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new NegocioException("Indique el motivo de la devolucion.");
        }
        Cliente cliente = clienteRepo.findById(clienteId)
                .orElseThrow(() -> new NegocioException("Seleccione un cliente valido."));
        Producto producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new NegocioException("Seleccione un producto valido."));
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado."));

        Devolucion dev = new Devolucion();
        dev.setCliente(cliente);
        dev.setUsuario(usuario);
        dev.setFecha(LocalDateTime.now());
        dev.setMotivo(motivo.trim());

        DetalleDevolucion det = new DetalleDevolucion();
        det.setDevolucion(dev);
        det.setProducto(producto);
        det.setCantidad(cantidad);
        dev.getDetalles().add(det);

        StockPlanta stock = stockRepo.findForUpdate(productoId).orElseGet(() -> {
            StockPlanta nuevo = new StockPlanta();
            nuevo.setProducto(producto);
            nuevo.setCantidad(0);
            return nuevo;
        });
        stock.setCantidad(stock.getCantidad() + cantidad);
        stockRepo.save(stock);

        return devolucionRepo.save(dev);
    }

    @Transactional(readOnly = true)
    public List<Devolucion> ultimas() {
        return devolucionRepo.findTop10ByOrderByFechaDesc();
    }
}
