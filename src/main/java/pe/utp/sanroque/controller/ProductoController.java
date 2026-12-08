package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.utp.sanroque.repository.ProductoRepository;

@Controller
public class ProductoController {

    private final ProductoRepository productoRepo;

    public ProductoController(ProductoRepository productoRepo) {
        this.productoRepo = productoRepo;
    }

    @GetMapping("/productos")
    public String listar(Model model) {
        model.addAttribute("productos", productoRepo.findByActivoTrueOrderByNombreAsc());
        return "productos";
    }
}
