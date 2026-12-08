package pe.utp.sanroque.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.utp.sanroque.model.Producto;
import pe.utp.sanroque.model.StockPlanta;
import pe.utp.sanroque.repository.ProductoRepository;
import pe.utp.sanroque.repository.StockPlantaRepository;

import java.util.List;

@Service
public class StockService {

    private final StockPlantaRepository stockRepo;
    private final ProductoRepository productoRepo;

    public StockService(StockPlantaRepository stockRepo, ProductoRepository productoRepo) {
        this.stockRepo = stockRepo;
        this.productoRepo = productoRepo;
    }

    @Transactional(readOnly = true)
    public List<StockPlanta> listar() {
        return stockRepo.findAllByOrderByProductoNombreAsc();
    }

    /** Ingreso de produccion terminada a planta. */
    @Transactional
    public void ingresar(Long productoId, int cantidad) {
        if (cantidad <= 0) {
            throw new NegocioException("La cantidad debe ser mayor a 0.");
        }
        Producto producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new NegocioException("Producto no valido."));
        StockPlanta stock = stockRepo.findForUpdate(productoId).orElseGet(() -> {
            StockPlanta nuevo = new StockPlanta();
            nuevo.setProducto(producto);
            nuevo.setCantidad(0);
            return nuevo;
        });
        stock.setCantidad(stock.getCantidad() + cantidad);
        stockRepo.save(stock);
    }
}
