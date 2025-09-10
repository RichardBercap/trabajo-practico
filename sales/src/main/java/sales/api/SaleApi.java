package sales.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import sales.bl.CompleSaleBl;
import sales.dto.SaleDto;
import sales.entity.Sale;
import sales.services.ProductService;
import sales.dto.ProductInfoRequestDto;

@RestController
@RequestMapping("/api/sales")
public class SaleApi {
    
    
    private CompleSaleBl compleSaleBl;
    private final ProductService productService;

    @Autowired
    public SaleApi(CompleSaleBl compleSaleBl, ProductService productService) {
        this.compleSaleBl = compleSaleBl;
        this.productService = productService;
    }

   @PostMapping
  public ResponseEntity<SaleDto> createSale(@Valid @RequestBody ProductInfoRequestDto productInfoRequest,
                                              @RequestParam(defaultValue = "1") Integer quantity) {
                                               
        try {
           
            productService.updateStock(productInfoRequest); // ahora está inyectado

            // Si la actualización de stock fue exitosa, continúa con la lógica de la venta
            Sale savedSale = compleSaleBl.createAndSaveSale(productInfoRequest.getId(), quantity);

            SaleDto saleDto = convertToDto(savedSale);

            return ResponseEntity.status(HttpStatus.CREATED).body(saleDto);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (Exception e) {
            // Retorna una respuesta de error con un objeto SaleDto vacío o nulo
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    /**
     * Converts a Sale entity to SaleDto
     * @param sale The Sale entity to convert
     * @return SaleDto with all the sale information
     */
    private SaleDto convertToDto(Sale sale) {
        SaleDto dto = new SaleDto();
        dto.setId(sale.getId());
        dto.setSaleNumber(sale.getSaleNumber());
        dto.setProductId(sale.getProductId());
        dto.setQuantity(sale.getQuantity());
        dto.setUnitPrice(sale.getUnitPrice());
        dto.setTotalAmount(sale.getTotalAmount());
        dto.setDiscountPercentage(sale.getDiscountPercentage());
        dto.setDiscountAmount(sale.getDiscountAmount());
        dto.setFinalAmount(sale.getFinalAmount());
        dto.setSaleDate(sale.getSaleDate());
        dto.setCustomerId(sale.getCustomerId());
        dto.setCustomerName(sale.getCustomerName());
        dto.setSalesperson(sale.getSalesperson());
        dto.setPaymentMethod(sale.getPaymentMethod());
        dto.setPaymentStatus(sale.getPaymentStatus());
        dto.setNotes(sale.getNotes());
        dto.setCreatedAt(sale.getCreatedAt());
        dto.setUpdatedAt(sale.getUpdatedAt());
        return dto;
    }

}
