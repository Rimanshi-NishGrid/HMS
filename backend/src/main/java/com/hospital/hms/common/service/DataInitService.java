package com.hospital.hms.common.service;

import com.hospital.hms.module.admin.entity.Department;
import com.hospital.hms.module.admin.entity.Permission;
import com.hospital.hms.module.admin.repository.DepartmentRepository;
import com.hospital.hms.module.admin.repository.PermissionRepository;
import com.hospital.hms.module.auth.entity.Role;
import com.hospital.hms.module.auth.entity.User;
import com.hospital.hms.module.auth.repository.RoleRepository;
import com.hospital.hms.module.auth.repository.UserRepository;
import com.hospital.hms.module.hospital.entity.Hospital;
import com.hospital.hms.module.hospital.repository.HospitalRepository;
import com.hospital.hms.common.enums.UserStatus;
import com.hospital.hms.module.lab.entity.LabTestTemplate;
import com.hospital.hms.module.lab.repository.LabTestTemplateRepository;
import com.hospital.hms.module.pharmacy.entity.Medicine;
import com.hospital.hms.module.pharmacy.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitService implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MedicineRepository medicineRepository;
    private final DepartmentRepository departmentRepository;
    private final LabTestTemplateRepository labTestTemplateRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("========================================");
        log.info("Starting Data Initialization...");
        log.info("========================================");

        try {
            initializeRoles();
            createDepartments();
            initializePermissions();
            Hospital hospital = initializeHospital();
            initializeAdminUser(hospital);
            createSuperAdminOPD(hospital);
            createSampleMedicines();
            createSampleLabTests();

            log.info("========================================");
            log.info("✅ Data Initialization Completed Successfully!");
            log.info("========================================");
        } catch (Exception e) {
            log.error("❌ Data Initialization Failed: {}", e.getMessage(), e);
        }
    }

    private void initializeRoles() {
        log.info("📋 Initializing Roles...");

        String[] roles = {"ADMIN", "SUPER_ADMIN", "SUB_ADMIN", "DOCTOR", "NURSE", "RECEPTION", "PATIENT"};
        String[] descriptions = {
                "Primary Administrator - can create SuperAdmins and manage all system settings",
                "Super Administrator with department-specific control",
                "Sub Administrator with limited department-scoped control",
                "Medical Doctor - can manage patients and appointments",
                "Nursing Staff - can manage patient care",
                "Reception Staff - can manage appointments and registration",
                "Patient - can view own records and book appointments"
        };

        int created = 0;
        for (int i = 0; i < roles.length; i++) {
            if (!roleRepository.existsByRoleName(roles[i])) {
                Role role = Role.builder()
                        .roleName(roles[i])
                        .description(descriptions[i])
                        .build();
                roleRepository.save(role);
                log.info("   ✓ Created role: {}", roles[i]);
                created++;
            }
        }

        if (created > 0) {
            log.info("   Created {} new roles", created);
        } else {
            log.info("   All roles already exist");
        }
    }

    private void createDepartments() {
        log.info("🏢 Initializing Departments...");

        List<Department> departments = List.of(
                Department.builder()
                        .departmentCode("PHARMACY")
                        .departmentName("Pharmacy")
                        .description("Medicine inventory and dispensing")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("LAB")
                        .departmentName("Laboratory")
                        .description("Lab tests and results")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("BILLING")
                        .departmentName("Billing & Payments")
                        .description("Invoice and payment management")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("RECEPTION")
                        .departmentName("Reception")
                        .description("Patient registration and appointments")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("OPD")
                        .departmentName("OPD")
                        .description("Outpatient department")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("IPD")
                        .departmentName("IPD")
                        .description("Inpatient department")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("HR")
                        .departmentName("Human Resources")
                        .description("Staff management")
                        .isActive(true)
                        .build(),
                Department.builder()
                        .departmentCode("ADMIN")
                        .departmentName("Administration")
                        .description("General administration")
                        .isActive(true)
                        .build()
        );

        int created = 0;
        for (Department dept : departments) {
            if (departmentRepository.findByDepartmentCode(dept.getDepartmentCode()).isEmpty()) {
                departmentRepository.save(dept);
                log.info("   ✓ Created department: {}", dept.getDepartmentName());
                created++;
            }
        }
        if (created == 0) {
            log.info("   All departments already exist");
        }
    }

    private Hospital initializeHospital() {
        log.info("🏥 Initializing Hospital...");

        return hospitalRepository.findByHospitalName("YASHOKALA NARAYAN HEALTH CENTRE")
                .map(hospital -> {
                    log.info("   Hospital already exists: {}", hospital.getHospitalName());
                    return hospital;
                })
                .orElseGet(() -> {
                    Hospital hospital = Hospital.builder()
                            .hospitalName("YASHOKALA NARAYAN HEALTH CENTRE")
                            .address("123 Main Street")
                            .city("Mumbai")
                            .state("Maharashtra")
                            .pincode("400001")
                            .contactNumber("9876543210")
                            .email("info@cityhospital.com")
                            .status("ACTIVE")
                            .build();
                    Hospital saved = hospitalRepository.save(hospital);
                    log.info("   ✓ Created hospital: {}", saved.getHospitalName());
                    return saved;
                });
    }

    private void createSampleMedicines() {
        log.info("💊 Initializing Sample Medicines...");

        if (medicineRepository.count() == 0) {
            List<Medicine> medicines = List.of(
                    Medicine.builder().medicineCode("MED001").medicineName("Paracetamol 500mg").genericName("Acetaminophen")
                            .category("TABLET").strength("500mg").unitPrice(new BigDecimal("2.00"))
                            .manufacturer("Generic Pharma").isActive(true).build(),
                    Medicine.builder().medicineCode("MED002").medicineName("Ibuprofen 400mg").genericName("Ibuprofen")
                            .category("TABLET").strength("400mg").unitPrice(new BigDecimal("5.00"))
                            .manufacturer("Pain Relief Ltd").isActive(true).build(),
                    Medicine.builder().medicineCode("MED003").medicineName("Amoxicillin 500mg").genericName("Amoxicillin")
                            .category("CAPSULE").strength("500mg").unitPrice(new BigDecimal("10.00"))
                            .manufacturer("Antibiotics Inc").isActive(true).build(),
                    Medicine.builder().medicineCode("MED004").medicineName("Cetirizine 10mg").genericName("Cetirizine")
                            .category("TABLET").strength("10mg").unitPrice(new BigDecimal("3.00"))
                            .manufacturer("Allergy Care").isActive(true).build(),
                    Medicine.builder().medicineCode("MED005").medicineName("Omeprazole 20mg").genericName("Omeprazole")
                            .category("CAPSULE").strength("20mg").unitPrice(new BigDecimal("8.00"))
                            .manufacturer("Gastro Pharma").isActive(true).build()
            );

            medicineRepository.saveAll(medicines);
            log.info("   ✓ Created {} sample medicines", medicines.size());
        } else {
            log.info("   Sample medicines already exist");
        }
    }

    private void initializeAdminUser(Hospital hospital) {
        log.info("👤 Initializing Primary Admin User...");

        Role adminRole = roleRepository.findByRoleName("ADMIN")
                .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

        userRepository.findByUsername("admin")
                .ifPresentOrElse(
                        user -> {
                            if (!user.getRoles().stream().anyMatch(r -> r.getRoleName().equals("ADMIN"))) {
                                Set<Role> roles = new HashSet<>(user.getRoles());
                                roles.add(adminRole);
                                user.setRoles(roles);
                                userRepository.save(user);
                                log.info("   ✓ Upgraded admin to Primary Admin: {}", user.getUsername());
                            } else {
                                log.info("   Primary Admin already exists: {}", user.getUsername());
                            }
                            log.info("   📝 Login credentials - Username: admin, Password: admin1234");
                        },
                        () -> {
                            Set<Role> roles = new HashSet<>();
                            roles.add(adminRole);

                            User admin = User.builder()
                                    .hospital(hospital)
                                    .username("admin")
                                    .email("admin@cityhospital.com")
                                    .passwordHash(passwordEncoder.encode("admin1234"))
                                    .firstName("Primary")
                                    .lastName("Administrator")
                                    .mobile("9876543210")
                                    .status(UserStatus.ACTIVE)
                                    .roles(roles)
                                    .build();

                            userRepository.save(admin);
                            log.info("   ✓ Created Primary Admin: {}", admin.getUsername());
                            log.info("   📝 Login credentials - Username: admin, Password: admin1234");
                        }
                );
    }

    private void createSampleLabTests() {
        log.info("🧪 Initializing Lab Test Templates...");

        List<LabTestTemplate> tests = List.of(
                // Blood Tests
                LabTestTemplate.builder()
                        .testCode("CBC")
                        .testName("Complete Blood Count")
                        .testCategory("BLOOD")
                        .description("Measures different components of blood")
                        .price(new BigDecimal("300"))
                        .turnaroundTime(4)
                        .sampleType("Blood")
                        .preparationInstructions("No special preparation required")
                        .isActive(true)
                        .parameters(List.of("Hemoglobin", "WBC", "RBC", "Platelets", "MCV", "MCH", "MCHC"))
                        .build(),
                LabTestTemplate.builder()
                        .testCode("LFT")
                        .testName("Liver Function Test")
                        .testCategory("BLOOD")
                        .description("Evaluates liver health")
                        .price(new BigDecimal("500"))
                        .turnaroundTime(6)
                        .sampleType("Blood")
                        .preparationInstructions("Fasting 8-12 hours")
                        .isActive(true)
                        .parameters(List.of("SGOT", "SGPT", "ALP", "Bilirubin Total", "Bilirubin Direct"))
                        .build(),
                LabTestTemplate.builder()
                        .testCode("RFT")
                        .testName("Renal Function Test")
                        .testCategory("BLOOD")
                        .description("Assesses kidney function")
                        .price(new BigDecimal("450"))
                        .turnaroundTime(6)
                        .sampleType("Blood")
                        .preparationInstructions("Fasting 8-12 hours")
                        .isActive(true)
                        .parameters(List.of("Urea", "Creatinine", "Uric Acid", "BUN"))
                        .build(),
                LabTestTemplate.builder()
                        .testCode("FBS")
                        .testName("Fasting Blood Sugar")
                        .testCategory("BLOOD")
                        .description("Measures blood glucose level")
                        .price(new BigDecimal("100"))
                        .turnaroundTime(2)
                        .sampleType("Blood")
                        .preparationInstructions("Fasting 8-12 hours")
                        .isActive(true)
                        .parameters(List.of("Glucose"))
                        .build(),
                LabTestTemplate.builder()
                        .testCode("HBA1C")
                        .testName("HbA1c (Glycated Hemoglobin)")
                        .testCategory("BLOOD")
                        .description("Average blood sugar levels over 3 months")
                        .price(new BigDecimal("400"))
                        .turnaroundTime(4)
                        .sampleType("Blood")
                        .preparationInstructions("No fasting required")
                        .isActive(true)
                        .parameters(List.of("HbA1c"))
                        .build(),
                // Urine Tests
                LabTestTemplate.builder()
                        .testCode("URINE-RM")
                        .testName("Urine Routine & Microscopy")
                        .testCategory("URINE")
                        .description("General urine test")
                        .price(new BigDecimal("150"))
                        .turnaroundTime(3)
                        .sampleType("Urine")
                        .preparationInstructions("Early morning sample preferred")
                        .isActive(true)
                        .parameters(List.of("Color", "pH", "Protein", "Glucose", "Blood", "Pus Cells", "Epithelial Cells"))
                        .build(),
                // Radiology
                LabTestTemplate.builder()
                        .testCode("XRAY-CHEST")
                        .testName("X-Ray Chest PA View")
                        .testCategory("RADIOLOGY")
                        .description("Chest X-ray")
                        .price(new BigDecimal("300"))
                        .turnaroundTime(2)
                        .sampleType("None")
                        .preparationInstructions("Remove metal objects")
                        .isActive(true)
                        .parameters(List.of("Findings", "Impression"))
                        .build(),
                LabTestTemplate.builder()
                        .testCode("USG-ABDOMEN")
                        .testName("USG Whole Abdomen")
                        .testCategory("RADIOLOGY")
                        .description("Ultrasound of abdomen")
                        .price(new BigDecimal("800"))
                        .turnaroundTime(4)
                        .sampleType("None")
                        .preparationInstructions("Empty bladder, fasting 6 hours")
                        .isActive(true)
                        .parameters(List.of("Liver", "Gallbladder", "Pancreas", "Spleen", "Kidneys", "Bladder"))
                        .build()
        );

        int created = 0;
        for (LabTestTemplate test : tests) {
            labTestTemplateRepository.findByTestCode(test.getTestCode())
                    .ifPresentOrElse(
                            existing -> log.debug("   Test already exists: {}", test.getTestName()),
                            () -> {
                                labTestTemplateRepository.save(test);
                                log.info("   ✓ Created lab test: {}", test.getTestName());
                            }
                    );
            if (labTestTemplateRepository.findByTestCode(test.getTestCode()).isEmpty()) {
                created++;
            }
        }

        if (created == 0) {
            log.info("   All lab test templates already exist");
        } else {
            log.info("   ✓ Lab Test Templates initialization completed!");
        }
    }

    private void initializePermissions() {
        log.info("🔐 Initializing Permissions...");

        String[] modules = {"PHARMACY", "LAB", "BILLING", "OPD", "IPD", "ADMIN", "PATIENT", "DOCTOR"};
        String[] actions = {"CREATE", "READ", "UPDATE", "DELETE", "MANAGE"};

        int created = 0;
        for (String module : modules) {
            for (String action : actions) {
                // Skip MANAGE for non-admin modules
                if (action.equals("MANAGE") && !module.equals("ADMIN")) {
                    continue;
                }

                Permission permission = Permission.builder()
                        .module(module)
                        .action(action)
                        .description(action + " permission for " + module + " module")
                        .isActive(true)
                        .build();

                // Check if permission already exists
                if (permissionRepository.findAll().stream()
                        .noneMatch(p -> p.getModule().equals(module) && p.getAction().equals(action))) {
                    permissionRepository.save(permission);
                    log.info("   ✓ Created permission: {} - {}", module, action);
                    created++;
                }
            }
        }

        if (created == 0) {
            log.info("   All permissions already exist");
        } else {
            log.info("   Created {} new permissions", created);
        }
    }

    private void createSuperAdminOPD(Hospital hospital) {
        log.info("👤 Initializing SuperAdmin (OPD)...");

        Role superAdminRole = roleRepository.findByRoleName("SUPER_ADMIN")
                .orElseThrow(() -> new RuntimeException("SUPER_ADMIN role not found"));

        userRepository.findByUsername("superadmin")
                .ifPresentOrElse(
                        user -> {
                            log.info("   SuperAdmin (OPD) already exists: {}", user.getUsername());
                            log.info("   📝 Login credentials - Username: superadmin, Password: admin1234");
                        },
                        () -> {
                            Set<Role> roles = new HashSet<>();
                            roles.add(superAdminRole);

                            User superAdmin = User.builder()
                                    .hospital(hospital)
                                    .username("superadmin")
                                    .email("superadmin@cityhospital.com")
                                    .passwordHash(passwordEncoder.encode("admin1234"))
                                    .firstName("OPD")
                                    .lastName("SuperAdmin")
                                    .mobile("9876543211")
                                    .status(UserStatus.ACTIVE)
                                    .roles(roles)
                                    .build();

                            userRepository.save(superAdmin);
                            log.info("   ✓ Created SuperAdmin (OPD): {}", superAdmin.getUsername());
                            log.info("   📝 Login credentials - Username: superadmin, Password: admin1234");
                        }
                );
    }

}
