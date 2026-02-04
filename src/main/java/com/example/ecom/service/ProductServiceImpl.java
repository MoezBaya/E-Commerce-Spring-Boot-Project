package com.example.ecom.service;

import com.example.ecom.event.ProductUpdatedEvent;
import com.example.ecom.exceptions.APIException;
import com.example.ecom.exceptions.ResourceNotFoundException;
import com.example.ecom.mapper.ProductMapper;
import com.example.ecom.model.Cart;
import com.example.ecom.model.Category;
import com.example.ecom.model.Product;
import com.example.ecom.payload.ProductDTO;
import com.example.ecom.payload.ProductResponse;
import com.example.ecom.repositories.OrderItemRepository;
import com.example.ecom.repositories.CartRepository;
import com.example.ecom.repositories.CategoryRepository;
import com.example.ecom.repositories.ProductRepository;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final FileService fileService;
    private final ProductMapper productMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final VirusScanService virusScanService;
    private final OrderItemRepository orderItemRepository;

    @Autowired
    private EntityManager entityManager;

    public ProductServiceImpl(
            ProductRepository productRepository,
            CategoryRepository categoryRepository,
            CartRepository cartRepository,
            CartService cartService,
            FileService fileService,
            ProductMapper productMapper,
            ApplicationEventPublisher eventPublisher,
            VirusScanService virusScanService,
            OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.cartRepository = cartRepository;
        this.cartService = cartService;
        this.fileService = fileService;
        this.productMapper = productMapper;
        this.eventPublisher = eventPublisher;
        this.virusScanService = virusScanService;
        this.orderItemRepository = orderItemRepository;
    }

    // ────────────────────────────────────────────────
    //  OPÉRATIONS DE LECTURE
    // ────────────────────────────────────────────────

    @Cacheable(value = "products", key = "#pageable.pageNumber + '-' + #pageable.pageSize + '-' + #pageable.sort")
    @Override
    public ProductResponse getAllProducts(Pageable pageable) {
        log.info("Fetching all products - page: {}", pageable.getPageNumber());
        Page<Product> page = productRepository.findAll(pageable);
        return productMapper.toProductResponse(page);
    }

    @Override
    public ProductResponse getProductsByCategory(Long categoryId, Pageable pageable) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        Page<Product> page = productRepository.findByCategory(category, pageable);
        return productMapper.toProductResponse(page);
    }

    @Override
    public ProductResponse searchProducts(String keyword, Pageable pageable) {
        Page<Product> page = productRepository.findByProductNameContainingIgnoreCase(keyword, pageable);
        return productMapper.toProductResponse(page);
    }

    // ────────────────────────────────────────────────
    //  CRÉATION
    // ────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    @Override
    public ProductDTO saveProduct(Long categoryId, @Valid ProductDTO productDTO) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", categoryId));

        if (productRepository.findByProductNameIgnoreCase(productDTO.getProductName()).isPresent()) {
            throw new APIException("Product already exists with name: " + productDTO.getProductName());
        }

        sanitizeProductDTO(productDTO);

        Product product = productMapper.toEntity(productDTO);
        product.setCategory(category);
        product.setImage("default.png");
        product.setSpecialPrice(calculateSpecialPrice(product.getPrice(), product.getDiscount()));

        Product saved = productRepository.save(product);
        log.info("Product created successfully - ID: {}", saved.getProductId());

        return productMapper.toDto(saved);
    }

    // ────────────────────────────────────────────────
    //  MISE À JOUR
    // ────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    @Override
    public ProductDTO updateProduct(Long productId, @Valid ProductDTO productDTO) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        sanitizeProductDTO(productDTO);

        // Mise à jour partielle MapStruct (ignore les valeurs nulles)
        productMapper.updateEntityFromDto(productDTO, product);

        // Recalculer le prix spécial si nécessaire
        product.setSpecialPrice(calculateSpecialPrice(product.getPrice(), product.getDiscount()));

        Product updated = productRepository.save(product);

        // Publier l'événement de manière asynchrone
        eventPublisher.publishEvent(new ProductUpdatedEvent(productId));

        log.info("Product updated successfully - ID: {}", productId);
        return productMapper.toDto(updated);
    }

    // ────────────────────────────────────────────────
    //  SUPPRESSION
    // ────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    @Override
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        log.info("Deleting product ID: {} - Starting cleanup", productId);

        // 1. Retirer de tous les paniers
        // Nous utilisons cartService pour nous assurer que la logique métier (comme le calcul du prix total) est déclenchée
        List<Cart> carts = cartRepository.findCartsByProductID(productId);
        log.info("Product found in {} carts", carts.size());
        for (Cart cart : carts) {
            try {
                cartService.deleteProductFromCart(cart.getCartId(), productId);
            } catch (Exception e) {
                log.warn("Non-fatal: Could not remove product {} from cart {}: {}", productId, cart.getCartId(), e.getMessage());
            }
        }

        // 2. Gérer les OrderItems (Contrainte de clé étrangère)
        // Dans un système professionnel, nous ne supprimons pas les produits qui ont un historique de commande.
        if (orderItemRepository.existsByProduct_ProductId(productId)) {
            log.warn("Product {} has order history. Performing soft delete instead.", productId);
            product.setActive(false);
            productRepository.save(product);
            return;
        }

        // 3. Suppression finale du repository pour les produits sans historique
        productRepository.delete(product);
        log.info("Product deleted successfully - ID: {}", productId);
    }

    // ────────────────────────────────────────────────
    //  MISE À JOUR DE L'IMAGE
    // ────────────────────────────────────────────────

    @Transactional
    @CacheEvict(value = "products", allEntries = true)
    @Override
    public ProductDTO updateProductImage(Long productId, MultipartFile image) throws IOException {
        validateImage(image);

        if (!virusScanService.scanFile(image)) {
            throw new APIException("Virus detected in uploaded image or scan failed");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        String fileName = fileService.uploadFile(image);
        product.setImage(fileName);

        Product updated = productRepository.save(product);
        log.info("Product image updated - ID: {}, new image: {}", productId, fileName);

        return productMapper.toDto(updated);
    }

    // ────────────────────────────────────────────────
    //  MÉTHODES UTILITAIRES
    // ────────────────────────────────────────────────

    private void sanitizeProductDTO(ProductDTO dto) {
        if (dto.getProductName() != null) {
            dto.setProductName(Jsoup.clean(dto.getProductName(), Safelist.basic()));
        }
        if (dto.getDescription() != null) {
            dto.setDescription(Jsoup.clean(dto.getDescription(), Safelist.basic()));
        }
    }

    private double calculateSpecialPrice(double price, double discount) {
        if (price < 0 || discount < 0 || discount > 100) {
            throw new APIException("Invalid price or discount (price >= 0, 0 <= discount <= 100)");
        }
        return price - (price * discount / 100);
    }

    private void validateImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new APIException("Image file is required and cannot be empty");
        }

        if (file.getSize() > 2_000_000) {
            throw new APIException("Image size exceeds 2MB limit");
        }

        String contentType = file.getContentType();
        if (contentType == null || !List.of("image/png", "image/jpeg", "image/jpg").contains(contentType)) {
            throw new APIException("Only PNG, JPEG, JPG images are allowed");
        }
    }
}