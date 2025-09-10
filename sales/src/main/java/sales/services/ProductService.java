// sales/services/ProductService.java
package sales.services;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import sales.dto.ProductDto;
import sales.dto.ProductInfoRequestDto;

@FeignClient(name = "warehouse-service", path = "/api/products")
public interface ProductService {

    /**
     * Obtiene un producto por su ID desde warehouse-service
     */
    @GetMapping("/{id}")
    ProductDto getProductById(@PathVariable("id") Integer id);

    /**
     * Actualiza el stock de un producto en warehouse-service
     */
    @PostMapping("/update-stock")
    ProductDto updateStock(@RequestBody ProductInfoRequestDto productInfoRequestDto);

}
