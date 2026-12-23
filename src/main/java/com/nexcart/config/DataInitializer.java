package com.nexcart.config;

import com.nexcart.entity.Address;
import com.nexcart.entity.Category;
import com.nexcart.entity.Product;
import com.nexcart.entity.User;
import com.nexcart.enums.Role;
import com.nexcart.repository.AddressRepository;
import com.nexcart.repository.CategoryRepository;
import com.nexcart.repository.ProductRepository;
import com.nexcart.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (!userRepository.existsByEmail("admin@nexcart.com")) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@nexcart.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            log.info("Seeded demo ADMIN account: admin@nexcart.com / admin123");
        }

        if (!userRepository.existsByEmail("user@nexcart.com")) {
            User demoUser = new User();
            demoUser.setName("Demo Customer");
            demoUser.setEmail("user@nexcart.com");
            demoUser.setPassword(passwordEncoder.encode("user123"));
            demoUser.setRole(Role.USER);
            User savedUser = userRepository.save(demoUser);

            Address address = new Address();
            address.setStreet("221B MG Road");
            address.setCity("Bengaluru");
            address.setState("Karnataka");
            address.setPincode("560001");
            address.setCountry("India");
            address.setUser(savedUser);
            addressRepository.save(address);

            log.info("Seeded demo USER account: user@nexcart.com / user123");
        }
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0) {
            return;
        }

        Category laptops = saveCategory("Laptops");
        Category mobiles = saveCategory("Mobiles");
        Category earphones = saveCategory("Earphones");
        Category tv = saveCategory("TV");
        Category smartwatches = saveCategory("Smartwatches");
        Category accessories = saveCategory("Accessories");

        List<Product> products = List.of(
                // Mobiles
                createProduct("Samsung s23", "Compact flagship 5G smartphone with Snapdragon 8 Gen 2, 120Hz AMOLED display, and pro-grade triple camera.", "Samsung", "50000.00", 5, mobiles),
                createProduct("Samsung s24", "Next-gen AI smartphone with 6.2-inch Dynamic AMOLED 2X display, long battery life, and 7 years of updates.", "Samsung", "87000.00", 123, mobiles),
                createProduct("Samsung s25", "Ultra flagship smartphone featuring top-tier camera array, titanium frame, and Galaxy AI features.", "Samsung", "127000.00", 25, mobiles),
                createProduct("Vivo t2x", "Slim 5G smartphone with 5000mAh battery, smooth 120Hz display, and fast charging support.", "Vivo", "27000.00", 40, mobiles),
                createProduct("Vivo y21", "Budget-friendly everyday smartphone with large HD+ display and reliable all-day battery life.", "Vivo", "23000.00", 50, mobiles),
                createProduct("Vivo v11 pro", "Stylish smartphone featuring vivid AMOLED display, in-display fingerprint sensor, and dual rear cameras.", "Vivo", "89000.00", 18, mobiles),

                // Laptops
                createProduct("Apple MacBook Air M2", "13.6-inch Liquid Retina display, Apple M2 chip, 8GB RAM, 256GB SSD, up to 18-hour battery life.", "Apple", "89990.00", 12, laptops),
                createProduct("HP Pavilion 15", "15.6-inch FHD IPS display, Intel Core i5 13th Gen, 16GB RAM, 512GB NVMe SSD, backlit keyboard.", "HP", "62990.00", 18, laptops),
                createProduct("Dell Inspiron 15", "Reliable everyday laptop with Intel Core i5, 16GB RAM, 512GB SSD, and anti-glare 120Hz display.", "Dell", "54990.00", 20, laptops),
                createProduct("Lenovo ThinkPad E14", "Business-grade 14-inch laptop with Ryzen 5, spill-resistant keyboard, and durable aluminum lid.", "Lenovo", "58500.00", 14, laptops),
                createProduct("ASUS VivoBook 16", "Big 16-inch WUXGA display, Intel Core i7, 16GB RAM, 512GB SSD, slim lightweight body.", "ASUS", "71990.00", 9, laptops),
                createProduct("Acer Aspire 5", "Value coding laptop with Core i3 12th Gen, 8GB RAM, 512GB SSD, and crisp FHD screen.", "Acer", "38990.00", 25, laptops),

                // Earphones
                createProduct("boAt Airdopes 141", "True wireless earbuds with 42H playback, ENx noise cancellation, and IPX4 sweat resistance.", "boAt", "1299.00", 80, earphones),
                createProduct("OnePlus Buds Z2", "Active noise cancellation up to 40dB, 11mm bass drivers, and Warp Charge support.", "OnePlus", "4499.00", 45, earphones),
                createProduct("Realme Buds Air 6", "Hi-Res LDAC audio, 50dB smart ANC, dual-device connection, and 40H total battery life.", "Realme", "3299.00", 60, earphones),
                createProduct("JBL Tune 230NC", "Pure Bass sound with Active Noise Cancelling, 4 mics for clear calls, and 40H battery.", "JBL", "4999.00", 35, earphones),
                createProduct("Sony WF-C500", "Lightweight compact earbuds with DSEE upscaling, IPX4 rating, and balanced studio sound.", "Sony", "5990.00", 28, earphones),
                createProduct("Apple AirPods Pro 2", "H2 chip, adaptive noise cancellation, spatial audio, and USB-C MagSafe charging case.", "Apple", "21900.00", 16, earphones),

                // TV
                createProduct("Mi 43-inch Smart TV 4K", "43-inch bezel-less 4K HDR Google TV with Dolby Audio, 30W speakers, and built-in Chromecast.", "Xiaomi", "24999.00", 15, tv),
                createProduct("Samsung 43-inch Crystal 4K", "Vibrant Crystal Processor 4K UHD TV with HDR10+, PurColor, and smart Tizen OS.", "Samsung", "32990.00", 12, tv),
                createProduct("Sony Bravia 50-inch 4K", "50-inch X1 4K HDR Google TV with Triluminos Pro colors and clear bass Dolby Atmos.", "Sony", "52990.00", 8, tv),
                createProduct("LG 55-inch OLED 4K", "Stunning self-lit OLED pixels, 120Hz gaming mode, Dolby Vision IQ, and WebOS smart platform.", "LG", "94990.00", 5, tv),

                // Smartwatches
                createProduct("Fire-Boltt Ninja Call Pro", "1.83-inch HD Bluetooth calling smartwatch with 100+ sports modes and SpO2 monitor.", "Fire-Boltt", "1499.00", 70, smartwatches),
                createProduct("Noise ColorFit Pro 5", "1.85-inch AMOLED display, Bluetooth calling, SOS feature, and 7-day battery backup.", "Noise", "3499.00", 42, smartwatches),
                createProduct("Samsung Galaxy Watch 6", "Wear OS smartwatch with Sapphire glass, advanced sleep coaching, and body composition sensor.", "Samsung", "24999.00", 14, smartwatches),
                createProduct("Apple Watch SE 2nd Gen", "Crash detection, heart rate alerts, swimproof design, and seamless iPhone integration.", "Apple", "27900.00", 11, smartwatches),

                // Accessories
                createProduct("Anker 65W GaN Charger", "Compact dual USB-C and USB-A fast charger suitable for laptops, tablets, and phones.", "Anker", "2999.00", 50, accessories),
                createProduct("Spigen USB-C 7-in-1 Hub", "Aluminum hub with 4K HDMI, USB 3.0 ports, SD/microSD slots, and 100W PD pass-through.", "Spigen", "2499.00", 38, accessories),
                createProduct("Keychron K2 Mechanical Keyboard", "Wireless Bluetooth 75% mechanical keyboard with tactile brown switches and RGB backlight.", "Keychron", "7999.00", 19, accessories),
                createProduct("Logitech MX Master 3S", "Ergonomic productivity mouse with 8K DPI sensor, quiet clicks, and MagSpeed scrolling.", "Logitech", "8495.00", 22, accessories)
        );

        productRepository.saveAll(products);
        log.info("Seeded {} categories and {} sample products.", 6, products.size());
    }

    private Category saveCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return categoryRepository.save(c);
    }

    private Product createProduct(String name, String description, String brand, String price, int quantity, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setBrand(brand);
        product.setPrice(new BigDecimal(price));
        product.setQuantity(quantity);
        product.setCategory(category);
        product.setImageUrl("/images/" + category.getName().toLowerCase() + ".jpg");
        return product;
    }
}
