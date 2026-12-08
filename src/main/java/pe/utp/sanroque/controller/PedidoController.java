package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.utp.sanroque.model.Estados;
import pe.utp.sanroque.model.Pedido;
import pe.utp.sanroque.repository.ClienteRepository;
import pe.utp.sanroque.repository.ProductoRepository;
import pe.utp.sanroque.service.NegocioException;
import pe.utp.sanroque.service.PedidoService;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;

    public PedidoController(PedidoService pedidoService, ClienteRepository clienteRepo,
                            ProductoRepository productoRepo) {
        this.pedidoService = pedidoService;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("clientes", clienteRepo.findAllByOrderByNombreAsc());
        model.addAttribute("productos", productoRepo.findByActivoTrueOrderByNombreAsc());
        return "pedidos/nuevo";
    }

    /** Los campos de cantidad llegan como cant_<idProducto>. */
    @PostMapping
    public String crear(@RequestParam Long clienteId,
                        @RequestParam Map<String, String> params,
                        Principal principal, RedirectAttributes ra) {
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (e.getKey().startsWith("cant_") && e.getValue() != null && !e.getValue().isBlank()) {
                try {
                    cantidades.put(Long.valueOf(e.getKey().substring(5)), Integer.valueOf(e.getValue().trim()));
                } catch (NumberFormatException ex) {
                    ra.addFlashAttribute("error", "Las cantidades deben ser numeros enteros.");
                    return "redirect:/pedidos/nuevo";
                }
            }
        }
        try {
            Pedido p = pedidoService.crear(principal.getName(), clienteId, cantidades);
            ra.addFlashAttribute("ok", "Pedido N.º " + p.getId() + " registrado correctamente.");
            return "redirect:/pedidos/mis-pedidos";
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/pedidos/nuevo";
        }
    }

    @GetMapping("/mis-pedidos")
    public String misPedidos(Principal principal, Model model) {
        model.addAttribute("pedidos", pedidoService.misPedidos(principal.getName()));
        return "pedidos/mis-pedidos";
    }

    @GetMapping("/confirmar")
    public String porConfirmar(Model model) {
        model.addAttribute("pedidos", pedidoService.porEstado(Estados.REGISTRADO));
        return "pedidos/confirmar";
    }

    @PostMapping("/confirmar/{id}")
    public String confirmar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            pedidoService.confirmar(id);
            ra.addFlashAttribute("ok", "Pedido N.º " + id + " confirmado.");
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/confirmar";
    }
}
