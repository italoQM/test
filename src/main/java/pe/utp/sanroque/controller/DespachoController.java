package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.utp.sanroque.model.Estados;
import pe.utp.sanroque.model.GuiaDespacho;
import pe.utp.sanroque.service.DespachoService;
import pe.utp.sanroque.service.NegocioException;
import pe.utp.sanroque.service.PedidoService;

import java.security.Principal;

@Controller
public class DespachoController {

    private final DespachoService despachoService;
    private final PedidoService pedidoService;

    public DespachoController(DespachoService despachoService, PedidoService pedidoService) {
        this.despachoService = despachoService;
        this.pedidoService = pedidoService;
    }

    @GetMapping("/despachos/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("pedidos", pedidoService.porEstado(Estados.CONFIRMADO));
        return "despachos/nuevo";
    }

    @PostMapping("/despachos/{pedidoId}")
    public String despachar(@PathVariable Long pedidoId, Principal principal, RedirectAttributes ra) {
        try {
            GuiaDespacho g = despachoService.despachar(pedidoId, principal.getName());
            ra.addFlashAttribute("ok", "Pedido N.º " + pedidoId + " despachado. Guia N.º " + g.getId() + " generada.");
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/despachos/nuevo";
    }
}
