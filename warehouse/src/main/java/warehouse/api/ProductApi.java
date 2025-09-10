package warehouse.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import warehouse.bl.ProductStockBl;
import warehouse.dto.ProductDto;
import warehouse.entity.Product;
import warehouse.exception.ProductNotFoundException;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/products")
public class ProductApi {

    private final ProductStockBl productStockBl;

    @Autowired
    public ProductApi(ProductStockBl productStockBl) {
        this.productStockBl = productStockBl;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Integer id) {
        try {
            Product product = productStockBl.getProductById(id);
            ProductDto productDto = convertToDto(product);
            return ResponseEntity.ok(productDto);
        } catch (ProductNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        }
    }

     @PostMapping("/update-stock")
    public ResponseEntity<ProductDto> updateProductStock(@Valid @RequestBody ProductDto productDto) {
        try {
            System.out.println("Entrando al método updateProductStock");
            // 1. Llama al método de la capa BL con los argumentos correctos
            Product updatedProduct = productStockBl.updateProductStock(
                productDto.getId(), 
                productDto.getStockQuantity()
            );

            // 2. Convierte la entidad actualizada de vuelta a DTO
            ProductDto updatedProductDto = convertToDto(updatedProduct);
            return ResponseEntity.ok(updatedProductDto);

        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        } catch (ProductNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", e);
        }
    }

     private ProductDto convertToDto(Product product) {
      
        if (product == null) {
            return null;
        }
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setStockQuantity(product.getStockQuantity());
        return dto;
    }

    private Product convertToEntity(ProductDto dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setStockQuantity(dto.getStockQuantity());
        // Se recomienda pasar la lógica de conversión completa al servicio (BL)
        // para manejar los demás campos o validaciones necesarias.
        return product;
    }
}