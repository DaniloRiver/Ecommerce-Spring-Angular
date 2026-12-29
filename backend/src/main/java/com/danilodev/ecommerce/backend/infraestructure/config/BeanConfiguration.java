package com.danilodev.ecommerce.backend.infraestructure.config;

import com.danilodev.ecommerce.backend.application.*;
import com.danilodev.ecommerce.backend.domain.port.IAccountingRepository;
import com.danilodev.ecommerce.backend.domain.port.ICategoryRepository;
import com.danilodev.ecommerce.backend.domain.port.IOrderRepository;
import com.danilodev.ecommerce.backend.domain.port.IProductRepository;
import com.danilodev.ecommerce.backend.domain.port.IUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public UploadFile uploadFile(@Value("${app.upload-dir}") String uploadDir,
                                 @Value("${app.backend-url}") String backendUrl) {
        return new UploadFile(uploadDir, backendUrl);
    }

    @Bean
    public UserService userService(IUserRepository iUserRepository) {
        return new UserService(iUserRepository);
    }

    @Bean
    public CategoryService categoryService(ICategoryRepository iCategoryRepository) {
        return new CategoryService(iCategoryRepository);
    }

    @Bean
    public ProductService productService(IProductRepository iProductRepository, UploadFile uploadFile) {
        return new ProductService(iProductRepository, uploadFile);
    }

    @Bean
    public OrderService orderService(IOrderRepository iOrderRepository, IProductRepository iProductRepository) {
        return new OrderService(iOrderRepository, iProductRepository);
    }

    @Bean
    public AccountingService accountingService(IAccountingRepository accounting, IOrderRepository orders,
                                               IUserRepository users, IProductRepository products) {
        return new AccountingService(accounting, orders, users, products);
    }

    @Bean
    public RegistrationService registrationService(IUserRepository iUserRepository) {
        return new RegistrationService(iUserRepository);
    }
}
