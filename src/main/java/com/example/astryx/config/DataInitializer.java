package com.example.astryx.config;

import com.example.astryx.entity.Component;
import com.example.astryx.entity.User;
import com.example.astryx.repository.ComponentRepository;
import com.example.astryx.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DataInitializer implements CommandLineRunner {

    private final ComponentRepository componentRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String IMG_BASE = "https://placehold.co/280x180";

    private static final java.util.Map<String, String> CAT_COLOR = java.util.Map.of(
        "CPU",         "7c3aed/ffffff",
        "MOTHERBOARD", "6d28d9/ffffff",
        "GPU",         "4f46e5/ffffff",
        "RAM",         "0284c7/ffffff",
        "PSU",         "059669/ffffff",
        "SSD",         "0891b2/ffffff",
        "COOLER",      "0369a1/ffffff",
        "CASE",        "64748b/ffffff",
        "MONITOR",     "1e293b/ffffff"
    );

    public DataInitializer(ComponentRepository componentRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.componentRepository = componentRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedComponents();
        seedUsers();
    }

    private String img(String category, String label) {
        String colors = CAT_COLOR.getOrDefault(category, "7c3aed/ffffff");
        String text = label.replace(" ", "+").replace("\"", "");
        return IMG_BASE + "/" + colors + "?text=" + text;
    }

    private void seedComponents() {
        migrateExistingImages();

        seedCategoryIfEmpty("CPU", List.of(
            c("CPU", "Intel", "Intel Core i5-13400F",
              "8500.00", "LGA1700", null, 65, null, 15,
              "6P+4E ядер, 16 потоків, до 4.6 GHz, без вбудованої графіки",
              img("CPU", "i5-13400F")),
            c("CPU", "AMD", "AMD Ryzen 5 7600X",
              "9200.00", "AM5", null, 105, null, 12,
              "6 ядер, 12 потоків, до 5.3 GHz, архітектура Zen 4",
              img("CPU", "Ryzen+5+7600X")),
            c("CPU", "Intel", "Intel Core i9-13900K",
              "18500.00", "LGA1700", null, 125, null, 8,
              "8P+16E ядер, 32 потоки, до 5.8 GHz, флагман для ентузіастів",
              img("CPU", "i9-13900K")),
            c("CPU", "AMD", "AMD Ryzen 7 7700X",
              "14500.00", "AM5", null, 105, null, 10,
              "8 ядер, 16 потоків, до 5.4 GHz, ідеальний баланс ціни/продуктивності",
              img("CPU", "Ryzen+7+7700X")),
            c("CPU", "Intel", "Intel Core i7-13700K",
              "15800.00", "LGA1700", null, 125, null, 9,
              "8P+8E ядер, 24 потоки, до 5.4 GHz, відмінний вибір для ігор та роботи",
              img("CPU", "i7-13700K")),
            c("CPU", "AMD", "AMD Ryzen 9 7950X",
              "28000.00", "AM5", null, 170, null, 5,
              "16 ядер, 32 потоки, до 5.7 GHz, топовий процесор для контент-креаторів",
              img("CPU", "Ryzen+9+7950X")),
            c("CPU", "AMD", "AMD Ryzen 5 5600X",
              "6200.00", "AM4", null, 65, null, 20,
              "6 ядер, 12 потоків, до 4.6 GHz, чудовий бюджетний варіант",
              img("CPU", "Ryzen+5+5600X")),
            c("CPU", "Intel", "Intel Core i3-12100F",
              "3800.00", "LGA1700", null, 58, null, 25,
              "4 ядра, 8 потоків, до 4.3 GHz, найкращий бюджетний процесор",
              img("CPU", "i3-12100F"))
        ));

        seedCategoryIfEmpty("MOTHERBOARD", List.of(
            c("MOTHERBOARD", "ASUS", "ASUS PRIME B760-PLUS",
              "5400.00", "LGA1700", null, null, null, 12,
              "Чіпсет Intel B760, DDR5, PCIe 4.0, підтримка Intel 12/13 Gen",
              img("MOTHERBOARD", "B760-PLUS")),
            c("MOTHERBOARD", "MSI", "MSI PRO B650-P WIFI",
              "6800.00", "AM5", null, null, null, 10,
              "Чіпсет AMD B650, DDR5, Wi-Fi 6E, для процесорів Ryzen 7000",
              img("MOTHERBOARD", "B650-P+WIFI")),
            c("MOTHERBOARD", "ASUS", "ASUS ROG STRIX Z790-E",
              "12500.00", "LGA1700", null, null, null, 6,
              "Чіпсет Intel Z790, DDR5, PCIe 5.0, преміум плата для оверклокінгу",
              img("MOTHERBOARD", "Z790-E")),
            c("MOTHERBOARD", "MSI", "MSI MAG X670E TOMAHAWK",
              "9800.00", "AM5", null, null, null, 8,
              "Чіпсет AMD X670E, DDR5, PCIe 5.0, для ентузіастів на платформі AM5",
              img("MOTHERBOARD", "X670E")),
            c("MOTHERBOARD", "Gigabyte", "Gigabyte B760M DS3H",
              "3900.00", "LGA1700", null, null, null, 18,
              "Чіпсет Intel B760, DDR4, Micro-ATX, бюджетна платформа LGA1700",
              img("MOTHERBOARD", "B760M")),
            c("MOTHERBOARD", "ASRock", "ASRock B550M Pro4",
              "3500.00", "AM4", null, null, null, 15,
              "Чіпсет AMD B550, DDR4, PCIe 4.0, для Ryzen 3000/5000 серії",
              img("MOTHERBOARD", "B550M"))
        ));

        seedCategoryIfEmpty("GPU", List.of(
            c("GPU", "NVIDIA", "Gigabyte GeForce RTX 4060 Ti",
              "18500.00", null, null, 160, null, 8,
              "8 ГБ GDDR6, 4352 CUDA ядра, DLSS 3, Ray Tracing, ідеальна для 1080p/1440p",
              img("GPU", "RTX+4060+Ti")),
            c("GPU", "NVIDIA", "ASUS GeForce RTX 4070 Super",
              "28000.00", null, null, 220, null, 6,
              "12 ГБ GDDR6X, 7168 CUDA ядра, DLSS 3.5, чудова для 1440p та 4K",
              img("GPU", "RTX+4070+Super")),
            c("GPU", "AMD", "Sapphire Radeon RX 7800 XT",
              "22000.00", null, null, 263, null, 7,
              "16 ГБ GDDR6, 3840 шейдерів, FSR 3, конкурент RTX 4070",
              img("GPU", "RX+7800+XT")),
            c("GPU", "NVIDIA", "Gainward GeForce RTX 4060",
              "13500.00", null, null, 115, null, 12,
              "8 ГБ GDDR6, 3072 CUDA ядра, DLSS 3, енергоефективна карта",
              img("GPU", "RTX+4060")),
            c("GPU", "NVIDIA", "MSI GeForce RTX 4080 Super",
              "48000.00", null, null, 320, null, 3,
              "16 ГБ GDDR6X, 10240 CUDA ядра, флагман для 4K гейміну",
              img("GPU", "RTX+4080+Super")),
            c("GPU", "AMD", "XFX Radeon RX 7600",
              "10500.00", null, null, 165, null, 15,
              "8 ГБ GDDR6, 2048 шейдерів, FSR 3, бюджетна 1080p карта",
              img("GPU", "RX+7600")),
            c("GPU", "NVIDIA", "Palit GeForce RTX 3060",
              "9800.00", null, null, 170, null, 10,
              "12 ГБ GDDR6, 3584 CUDA ядра, чудовий вибір за ціною",
              img("GPU", "RTX+3060"))
        ));

        seedCategoryIfEmpty("RAM", List.of(
            c("RAM", "Kingston", "Kingston FURY Beast DDR5 32GB",
              "4200.00", null, "DDR5", null, null, 20,
              "2x16 ГБ, DDR5-5600, CL40, XMP 3.0, RGB підсвітка",
              img("RAM", "FURY+DDR5+32GB")),
            c("RAM", "Corsair", "Corsair Vengeance DDR5 32GB",
              "4800.00", null, "DDR5", null, null, 15,
              "2x16 ГБ, DDR5-5600, CL36, Intel XMP 3.0, EXPO",
              img("RAM", "Vengeance+DDR5")),
            c("RAM", "Kingston", "Kingston FURY Beast DDR4 16GB",
              "1800.00", null, "DDR4", null, null, 30,
              "2x8 ГБ, DDR4-3200, CL16, бюджетна якісна пам'ять",
              img("RAM", "FURY+DDR4+16GB")),
            c("RAM", "G.Skill", "G.Skill Trident Z5 DDR5 64GB",
              "9200.00", null, "DDR5", null, null, 5,
              "2x32 ГБ, DDR5-6000, CL30, RGB, для відеомонтажу та 3D",
              img("RAM", "Trident+Z5+64GB")),
            c("RAM", "Corsair", "Corsair Vengeance DDR4 32GB",
              "2900.00", null, "DDR4", null, null, 18,
              "2x16 ГБ, DDR4-3200, CL16, оптимальний об'єм для ігор",
              img("RAM", "Vengeance+DDR4+32")),
            c("RAM", "Crucial", "Crucial Pro DDR5 16GB",
              "2400.00", null, "DDR5", null, null, 22,
              "2x8 ГБ, DDR5-5600, CL46, бюджетний старт на DDR5 платформі",
              img("RAM", "Crucial+DDR5+16"))
        ));

        seedCategoryIfEmpty("PSU", List.of(
            c("PSU", "Chieftec", "Chieftec Smart 500W",
              "1800.00", null, null, null, 500, 20,
              "500 Вт, 80+ Bronze, напівмодульний, тихий вентилятор 120мм",
              img("PSU", "Chieftec+500W")),
            c("PSU", "Corsair", "Corsair RM750e 750W",
              "4500.00", null, null, null, 750, 14,
              "750 Вт, 80+ Gold, повністю модульний, ATX 3.0, PCIe 5.0",
              img("PSU", "RM750e")),
            c("PSU", "be quiet!", "be quiet! Pure Power 11 650W",
              "3200.00", null, null, null, 650, 16,
              "650 Вт, 80+ Gold, повністю модульний, дуже тихий",
              img("PSU", "Pure+Power+650W")),
            c("PSU", "Seasonic", "Seasonic Focus GX-850",
              "5800.00", null, null, null, 850, 10,
              "850 Вт, 80+ Gold, повністю модульний, 10 років гарантії",
              img("PSU", "Focus+GX-850")),
            c("PSU", "Cooler Master", "Cooler Master MWE 1000W",
              "6200.00", null, null, null, 1000, 7,
              "1000 Вт, 80+ Gold, повністю модульний, для потужних систем з RTX 4080+",
              img("PSU", "MWE+1000W")),
            c("PSU", "EVGA", "EVGA SuperNOVA 550 G6",
              "3600.00", null, null, null, 550, 12,
              "550 Вт, 80+ Gold, повністю модульний, компактний розмір",
              img("PSU", "SuperNOVA+550"))
        ));

        seedCategoryIfEmpty("SSD", List.of(
            c("SSD", "Samsung", "Samsung 870 EVO 1TB SATA",
              "2800.00", null, null, null, null, 18,
              "1 ТБ, SATA 6Gb/s, читання 560 МБ/с, запис 530 МБ/с, MLC V-NAND",
              img("SSD", "870+EVO+1TB")),
            c("SSD", "Samsung", "Samsung 970 EVO Plus 1TB NVMe",
              "3200.00", null, null, null, null, 15,
              "1 ТБ, NVMe PCIe 3.0, читання 3500 МБ/с, запис 3300 МБ/с",
              img("SSD", "970+EVO+Plus")),
            c("SSD", "Kingston", "Kingston A2000 1TB NVMe",
              "2200.00", null, null, null, null, 20,
              "1 ТБ, NVMe PCIe 3.0, читання 2200 МБ/с, бюджетний NVMe",
              img("SSD", "Kingston+A2000")),
            c("SSD", "WD", "WD Blue SN570 2TB NVMe",
              "3800.00", null, null, null, null, 12,
              "2 ТБ, NVMe PCIe 3.0, читання 3500 МБ/с, великий об'єм",
              img("SSD", "WD+SN570+2TB")),
            c("SSD", "Crucial", "Crucial P3 Plus 1TB NVMe",
              "1900.00", null, null, null, null, 25,
              "1 ТБ, NVMe PCIe 4.0, читання 5000 МБ/с, доступний PCIe 4.0",
              img("SSD", "Crucial+P3+Plus")),
            c("SSD", "Samsung", "Samsung 990 Pro 2TB NVMe",
              "7200.00", null, null, null, null, 8,
              "2 ТБ, NVMe PCIe 4.0, читання 7450 МБ/с, флагманський накопичувач",
              img("SSD", "990+Pro+2TB")),
            c("SSD", "Seagate", "Seagate FireCuda 530 1TB",
              "4100.00", null, null, null, null, 10,
              "1 ТБ, NVMe PCIe 4.0, читання 7300 МБ/с, з радіатором",
              img("SSD", "FireCuda+530"))
        ));

        seedCategoryIfEmpty("COOLER", List.of(
            c("COOLER", "be quiet!", "be quiet! Dark Rock 4",
              "2400.00", null, null, null, null, 15,
              "TDP 200W, 135мм вентилятор, рівень шуму 21.4 дБ, висота 159мм",
              img("COOLER", "Dark+Rock+4")),
            c("COOLER", "Noctua", "Noctua NH-D15",
              "4200.00", null, null, null, null, 10,
              "TDP 250W+, 2x150мм вентилятор, 24.6 дБ, найкращий суперкулер",
              img("COOLER", "NH-D15")),
            c("COOLER", "Deepcool", "Deepcool AK620",
              "1800.00", null, null, null, null, 20,
              "TDP 260W, 2x120мм, 28 дБ, двохбаштовий, хороше відношення ціна/якість",
              img("COOLER", "AK620")),
            c("COOLER", "NZXT", "NZXT Kraken X63 280mm AIO",
              "4800.00", null, null, null, null, 8,
              "СРО 280мм, 2x140мм, TDP 300W+, RGB помпа, ідеально для i9/R9",
              img("COOLER", "Kraken+X63")),
            c("COOLER", "Thermalright", "Thermalright Peerless Assassin 120 SE",
              "1400.00", null, null, null, null, 25,
              "TDP 260W, 2x120мм, ультратихий, найкращий бюджетний кулер",
              img("COOLER", "PA120+SE")),
            c("COOLER", "Corsair", "Corsair iCUE H150i RGB ELITE",
              "6500.00", null, null, null, null, 6,
              "СРО 360мм, 3x120мм, RGB, TDP 350W+, для флагманських систем",
              img("COOLER", "H150i+RGB"))
        ));

        seedCategoryIfEmpty("CASE", List.of(
            c("CASE", "Fractal Design", "Fractal Design Define 7",
              "5200.00", null, null, null, null, 8,
              "Full Tower, ATX/E-ATX, звукоізоляція, темперована скло, 3 x 140мм",
              img("CASE", "Define+7")),
            c("CASE", "NZXT", "NZXT H510 Flow",
              "3800.00", null, null, null, null, 14,
              "Mid Tower, ATX, перфорована передня панель, 2 x 120мм, TG бічна",
              img("CASE", "H510+Flow")),
            c("CASE", "be quiet!", "be quiet! Pure Base 500DX",
              "4100.00", null, null, null, null, 10,
              "Mid Tower, ATX, 3 x 140мм Pure Wings 2, ARGB, відмінна вентиляція",
              img("CASE", "PB500DX")),
            c("CASE", "Lian Li", "Lian Li PC-O11 Dynamic EVO",
              "7200.00", null, null, null, null, 6,
              "Mid/Full Tower, ATX/E-ATX, скло з 3 сторін, до 10 вентиляторів",
              img("CASE", "O11+Dynamic")),
            c("CASE", "Cooler Master", "Cooler Master TD500 Mesh",
              "3500.00", null, null, null, null, 12,
              "Mid Tower, ATX, mesh передня панель, 3 x 120mm ARGB, RGB контролер",
              img("CASE", "TD500+Mesh")),
            c("CASE", "Phanteks", "Phanteks Eclipse G360A",
              "4600.00", null, null, null, null, 9,
              "Mid Tower, ATX, 3 x 120мм D-RGB, mesh панелі, компактний дизайн",
              img("CASE", "G360A"))
        ));

        seedCategoryIfEmpty("MONITOR", List.of(
            c("MONITOR", "LG", "LG 27\" UltraGear QHD 165Hz",
              "8900.00", null, null, null, null, 10,
              "27\", 2560x1440, IPS, 165Hz, 1мс GtG, FreeSync Premium, HDR10",
              img("MONITOR", "LG+27+QHD")),
            c("MONITOR", "Samsung", "Samsung 24\" Odyssey G4 FHD 240Hz",
              "5600.00", null, null, null, null, 12,
              "24\", 1920x1080, IPS, 240Hz, 0.1мс GTG, G-Sync Compatible",
              img("MONITOR", "Odyssey+G4")),
            c("MONITOR", "ASUS", "ASUS ProArt 27\" 4K IPS",
              "18500.00", null, null, null, null, 5,
              "27\", 3840x2160, IPS, 60Hz, 100% sRGB, Calman Verified, для дизайнерів",
              img("MONITOR", "ProArt+4K")),
            c("MONITOR", "LG", "LG 34\" UltraWide QHD 100Hz",
              "12800.00", null, null, null, null, 7,
              "34\", 3440x1440, IPS, 100Hz, HDR10, FreeSync, ультраширокий",
              img("MONITOR", "LG+34+UW")),
            c("MONITOR", "Acer", "Acer Nitro 27\" FHD 144Hz",
              "4200.00", null, null, null, null, 18,
              "27\", 1920x1080, IPS, 144Hz, 1мс VRB, FreeSync, бюджетний ігровий",
              img("MONITOR", "Nitro+27+144")),
            c("MONITOR", "MSI", "MSI MAG 274QRFDE QD-OLED",
              "24500.00", null, null, null, null, 4,
              "27\", 2560x1440, QD-OLED, 165Hz, 0.03мс, HDR600, фантастична картинка",
              img("MONITOR", "QD-OLED+27")),
            c("MONITOR", "Gigabyte", "Gigabyte M27Q 1440p 170Hz",
              "7800.00", null, null, null, null, 9,
              "27\", 2560x1440, IPS, 170Hz, SS IPS, USB-C KVM, відмінна для роботи",
              img("MONITOR", "M27Q+170Hz"))
        ));
    }

    private void migrateExistingImages() {
        componentRepository.findAll().forEach(comp -> {
            if (comp.getImageUrl() != null && comp.getImageUrl().contains("72x72")) {
                comp.setImageUrl(img(comp.getCategory(), comp.getName()));
                componentRepository.save(comp);
            }
        });
    }

    private void seedCategoryIfEmpty(String category, List<Component> components) {
        if (componentRepository.findByCategory(category).isEmpty()) {
            componentRepository.saveAll(components);
        }
    }

    private void seedUsers() {
        seedUser("test@astryx.com", "Тест", "Юзер", "test123", "USER");
        seedUser("admin@astryx.com", "Адмін", "Astryx", "admin123", "ADMIN");
    }

    private void seedUser(String email, String firstName, String lastName, String password, String role) {
        userRepository.findByEmail(email).ifPresentOrElse(u -> {
            if (u.getPasswordHash() != null && !u.getPasswordHash().startsWith("$2a$")) {
                u.setPasswordHash(passwordEncoder.encode(password));
                userRepository.save(u);
            }
        }, () -> {
            User user = new User();
            user.setEmail(email);
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setRole(role);
            userRepository.save(user);
        });
    }

    private Component c(String category, String brand, String name, String price,
                        String socket, String ramType,
                        Integer powerConsumption, Integer powerCapacity,
                        int stock, String description, String imageUrl) {
        Component comp = new Component();
        comp.setCategory(category);
        comp.setBrand(brand);
        comp.setName(name);
        comp.setPrice(new BigDecimal(price));
        comp.setStockQuantity(stock);
        comp.setSocketType(socket);
        comp.setRamType(ramType);
        comp.setPowerConsumptionW(powerConsumption);
        comp.setPowerCapacityW(powerCapacity);
        comp.setDescription(description);
        comp.setImageUrl(imageUrl);
        return comp;
    }
}
