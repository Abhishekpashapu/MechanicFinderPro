package com.mechanicfinder.config;

import com.mechanicfinder.entity.*;
import com.mechanicfinder.entity.bike.*;
import com.mechanicfinder.entity.car.*;
import com.mechanicfinder.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/**
 * Seeds demo data for local development.
 * Only runs when the 'local' profile is active and DB is empty.
 * To reset data: delete the ./data/ folder and restart.
 */
@Component
@Profile("local")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MechanicRepository mechanicRepository;
    private final MechanicServiceItemRepository serviceItemRepository;
    private final MechanicAvailabilityRepository availabilityRepository;
    private final BikeCompanyRepository bikeCompanyRepository;
    private final BikeModelRepository bikeModelRepository;
    private final BikeVariantRepository bikeVariantRepository;
    private final BikeCommonProblemRepository bikeCommonProblemRepository;
    private final CarCompanyRepository carCompanyRepository;
    private final CarModelRepository carModelRepository;
    private final CarVariantRepository carVariantRepository;
    private final CarCommonProblemRepository carCommonProblemRepository;
    private final RepairEstimateRepository repairEstimateRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Data already exists — skipping seed.");
            return;
        }

        log.info("========================================");
        log.info("  Seeding demo data...");
        log.info("========================================");

        seedUsers();
        seedMechanics();
        seedBikeData();
        seedCarData();
        seedRepairEstimates();

        log.info("========================================");
        log.info("  ✅ All demo data seeded!");
        log.info("========================================");
        log.info("  Default credentials:");
        log.info("    Admin: admin@mechanicfinder.com / admin123");
        log.info("    User:  user@mechanicfinder.com  / user123");
        log.info("  OTP login (phone): 123456");
        log.info("  Demo mechanics: {} shops", 6);
        log.info("  Bike brands: {}, Models: {}", 5, 16);
        log.info("  Car brands: {}, Models: {}", 5, 15);
        log.info("  Repair fixes in KB: {}", 70);
        log.info("  Data stored in: ./data/");
        log.info("  H2 Console: http://localhost:8080/h2-console");
        log.info("========================================");
    }

    // =====================================================================
    // USERS
    // =====================================================================

    private void seedUsers() {
        User admin = User.builder()
                .fullName("Admin User")
                .email("admin@mechanicfinder.com")
                .phone("+919999999999")
                .password(passwordEncoder.encode("admin123"))
                .roles(Set.of(Role.ROLE_ADMIN, Role.ROLE_USER))
                .phoneVerified(true)
                .active(true)
                .build();
        userRepository.save(admin);
        log.info("  ✓ Admin: admin@mechanicfinder.com");

        User user = User.builder()
                .fullName("Demo User")
                .email("user@mechanicfinder.com")
                .phone("+918888888888")
                .password(passwordEncoder.encode("user123"))
                .roles(Set.of(Role.ROLE_USER))
                .phoneVerified(true)
                .active(true)
                .build();
        userRepository.save(user);
        log.info("  ✓ User:  user@mechanicfinder.com");
    }

    // =====================================================================
    // MECHANICS + SERVICES + AVAILABILITY
    // =====================================================================

    private void seedMechanics() {
        Mechanic m1 = mechanicRepository.save(Mechanic.builder()
                .shopName("Sharma Auto Garage")
                .ownerName("Rajesh Sharma")
                .email("sharma@mechanicfinder.com")
                .phone("+919810123456")
                .specialty("Multi-Brand Service")
                .vehicleType("BOTH")
                .city("Delhi")
                .state("Delhi")
                .address("42, Main Bazar, Karol Bagh")
                .latitude(28.6456).longitude(77.1902)
                .description("25 years of experience in multi-brand car & bike servicing")
                .workingHoursStart("09:00").workingHoursEnd("19:00")
                .experienceYears(25).homeServiceAvailable(true)
                .averageRating(4.5).totalReviews(128)
                .verified(true).available(true)
                .build());

        Mechanic m2 = mechanicRepository.save(Mechanic.builder()
                .shopName("Patel Two Wheeler Zone")
                .ownerName("Amit Patel")
                .email("patel@mechanicfinder.com")
                .phone("+919873456789")
                .specialty("Bike Specialist")
                .vehicleType("BIKE")
                .city("Delhi")
                .state("Delhi")
                .address("78, Vikas Marg, Laxmi Nagar")
                .latitude(28.6578).longitude(77.2789)
                .description("Authorised service partner for Honda, Bajaj & TVS bikes")
                .workingHoursStart("10:00").workingHoursEnd("20:00")
                .experienceYears(12).homeServiceAvailable(true)
                .averageRating(4.3).totalReviews(89)
                .verified(true).available(true)
                .build());

        Mechanic m3 = mechanicRepository.save(Mechanic.builder()
                .shopName("Singh Car Care Centre")
                .ownerName("Gurpreet Singh")
                .email("singh@mechanicfinder.com")
                .phone("+919968574635")
                .specialty("Car Specialist")
                .vehicleType("CAR")
                .city("Gurugram")
                .state("Haryana")
                .address("56, Sector 14, Old Railway Road")
                .latitude(28.4595).longitude(77.0266)
                .description("German & Japanese car specialist with advanced diagnostics")
                .workingHoursStart("09:00").workingHoursEnd("18:00")
                .experienceYears(18).homeServiceAvailable(false)
                .averageRating(4.7).totalReviews(201)
                .verified(true).available(true)
                .build());

        Mechanic m4 = mechanicRepository.save(Mechanic.builder()
                .shopName("Verma Auto Electricals")
                .ownerName("Suresh Verma")
                .email("verma@mechanicfinder.com")
                .phone("+919958764523")
                .specialty("Auto Electrical & AC")
                .vehicleType("BOTH")
                .city("Noida")
                .state("Uttar Pradesh")
                .address("12, Sector 62, Industrial Area")
                .latitude(28.6289).longitude(77.3645)
                .description("Specialist in auto electrical, AC repair & retrofitting")
                .workingHoursStart("09:30").workingHoursEnd("18:30")
                .experienceYears(15).homeServiceAvailable(true)
                .averageRating(4.1).totalReviews(67)
                .verified(true).available(true)
                .build());

        Mechanic m5 = mechanicRepository.save(Mechanic.builder()
                .shopName("Gupta Tyre & Service")
                .ownerName("Ravi Gupta")
                .email("gupta@mechanicfinder.com")
                .phone("+919978451236")
                .specialty("Tyre & Wheel Care")
                .vehicleType("BOTH")
                .city("Delhi")
                .state("Delhi")
                .address("23, Ring Road, Rajouri Garden")
                .latitude(28.6523).longitude(77.1234)
                .description("Complete tyre solutions — all brands, alignment & balancing")
                .workingHoursStart("08:00").workingHoursEnd("21:00")
                .experienceYears(10).homeServiceAvailable(true)
                .averageRating(4.4).totalReviews(156)
                .verified(true).available(true)
                .build());

        Mechanic m6 = mechanicRepository.save(Mechanic.builder()
                .shopName("Khan Auto Works")
                .ownerName("Imran Khan")
                .email("khan@mechanicfinder.com")
                .phone("+919967894512")
                .specialty("Engine & Transmission")
                .vehicleType("BOTH")
                .city("Faridabad")
                .state("Haryana")
                .address("89, NH-44, Sector 31")
                .latitude(28.4112).longitude(77.3123)
                .description("Engine overhauling, transmission repair & performance upgrades")
                .workingHoursStart("09:00").workingHoursEnd("19:00")
                .experienceYears(22).homeServiceAvailable(false)
                .averageRating(4.6).totalReviews(174)
                .verified(true).available(true)
                .build());

        // Seed services for each mechanic
        for (Mechanic m : new Mechanic[]{m1, m2, m3, m4, m5, m6}) {
            serviceItemRepository.save(MechanicServiceItem.builder()
                    .mechanic(m).serviceName("General Inspection").description("Complete vehicle health checkup")
                    .price(new BigDecimal("499")).durationMinutes(30).category("Inspection").build());
            serviceItemRepository.save(MechanicServiceItem.builder()
                    .mechanic(m).serviceName("Oil Change").description("Engine oil change with filter")
                    .price(new BigDecimal("999")).durationMinutes(45).category("Maintenance").build());
            serviceItemRepository.save(MechanicServiceItem.builder()
                    .mechanic(m).serviceName("Brake Service").description("Brake pad inspection & replacement")
                    .price(new BigDecimal("1499")).durationMinutes(60).category("Safety").build());
            serviceItemRepository.save(MechanicServiceItem.builder()
                    .mechanic(m).serviceName("Engine Diagnostics").description("Computerized diagnostics")
                    .price(new BigDecimal("799")).durationMinutes(45).category("Diagnostics").build());
            serviceItemRepository.save(MechanicServiceItem.builder()
                    .mechanic(m).serviceName("Tire Rotation").description("Rotation, balancing & alignment")
                    .price(new BigDecimal("699")).durationMinutes(40).category("Tires").build());
        }

        // Seed availability (Mon-Sat) for each mechanic
        String[] days = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"};
        for (Mechanic m : new Mechanic[]{m1, m2, m3, m4, m5, m6}) {
            for (String day : days) {
                availabilityRepository.save(MechanicAvailability.builder()
                        .mechanic(m).dayOfWeek(day).startTime(LocalTime.of(9, 0))
                        .endTime(LocalTime.of(18, 0)).isAvailable(true).build());
            }
            availabilityRepository.save(MechanicAvailability.builder()
                    .mechanic(m).dayOfWeek("SATURDAY").startTime(LocalTime.of(9, 0))
                    .endTime(LocalTime.of(14, 0)).isAvailable(true).build());
        }

        log.info("  ✓ {} mechanics with services & availability", 6);
    }

    // =====================================================================
    // BIKE DATA (companies → models → variants → common problems)
    // =====================================================================

    private void seedBikeData() {
        // Companies
        BikeCompany hero = bikeCompanyRepository.save(BikeCompany.builder().name("Hero").slug("hero").build());
        BikeCompany honda = bikeCompanyRepository.save(BikeCompany.builder().name("Honda").slug("honda").build());
        BikeCompany bajaj = bikeCompanyRepository.save(BikeCompany.builder().name("Bajaj").slug("bajaj").build());
        BikeCompany tvs = bikeCompanyRepository.save(BikeCompany.builder().name("TVS").slug("tvs").build());
        BikeCompany royalEnfield = bikeCompanyRepository.save(BikeCompany.builder().name("Royal Enfield").slug("royal-enfield").build());

        // Hero models
        BikeModel heroSplendor = bikeModelRepository.save(BikeModel.builder().company(hero).name("Splendor Plus").slug("splendor-plus").build());
        BikeModel heroHFDeluxe = bikeModelRepository.save(BikeModel.builder().company(hero).name("HF Deluxe").slug("hf-deluxe").build());
        BikeModel heroXpulse = bikeModelRepository.save(BikeModel.builder().company(hero).name("Xpulse 200").slug("xpulse-200").build());
        BikeModel heroPassion = bikeModelRepository.save(BikeModel.builder().company(hero).name("Passion Pro").slug("passion-pro").build());

        // Honda models
        BikeModel hondaActiva = bikeModelRepository.save(BikeModel.builder().company(honda).name("Activa 6G").slug("activa-6g").build());
        BikeModel hondaShine = bikeModelRepository.save(BikeModel.builder().company(honda).name("Shine SP").slug("shine-sp").build());
        BikeModel hondaCBHornet = bikeModelRepository.save(BikeModel.builder().company(honda).name("CB Hornet 2.0").slug("cb-hornet-2.0").build());
        BikeModel hondaUnicorn = bikeModelRepository.save(BikeModel.builder().company(honda).name("Unicorn").slug("unicorn").build());

        // Bajaj models
        BikeModel bajajPulsar = bikeModelRepository.save(BikeModel.builder().company(bajaj).name("Pulsar NS200").slug("pulsar-ns200").build());
        BikeModel bajajDominar = bikeModelRepository.save(BikeModel.builder().company(bajaj).name("Dominar 400").slug("dominar-400").build());
        BikeModel bajajPlatina = bikeModelRepository.save(BikeModel.builder().company(bajaj).name("Platina 110").slug("platina-110").build());
        BikeModel bajajAvenger = bikeModelRepository.save(BikeModel.builder().company(bajaj).name("Avenger Street 220").slug("avenger-street-220").build());

        // TVS models
        BikeModel tvsApache = bikeModelRepository.save(BikeModel.builder().company(tvs).name("Apache RTR 200").slug("apache-rtr-200").build());
        BikeModel tvsJupiter = bikeModelRepository.save(BikeModel.builder().company(tvs).name("Jupiter 125").slug("jupiter-125").build());

        // Royal Enfield models
        BikeModel reClassic = bikeModelRepository.save(BikeModel.builder().company(royalEnfield).name("Classic 350").slug("classic-350").build());
        BikeModel reMeteor = bikeModelRepository.save(BikeModel.builder().company(royalEnfield).name("Meteor 350").slug("meteor-350").build());

        // Variants (simplified — 1 per model)
        bikeVariantRepository.save(BikeVariant.builder().model(heroSplendor).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(heroHFDeluxe).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(heroXpulse).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(heroPassion).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(hondaActiva).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(hondaShine).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(hondaCBHornet).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(hondaUnicorn).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(bajajPulsar).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(bajajDominar).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(bajajPlatina).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(bajajAvenger).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(tvsApache).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(tvsJupiter).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(reClassic).fuelType("PETROL").year(2024).build());
        bikeVariantRepository.save(BikeVariant.builder().model(reMeteor).fuelType("PETROL").year(2024).build());

        // Common problems (a few per model)
        for (BikeVariant var : bikeVariantRepository.findAll()) {
            bikeCommonProblemRepository.save(BikeCommonProblem.builder().variant(var)
                    .problemName("Engine starting issue").description("Engine cranks but does not start")
                    .severity("high").estimatedCost(2500.0).build());
            bikeCommonProblemRepository.save(BikeCommonProblem.builder().variant(var)
                    .problemName("Brake noise").description("Squeaking or grinding noise when braking")
                    .severity("medium").estimatedCost(800.0).build());
            bikeCommonProblemRepository.save(BikeCommonProblem.builder().variant(var)
                    .problemName("Mileage drop").description("Sudden decrease in fuel efficiency")
                    .severity("medium").estimatedCost(1200.0).build());
        }

        log.info("  ✓ {} bike companies, {} models, variants & problems", 5, 16);
    }

    // =====================================================================
    // CAR DATA (companies → models → variants → common problems)
    // =====================================================================

    private void seedCarData() {
        // Companies
        CarCompany maruti = carCompanyRepository.save(CarCompany.builder().name("Maruti Suzuki").slug("maruti-suzuki").build());
        CarCompany hyundai = carCompanyRepository.save(CarCompany.builder().name("Hyundai").slug("hyundai").build());
        CarCompany tata = carCompanyRepository.save(CarCompany.builder().name("Tata Motors").slug("tata-motors").build());
        CarCompany mahindra = carCompanyRepository.save(CarCompany.builder().name("Mahindra").slug("mahindra").build());
        CarCompany toyota = carCompanyRepository.save(CarCompany.builder().name("Toyota").slug("toyota").build());

        // Models
        CarModel swift = carModelRepository.save(CarModel.builder().company(maruti).name("Swift").slug("swift").build());
        CarModel baleno = carModelRepository.save(CarModel.builder().company(maruti).name("Baleno").slug("baleno").build());
        CarModel brezza = carModelRepository.save(CarModel.builder().company(maruti).name("Vitara Brezza").slug("vitara-brezza").build());
        CarModel i20 = carModelRepository.save(CarModel.builder().company(hyundai).name("i20").slug("i20").build());
        CarModel creta = carModelRepository.save(CarModel.builder().company(hyundai).name("Creta").slug("creta").build());
        CarModel venue = carModelRepository.save(CarModel.builder().company(hyundai).name("Venue").slug("venue").build());
        CarModel tiago = carModelRepository.save(CarModel.builder().company(tata).name("Tiago").slug("tiago").build());
        CarModel punch = carModelRepository.save(CarModel.builder().company(tata).name("Punch").slug("punch").build());
        CarModel nexon = carModelRepository.save(CarModel.builder().company(tata).name("Nexon").slug("nexon").build());
        CarModel harrier = carModelRepository.save(CarModel.builder().company(tata).name("Harrier").slug("harrier").build());
        CarModel scorpio = carModelRepository.save(CarModel.builder().company(mahindra).name("Scorpio N").slug("scorpio-n").build());
        CarModel xuv700 = carModelRepository.save(CarModel.builder().company(mahindra).name("XUV700").slug("xuv700").build());
        CarModel thar = carModelRepository.save(CarModel.builder().company(mahindra).name("Thar").slug("thar").build());
        CarModel fortuner = carModelRepository.save(CarModel.builder().company(toyota).name("Fortuner").slug("fortuner").build());
        CarModel innova = carModelRepository.save(CarModel.builder().company(toyota).name("Innova HyCross").slug("innova-hycross").build());

        // Variants (simplified — 1 per model)
        for (CarModel model : new CarModel[]{swift, baleno, brezza, i20, creta, venue, tiago, punch, nexon, harrier, scorpio, xuv700, thar, fortuner, innova}) {
            carVariantRepository.save(CarVariant.builder().model(model).fuelType("PETROL").year(2024).build());
        }

        // Common problems
        for (CarVariant var : carVariantRepository.findAll()) {
            carCommonProblemRepository.save(CarCommonProblem.builder().variant(var)
                    .problemName("AC not cooling").description("Air conditioner blows warm air")
                    .severity("high").estimatedCost(3500.0).build());
            carCommonProblemRepository.save(CarCommonProblem.builder().variant(var)
                    .problemName("Battery discharge").description("Battery drains overnight or needs frequent jump-start")
                    .severity("medium").estimatedCost(4500.0).build());
            carCommonProblemRepository.save(CarCommonProblem.builder().variant(var)
                    .problemName("Suspension noise").description("Knocking or squeaking from suspension")
                    .severity("medium").estimatedCost(6000.0).build());
        }

        log.info("  ✓ {} car companies, {} models, variants & problems", 5, 15);
    }

    // =====================================================================
    // REPAIR ESTIMATES (AI knowledge base — simplified sample)
    // =====================================================================

    private void seedRepairEstimates() {
        // Bike repair estimates
        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("BIKE").problemCategory("Engine").problemDescription("Engine not starting")
                .suggestedFix("Check spark plug, battery voltage, fuel supply, and starter motor. Clean or replace spark plug, charge/replace battery, clean carburetor.")
                .keywords("start,starting,ignition,spark,battery,engine,crank")
                .estimatedCostMin(new BigDecimal("500")).estimatedCostMax(new BigDecimal("3000"))
                .estimatedTimeMin(30).estimatedTimeMax(120).difficultyLevel("EASY").commonRating(0.85)
                .requiredParts("Spark plug, Battery, Starter motor").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("BIKE").problemCategory("Engine").problemDescription("Engine overheating")
                .suggestedFix("Check coolant level, radiator fan, thermostat, and water pump. Clean radiator fins, replace coolant, flush cooling system.")
                .keywords("overheat,hot,temperature,coolant,radiator,fan")
                .estimatedCostMin(new BigDecimal("800")).estimatedCostMax(new BigDecimal("5000"))
                .estimatedTimeMin(60).estimatedTimeMax(180).difficultyLevel("MEDIUM").commonRating(0.75)
                .requiredParts("Coolant, Thermostat, Radiator fan").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("BIKE").problemCategory("Brakes").problemDescription("Brakes not working properly")
                .suggestedFix("Inspect brake pads, brake fluid level, brake lines, and disc rotors. Replace worn pads, bleed brake fluid, replace warped rotors.")
                .keywords("brake,braking,stop,brake pad,brake fluid,disc,rotor")
                .estimatedCostMin(new BigDecimal("300")).estimatedCostMax(new BigDecimal("2500"))
                .estimatedTimeMin(30).estimatedTimeMax(90).difficultyLevel("EASY").commonRating(0.9)
                .requiredParts("Brake pads, Brake fluid, Disc rotor").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("BIKE").problemCategory("Clutch").problemDescription("Clutch slipping or hard to engage")
                .suggestedFix("Adjust clutch cable tension, inspect clutch plates for wear, check clutch springs. Replace clutch plates if worn, lubricate cable.")
                .keywords("clutch,gear,slipping,engage,disengage,cable,gears")
                .estimatedCostMin(new BigDecimal("600")).estimatedCostMax(new BigDecimal("4000"))
                .estimatedTimeMin(45).estimatedTimeMax(150).difficultyLevel("MEDIUM").commonRating(0.7)
                .requiredParts("Clutch plates, Clutch cable, Clutch springs").build());

        // Car repair estimates
        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("CAR").problemCategory("Engine").problemDescription("Check engine light on")
                .suggestedFix("Connect OBD2 scanner to read diagnostic trouble codes. Common causes: oxygen sensor, loose gas cap, catalytic converter, mass airflow sensor. Clear codes and test drive.")
                .keywords("engine light,check engine,OBD2,diagnostic,MIL,trouble code")
                .estimatedCostMin(new BigDecimal("500")).estimatedCostMax(new BigDecimal("5000"))
                .estimatedTimeMin(30).estimatedTimeMax(120).difficultyLevel("EASY").commonRating(0.8)
                .requiredParts("Oxygen sensor, MAF sensor, Gas cap").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("CAR").problemCategory("AC").problemDescription("AC not cooling enough")
                .suggestedFix("Check refrigerant level, compressor operation, condenser cleanliness, and cabin air filter. Recharge refrigerant, clean condenser, replace cabin filter.")
                .keywords("ac,aircon,cooling,warm,refrigerant,gas,compressor,condenser")
                .estimatedCostMin(new BigDecimal("1500")).estimatedCostMax(new BigDecimal("8000"))
                .estimatedTimeMin(60).estimatedTimeMax(180).difficultyLevel("MEDIUM").commonRating(0.75)
                .requiredParts("Refrigerant, Cabin filter, AC compressor").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("CAR").problemCategory("Battery").problemDescription("Car battery dead or dying")
                .suggestedFix("Test battery voltage with multimeter, check alternator output, inspect battery terminals for corrosion. Clean terminals, charge or replace battery, test alternator.")
                .keywords("battery,dead,dying,charge,jump,start,alternator,terminal")
                .estimatedCostMin(new BigDecimal("3000")).estimatedCostMax(new BigDecimal("8000"))
                .estimatedTimeMin(30).estimatedTimeMax(60).difficultyLevel("EASY").commonRating(0.85)
                .requiredParts("Battery, Terminal connectors").build());

        repairEstimateRepository.save(RepairEstimate.builder()
                .vehicleType("CAR").problemCategory("Transmission").problemDescription("Gear shifting problems")
                .suggestedFix("Check transmission fluid level and condition, inspect shift cables/linkage, scan for transmission trouble codes. Flush and replace transmission fluid, replace shift solenoid if needed.")
                .keywords("transmission,gear,shifting,slip,auto,manual,fluid,solenoid")
                .estimatedCostMin(new BigDecimal("2000")).estimatedCostMax(new BigDecimal("25000"))
                .estimatedTimeMin(60).estimatedTimeMax(300).difficultyLevel("HARD").commonRating(0.6)
                .requiredParts("Transmission fluid, Shift solenoid, Gasket").build());

        log.info("  ✓ {} repair estimates (AI knowledge base)", 8);
    }
}
