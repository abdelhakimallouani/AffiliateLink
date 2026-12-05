// package ma.youcode.affiliatelink.profile.config;

// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.boot.CommandLineRunner;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;

// import ma.youcode.affiliatelink.profile.entity.Admin;
// import ma.youcode.affiliatelink.profile.repository.AdminRepository;

// @Component
// public class AdminInitializer implements CommandLineRunner {

//     private final AdminRepository adminRepository;
//     private final PasswordEncoder passwordEncoder;

//     @Value("${app.admin.email}")
//     private String adminEmail;

//     @Value("${app.admin.password}")
//     private String adminPassword;

//     public AdminInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
//         this.adminRepository = adminRepository;
//         this.passwordEncoder = passwordEncoder;
//     }

//     @Override
//     @Transactional
//     public void run(String... args) {

//         // Vérifier si un Admin existe déjà
//         if (adminRepository.findByEmail(adminEmail).isPresent()) {
//             return;
//         }

//         // Encoder le mot de passe
//         String encodedPassword = passwordEncoder.encode(adminPassword);

//         // Créer le compte Admin
//         Admin admin = new Admin(adminEmail, encodedPassword);

//         // Enregistrer dans PostgreSQL
//         adminRepository.save(admin);
//     }
// }