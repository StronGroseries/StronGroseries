package com.groseries.application.service;

import com.groseries.application.dto.ProductDto;
import com.groseries.application.dto.PriceHistoryDto;
import com.groseries.application.mapper.ProductMapper;
import com.groseries.application.validation.Validator;
import com.groseries.domain.entity.Product;
import com.groseries.domain.entity.ProductPrice;
import com.groseries.domain.exception.EntityNotFoundException;
import com.groseries.domain.exception.ValidationException;
import com.groseries.domain.repository.ProductPriceRepository;
import com.groseries.domain.repository.ProductRepository;
import com.groseries.domain.repository.StoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository;
    private final ProductPriceRepository priceRepository;
    private final StoreRepository storeRepository;

    public ProductService(ProductRepository productRepository, ProductPriceRepository priceRepository, StoreRepository storeRepository) {
        this.productRepository = productRepository;
        this.priceRepository = priceRepository;
        this.storeRepository = storeRepository;
    }

    public List<ProductDto> getAllProducts() {
        log.debug("Obteniendo todos los productos");
        return productRepository.findAll().stream()
            .map(this::toDtoWithStoreAndPrice)
            .collect(Collectors.toList());
    }

    public List<ProductDto> getProductsByStore(Long storeId) {
        log.debug("Obteniendo productos para tienda: {}", storeId);
        return productRepository.findByStoreId(storeId).stream()
            .map(this::toDtoWithStoreAndPrice)
            .collect(Collectors.toList());
    }

    public List<ProductDto> getRecurrentProductsByStore(Long storeId) {
        log.debug("Obteniendo productos recurrentes para tienda: {}", storeId);
        return productRepository.findRecurrentByStoreId(storeId).stream()
            .map(this::toDtoWithStoreAndPrice)
            .collect(Collectors.toList());
    }

    public ProductDto getProductById(Long id) {
        log.debug("Obteniendo producto por id: {}", id);
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Producto", id));
        return toDtoWithStoreAndPrice(product);
    }

    public ProductDto createProduct(ProductDto dto) {
        log.info("Creando nuevo producto: {}", dto.name());
        validateProduct(dto);
        Product saved = productRepository.save(ProductMapper.toEntity(dto));
        if (dto.currentPrice() != null) {
            ProductPrice price = new ProductPrice();
            price.setProductId(saved.getId());
            price.setPrice(dto.currentPrice());
            price.setEffectiveDate(java.time.LocalDate.now());
            priceRepository.save(price);
            log.debug("Precio inicial agregado: {}", dto.currentPrice());
        }
        log.info("Producto creado exitosamente con id: {}", saved.getId());
        return toDtoWithStoreAndPrice(saved);
    }

    public ProductDto updateProduct(Long id, ProductDto dto) {
        log.info("Actualizando producto id: {}", id);
        validateProduct(dto);
        Product existing = productRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Producto", id));
        existing.setStoreId(dto.storeId());
        existing.setName(dto.name());
        existing.setBarcode(dto.barcode());
        existing.setUnit(dto.unit());
        existing.setProductType(dto.productType());
        existing.setCategory(dto.category());
        Product updated = productRepository.save(existing);
        ProductPrice price = new ProductPrice();
        price.setProductId(id);
        price.setPrice(dto.currentPrice() != null ? dto.currentPrice() : BigDecimal.ZERO);
        price.setEffectiveDate(java.time.LocalDate.now());
        priceRepository.save(price);
        log.info("Producto actualizado exitosamente: {}", id);
        return toDtoWithStoreAndPrice(updated);
    }

    public void deleteProduct(Long id) {
        log.info("Eliminando producto id: {}", id);
        if (productRepository.findById(id).isEmpty()) {
            throw new EntityNotFoundException("Producto", id);
        }
        productRepository.deleteById(id);
        log.info("Producto eliminado: {}", id);
    }

    public void addPrice(Long productId, BigDecimal price, java.time.LocalDate effectiveDate) {
        log.debug("Agregando precio {} para producto {} con fecha {}", price, productId, effectiveDate);
        if (productRepository.findById(productId).isEmpty()) {
            throw new EntityNotFoundException("Producto", productId);
        }
        ProductPrice priceEntity = new ProductPrice();
        priceEntity.setProductId(productId);
        priceEntity.setPrice(price);
        priceEntity.setEffectiveDate(effectiveDate);
        priceRepository.save(priceEntity);
    }

    public List<PriceHistoryDto> getPriceHistory(Long productId) {
        log.debug("Obteniendo historial de precios para producto: {}", productId);
        return priceRepository.findByProductId(productId).stream()
            .map(p -> new PriceHistoryDto(p.getId(), p.getProductId(), p.getPrice(), p.getEffectiveDate()))
            .collect(Collectors.toList());
    }

    private void validateProduct(ProductDto dto) {
        Validator.of(dto)
            .isNotEmpty(dto.name(), "nombre")
            .isNotNull(dto.storeId(), "tienda")
            .isNotEmpty(dto.unit(), "unidad")
            .isNotEmpty(dto.productType(), "tipo de producto")
            .hasMaxLength(dto.name(), "nombre", 255)
            .validate();
    }

    private ProductDto toDtoWithStoreAndPrice(Product product) {
        String storeName = storeRepository.findById(product.getStoreId())
            .map(s -> s.getName())
            .orElse("");
        BigDecimal currentPrice = priceRepository.findCurrentByProductId(product.getId())
            .map(p -> p.getPrice())
            .orElse(null);
        return ProductMapper.toDto(product, storeName, currentPrice);
    }
}