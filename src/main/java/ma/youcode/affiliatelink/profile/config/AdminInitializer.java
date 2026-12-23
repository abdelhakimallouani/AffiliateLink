package ma.youcode.affiliatelink.profile.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.profile.entity.Admin;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminInitializer implements CommandLineRunner {

    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Override
    public void run(String... args) {

        Profile profile = profileRepository
                .findByEmailIgnoreCase(adminEmail.trim())
                .orElse(null);

        // Admin does not exist: create it
        if (profile == null) {

            Admin admin = new Admin(
                    adminEmail.trim(),
                    passwordEncoder.encode(adminPassword));

            admin.setStatus(ProfileStatus.ACTIVE);
            profileRepository.save(admin);

            log.info("event=ADMIN_ACCOUNT_CREATED");
            return;
        }

        if (profile instanceof Admin admin) {

            admin.setStatus(ProfileStatus.ACTIVE);

            if (!passwordEncoder.matches(
                    adminPassword,
                    admin.getPasswordHash())) {

                admin.setPasswordHash(
                        passwordEncoder.encode(adminPassword));

                log.info("event=ADMIN_PASSWORD_UPDATED");
            } else {
                log.debug("event=ADMIN_PASSWORD_VERIFIED");
            }

            profileRepository.save(admin);
            return;
        }

        throw new IllegalStateException("The configured admin email belongs to another profile type.");
    }
}