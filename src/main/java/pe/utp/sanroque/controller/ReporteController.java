package pe.utp.sanroque.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.utp.sanroque.model.Estados;
import pe.utp.sanroque.repository.DevolucionRepository;
import pe.utp.sanroque.repository.GuiaDespachoRepository;
import pe.utp.sanroque.repository.PedidoRepository;
import pe.utp.sanroque.repository.StockPlantaRepository;

@Controller
public class ReporteController {

    private static final int UMBRAL_STOCK_BAJO = 50;

    private final PedidoRepository pedidoRepo;
    private final StockPlantaRepository stockRepo;
    private final GuiaDespachoRepository guiaRepo;
    private final DevolucionRepository devolucionRepo;

    public ReporteController(PedidoRepository pedidoRepo, StockPlantaRepository stockRepo,
                             GuiaDespachoRepository guiaRepo, DevolucionRepository devolucionRepo) {
        this.pedidoRepo = pedidoRepo;
        this.stockRepo = stockRepo;
        this.guiaRepo = guiaRepo;
        this.devolucionRepo = devolucionRepo;
    }

    @GetMapping("/reportes")
    public String reportes(Model model) {
        model.addAttribute("registrados", pedidoRepo.countByEstado(Estados.REGISTRADO));
        model.addAttribute("confirmados", pedidoRepo.countByEstado(Estados.CONFIRMADO));
        model.addAttribute("despachados", pedidoRepo.countByEstado(Estados.DESPACHADO));
        model.addAttribute("guias", guiaRepo.count());
        model.addAttribute("devoluciones", devolucionRepo.count());
        model.addAttribute("umbral", UMBRAL_STOCK_BAJO);
        model.addAttribute("stockBajo", stockRepo.findByCantidadLessThanOrderByCantidadAsc(UMBRAL_STOCK_BAJO));
        return "reportes";
    }
}
