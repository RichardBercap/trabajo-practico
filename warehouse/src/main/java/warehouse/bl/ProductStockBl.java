package warehouse.bl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import warehouse.entity.Product;
import warehouse.exception.ProductNotFoundException;
import warehouse.repository.ProductRepository;

@Service
public class ProductStockBl {
    
    @Autowired
    private ProductRepository productRepository;
    
    public Product getProductById(Integer id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found"));
    }
    
    /**
     * Updates the stock information of a product
     * @param id The ID of the product to update
     * @param stockQuantity The new stock quantity
     * @return The updated Product entity
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Product updateProductStock(Integer id, Integer stockQuantity) {
        
        // 1. Validar la cantidad de stock
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }
        
        // 2. Buscar el producto existente en la base de datos
        Product productToUpdate = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + id + " not found"));
        
        // 3. Actualizar solo el campo de stock
        productToUpdate.setStockQuantity(stockQuantity);
        
        // 4. Guardar y devolver el producto actualizado
        return productRepository.save(productToUpdate);
    }
    
}