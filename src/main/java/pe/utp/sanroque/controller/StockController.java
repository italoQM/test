package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.utp.sanroque.repository.ProductoRepository;
import pe.utp.sanroque.service.NegocioException;
import pe.utp.sanroque.service.StockService;

@Controller
public class StockController {

    private final StockService stockService;
    private final ProductoRepository productoRepo;

    public StockController(StockService stockService, ProductoRepository productoRepo) {
        this.stockService = stockService;
        this.productoRepo = productoRepo;
    }

    @GetMapping("/stock/planta")
    public String planta(Model model) {
        model.addAttribute("stocks", stockService.listar());
        model.addAttribute("productos", productoRepo.findByActivoTrueOrderByNombreAsc());
        return "stock/planta";
    }

    @PostMapping("/stock/planta/ingreso")
    public String ingreso(@RequestParam Long productoId, @RequestParam int cantidad, RedirectAttributes ra) {
        try {
            stockService.ingresar(productoId, cantidad);
            ra.addFlashAttribute("ok", "Ingreso de " + cantidad + " unidades registrado en planta.");
        } catch (NegocioException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/stock/planta";
    }
}
