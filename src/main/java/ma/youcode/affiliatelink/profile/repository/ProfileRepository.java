package ma.youcode.affiliatelink.profile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import ma.youcode.affiliatelink.profile.entity.Profile;

public interface ProfileRepository extends JpaRepository<Profile, Long> {

    boolean existsByEmailIgnoreCase(String email);

    Optional<Profile> findByEmail(String email);

    Optional<Profile> findByEmailIgnoreCase(String email);
}
