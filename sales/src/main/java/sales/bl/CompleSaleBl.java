package sales.bl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import sales.entity.Sale;
import sales.repository.SaleRepository;
import sales.services.ProductService; // Feign Client
import sales.services.AccountingService;
import sales.dto.ProductDto;
import sales.dto.ProductInfoRequestDto;
import sales.dto.JournalDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class CompleSaleBl {

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private ProductService productService; // Feign Client

    @Autowired
    private AccountingService accountingService;

    /**
     * Creates a new Sale based on ProductDto information
     * 
     * @param productDto The product information to create a sale for
     * @param productId  The ID of the product being sold
     * @param quantity   The quantity to sell
     * @return The created Sale entity
     */
    private Sale createSale(ProductDto productDto, Integer productId, Integer quantity) {
        if (productDto == null) {
            throw new IllegalArgumentException("ProductDto cannot be null");
        }

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than 0");
        }

        // Generate a unique sale number
        String saleNumber = "SALE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        // Create the sale - assuming productId will be set separately or retrieved from
        // a product service
        Sale sale = new Sale();
        sale.setSaleNumber(saleNumber);
        sale.setProductId(productId);
        sale.setQuantity(quantity);
        sale.setUnitPrice(productDto.getPrice());

        // Calculate total amount
        BigDecimal totalAmount = productDto.getPrice().multiply(BigDecimal.valueOf(quantity));
        sale.setTotalAmount(totalAmount);

        return sale;
    }

    /**
     * Creates and persists a new Sale based on ProductDto information
     * 
     * @param productDto The product information to create a sale for
     * @param productId  The ID of the product being sold
     * @param quantity   The quantity to sell
     * @return The persisted Sale entity with generated ID
     */
    @Transactional(propagation = Propagation.REQUIRED)
    public Sale createAndSaveSale(Integer productId, Integer quantity) {
        // 1️⃣ Obtener producto desde warehouse-service
        ProductDto productDto = productService.getProductById(productId);

        if (productDto == null)
            throw new IllegalArgumentException("Product with ID " + productId + " not found");
        if (productDto.getStockQuantity() < quantity)
            throw new IllegalArgumentException(
                    "Insufficient stock. Available: " + productDto.getStockQuantity() + ", Requested: " + quantity);

        // 2️⃣ Crear venta
        Sale sale = createSale(productDto, productDto.getId(), quantity);

        // 3️⃣ Actualizar stock vía warehouse-service
        ProductInfoRequestDto requestDto = new ProductInfoRequestDto();
        requestDto.setId(productDto.getId());
        requestDto.setQuantity(productDto.getStockQuantity() - quantity);

        ProductDto updatedProduct = productService.updateStock(requestDto);

        System.out.println("📦 Stock actualizado para producto " + productDto.getName() + ": "
                + updatedProduct.getStockQuantity());

        // 4️⃣ Registrar asientos contables vía AccountingService
        registerSaleInJournal(sale);

        // 5️⃣ Persistir venta en la base local
        return saleRepository.save(sale);
    }

    /**
     * Registers accounting entries for a sale transaction
     * Creates debit entry for Accounts Receivable and credit entry for Sales
     * Revenue
     * 
     * @param sale The sale to register in the journal
     */
    private void registerSaleInJournal(Sale sale) {
        // Constants for account codes and names
        final String ACCOUNTS_RECEIVABLE_CODE = "1200";
        final String ACCOUNTS_RECEIVABLE_NAME = "Cuentas por Cobrar";
        final String SALES_REVENUE_CODE = "4100";
        final String SALES_REVENUE_NAME = "Ingresos por Ventas";
        final String CREATED_BY = "SISTEMA_VENTAS";
        final String DEPARTMENT = "VENTAS";

        // Create debit entry for Accounts Receivable
        JournalDto debitDto = new JournalDto();
        debitDto.setAccountCode(ACCOUNTS_RECEIVABLE_CODE);
        debitDto.setAccountName(ACCOUNTS_RECEIVABLE_NAME);
        debitDto.setDescription("Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId());
        debitDto.setAmount(sale.getTotalAmount());
        debitDto.setBalanceType("D");
        debitDto.setCreatedBy(CREATED_BY);
        debitDto.setDepartment(DEPARTMENT);
        debitDto.setTransactionDate(LocalDate.now());
        debitDto.setReferenceNumber(sale.getSaleNumber());
        debitDto.setNotes("Registro automático por venta de producto");

        JournalDto creditDto = new JournalDto();
        creditDto.setAccountCode(SALES_REVENUE_CODE);
        creditDto.setAccountName(SALES_REVENUE_NAME);
        creditDto.setDescription("Venta - " + sale.getSaleNumber() + " - Producto ID: " + sale.getProductId());
        creditDto.setAmount(sale.getTotalAmount());
        creditDto.setBalanceType("C");
        creditDto.setCreatedBy(CREATED_BY);
        creditDto.setDepartment(DEPARTMENT);
        creditDto.setTransactionDate(LocalDate.now());
        creditDto.setReferenceNumber(sale.getSaleNumber());
        creditDto.setNotes("Registro automático por venta de producto");

        // Register both journal entries
        try {
            accountingService.createJournal(debitDto);
            accountingService.createJournal(creditDto);

            // Log successful registration (optional)
            System.out.println("Registered journal entries for sale " + sale.getSaleNumber());
        } catch (Exception e) {
            // Log error but don't fail the sale transaction
            System.err.println(
                    "Error registering journal entries for sale " + sale.getSaleNumber() + ": " + e.getMessage());
            // In a production system, you might want to implement a compensation mechanism
            // or queue the journal entries for retry
        }
    }

    /**
     * Finds a sale by its sale number
     * 
     * @param saleNumber The unique sale number
     * @return The Sale entity if found, null otherwise
     */
    public Sale findBySaleNumber(String saleNumber) {
        return saleRepository.findBySaleNumber(saleNumber).orElse(null);
    }
}
