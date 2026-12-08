package pe.utp.sanroque.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.sanroque.model.*;
import pe.utp.sanroque.repository.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepo;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;
    private final UsuarioRepository usuarioRepo;
    private final StockPlantaRepository stockRepo;

    public PedidoService(PedidoRepository pedidoRepo, ClienteRepository clienteRepo,
                         ProductoRepository productoRepo, UsuarioRepository usuarioRepo,
                         StockPlantaRepository stockRepo) {
        this.pedidoRepo = pedidoRepo;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
        this.usuarioRepo = usuarioRepo;
        this.stockRepo = stockRepo;
    }

    /** CU: Registrar pedido. cantidades = idProducto -> cantidad solicitada. */
    @Transactional
    public Pedido crear(String username, Long clienteId, Map<Long, Integer> cantidades) {
        Cliente cliente = clienteRepo.findById(clienteId)
                .orElseThrow(() -> new NegocioException("Seleccione un cliente valido."));
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado."));

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setUsuario(usuario);
        pedido.setFecha(LocalDateTime.now());
        pedido.setEstado(Estados.REGISTRADO);

        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            Integer cant = e.getValue();
            if (cant == null || cant <= 0) {
                continue;
            }
            Producto producto = productoRepo.findById(e.getKey())
                    .orElseThrow(() -> new NegocioException("Producto no valido."));
            DetallePedido d = new DetallePedido();
            d.setPedido(pedido);
            d.setProducto(producto);
            d.setCantidad(cant);
            d.setPrecioUnit(producto.getPrecio());
            pedido.getDetalles().add(d);
        }
        if (pedido.getDetalles().isEmpty()) {
            throw new NegocioException("Agregue al menos un producto con cantidad mayor a 0.");
        }
        return pedidoRepo.save(pedido);
    }

    /** CU: Confirmar pedido. Verifica que exista stock en planta para cada item. */
    @Transactional
    public void confirmar(Long pedidoId) {
        Pedido pedido = pedidoRepo.findById(pedidoId)
                .orElseThrow(() -> new NegocioException("Pedido no encontrado."));
        if (!Estados.REGISTRADO.equals(pedido.getEstado())) {
            throw new NegocioException("Solo se pueden confirmar pedidos en estado REGISTRADO.");
        }
        for (DetallePedido d : pedido.getDetalles()) {
            int disponible = stockRepo.findByProductoId(d.getProducto().getId())
                    .map(StockPlanta::getCantidad).orElse(0);
            if (disponible < d.getCantidad()) {
                throw new NegocioException("Stock insuficiente de '" + d.getProducto().getNombre()
                        + "': solicitado " + d.getCantidad() + ", disponible " + disponible + ".");
            }
        }
        pedido.setEstado(Estados.CONFIRMADO);
    }

    @Transactional(readOnly = true)
    public List<Pedido> misPedidos(String username) {
        return pedidoRepo.findByUsuarioUsernameOrderByFechaDesc(username);
    }

    @Transactional(readOnly = true)
    public List<Pedido> porEstado(String estado) {
        return pedidoRepo.findByEstadoOrderByFechaAsc(estado);
    }
}
