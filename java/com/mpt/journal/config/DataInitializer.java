package com.mpt.journal.config;

import com.mpt.journal.entity.*;
import com.mpt.journal.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleService roleService;

    @Autowired
    private UserService userService;

    @Autowired
    private ProductCategoryService categoryService;

    @Autowired
    private ManufacturerService manufacturerService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        initRoles();
        initAdminUser();
        initCategories();
        initManufacturers();
        initDeliveries();
        System.out.println("Данные инициализированы успешно!");
    }

    private void initRoles() {
        if (roleService.getAll().isEmpty()) {
            RoleEntity adminRole = new RoleEntity();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Администратор системы");
            roleService.save(adminRole);

            RoleEntity userRole = new RoleEntity();
            userRole.setName("USER");
            userRole.setDescription("Обычный пользователь");
            roleService.save(userRole);

            RoleEntity managerRole = new RoleEntity();
            managerRole.setName("MANAGER");
            managerRole.setDescription("Менеджер");
            roleService.save(managerRole);
        }
    }

    private void initAdminUser() {
        if (userService.getUserByUsername("admin") == null) {
            String adminPassword = System.getenv("ADMIN_PASSWORD");
            if (adminPassword == null) {
                adminPassword = "admin123";
            }

            RoleEntity adminRole = roleService.findByName("ADMIN");
            if (adminRole == null) {
                System.err.println("Роль ADMIN не найдена!");
                return;
            }

            UserEntity admin = new UserEntity();
            admin.setUsername("admin");
            admin.setEmail("admin@shop.ru");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setName("Администратор");
            admin.setRole(adminRole);
            admin.setEnabled(true);

            userService.save(admin);
            System.out.println("Администратор создан: admin / " + adminPassword);
        }
    }

    private void initCategories() {
        if (categoryService.getAll().isEmpty()) {
            String[][] categories = {
                {"Электроника", "Техника и электронные устройства"},
                {"Одежда", "Мужская и женская одежда"},
                // ... остальные категории
            };

            for (String[] categoryData : categories) {
                ProductCategoryEntity category = new ProductCategoryEntity();
                category.setName(categoryData[0]);
                category.setDescription(categoryData[1]);
                categoryService.save(category);
            }
        }
    }

    private void initManufacturers() {
        if (manufacturerService.getAll().isEmpty()) {
            String[][] manufacturers = {
                {"Samsung", "Южная Корея", "Сеул"},
                {"Apple", "США", "Купертино"},
                // ... остальные производители
            };

            for (String[] manData : manufacturers) {
                ManufacturerEntity manufacturer = new ManufacturerEntity();
                manufacturer.setName(manData[0]);
                manufacturer.setCountry(manData[1]);
                manufacturer.setAddress(manData[2]);
                manufacturerService.save(manufacturer);
            }
        }
    }

    private void initDeliveries() {
        if (deliveryService.getAll().isEmpty()) {
            Object[][] deliveries = {
                {"Курьерская доставка", "Быстрая доставка курьером", 300.0, "1-2 дня"},
                // ... остальные способы доставки
            };

            for (Object[] delData : deliveries) {
                DeliveryEntity delivery = new DeliveryEntity();
                delivery.setType((String) delData[0]);
                delivery.setDescription((String) delData[1]);
                delivery.setCost((Double) delData[2]);
                delivery.setDeliveryTime((String) delData[3]);
                deliveryService.save(delivery);
            }
        }
    }
}