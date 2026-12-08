package pe.utp.sanroque.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.sanroque.model.*;
import pe.utp.sanroque.repository.*;

import java.time.LocalDateTime;

@Service
public class DespachoService {

    private final PedidoRepository pedidoRepo;
    private final StockPlantaRepository stockRepo;
    private final GuiaDespachoRepository guiaRepo;
    private final UsuarioRepository usuarioRepo;

    public DespachoService(PedidoRepository pedidoRepo, StockPlantaRepository stockRepo,
                           GuiaDespachoRepository guiaRepo, UsuarioRepository usuarioRepo) {
        this.pedidoRepo = pedidoRepo;
        this.stockRepo = stockRepo;
        this.guiaRepo = guiaRepo;
        this.usuarioRepo = usuarioRepo;
    }

    /**
     * CU: Despachar pedido. Operacion atomica (RNF-05): descuenta stock, genera la guia
     * y cambia el estado. Si cualquier paso falla, se revierte todo.
     */
    @Transactional
    public GuiaDespacho despachar(Long pedidoId, String username) {
        Pedido pedido = pedidoRepo.findById(pedidoId)
                .orElseThrow(() -> new NegocioException("Pedido no encontrado."));
        if (!Estados.CONFIRMADO.equals(pedido.getEstado())) {
            throw new NegocioException("Solo se pueden despachar pedidos CONFIRMADOS.");
        }
        Usuario usuario = usuarioRepo.findByUsername(username)
                .orElseThrow(() -> new NegocioException("Usuario no encontrado."));

        GuiaDespacho guia = new GuiaDespacho();
        guia.setPedido(pedido);
        guia.setUsuario(usuario);
        guia.setFecha(LocalDateTime.now());

        for (DetallePedido d : pedido.getDetalles()) {
            StockPlanta stock = stockRepo.findForUpdate(d.getProducto().getId())
                    .orElseThrow(() -> new NegocioException(
                            "Sin stock registrado de '" + d.getProducto().getNombre() + "'."));
            if (stock.getCantidad() < d.getCantidad()) {
                throw new NegocioException("Stock insuficiente de '" + d.getProducto().getNombre()
                        + "': solicitado " + d.getCantidad() + ", disponible " + stock.getCantidad() + ".");
            }
            stock.setCantidad(stock.getCantidad() - d.getCantidad());

            DetalleGuia dg = new DetalleGuia();
            dg.setGuia(guia);
            dg.setProducto(d.getProducto());
            dg.setCantidad(d.getCantidad());
            guia.getDetalles().add(dg);
        }
        pedido.setEstado(Estados.DESPACHADO);
        return guiaRepo.save(guia);
    }
}
