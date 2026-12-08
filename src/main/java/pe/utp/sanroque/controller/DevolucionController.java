package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.utp.sanroque.repository.ClienteRepository;
import pe.utp.sanroque.repository.ProductoRepository;
import pe.utp.sanroque.service.DevolucionService;
import pe.utp.sanroque.service.NegocioException;

import java.security.Principal;

@Controller
public class DevolucionController {

    private final DevolucionService devolucionService;
    private final ClienteRepository clienteRepo;
    private final ProductoRepository productoRepo;

    public DevolucionController(DevolucionService devolucionService, ClienteRepository clienteRepo,
                                ProductoRepository productoRepo) {
        this.devolucionService = devolucionService;
        this.clienteRepo = clienteRepo;
        this.productoRepo = productoRepo;
    }

    @GetMapping("/devoluciones/nueva")
    public String nueva(Model model) {
        model.addAttribute("clientes", clienteRepo.findAllByOrderByNombreAsc());
        model.addAttribute("productos", productoRepo.findByActivoTrueOrderByNombreAsc());
        model.addAttribute("ultimas", devolucionService.ultimas());
        return "devoluciones/nueva";
    }

    @PostMapping("/devoluciones")
    public String registrar(@RequestParam Long clienteId, @RequestParam Long productoId,
                            @RequestParam int cantidad, @RequestParam String motivo,
                            Principal principal, RedirectAttributes ra) {
        try {
            devolucionService.registrar(principal.getName(), clienteId, productoId, cantidad, motivo);
            ra.addFlashAttribute("ok", "Devolucion registrada y stock de planta actualizado.");
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/devoluciones/nueva";
    }
}
