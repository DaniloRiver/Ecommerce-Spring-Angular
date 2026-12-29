package com.danilodev.ecommerce.backend.application;

import com.danilodev.ecommerce.backend.domain.model.Product;
import com.danilodev.ecommerce.backend.domain.port.IProductRepository;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class ProductService {
    private final IProductRepository iProductRepository;
    private final UploadFile uploadFile;

    public ProductService(IProductRepository iProductRepository, UploadFile uploadFile) {
        this.iProductRepository = iProductRepository;
        this.uploadFile = uploadFile;
    }

    /** id nulo o 0 crea el producto; en otro caso lo actualiza. */
    public Product save(Product product, MultipartFile multipartFile) throws IOException {
        if (product.getId() == null || product.getId() == 0) {
            product.setId(null);
            product.setUrlImage(uploadFile.upload(multipartFile));
            return iProductRepository.save(product);
        }
        Product current = iProductRepository.finById(product.getId());
        product.setDateCreated(current.getDateCreated());
        boolean newImage = multipartFile != null && !multipartFile.isEmpty();
        product.setUrlImage(newImage ? uploadFile.upload(multipartFile) : current.getUrlImage());
        Product saved = iProductRepository.save(product);
        if (newImage) {
            uploadFile.delete(current.getUrlImage());
        }
        return saved;
    }

    public Iterable<Product> findAll() {
        return iProductRepository.findAll();
    }

    public Product findById(Integer id) {
        return iProductRepository.finById(id);
    }

    public void deleteById(Integer id) throws IOException {
        Product product = findById(id);
        iProductRepository.deleteById(id);
        uploadFile.delete(product.getUrlImage());
    }
}
