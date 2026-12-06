package ma.youcode.affiliatelink.profile.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.enums.Role;

@Entity
@Table(name = "profile_admins")
@PrimaryKeyJoinColumn(name = "profile_id")
public class Admin extends Profile {

    protected Admin() {
    }

    public Admin(String email, String passwordHash) {
        super(email, passwordHash, Role.ADMIN);
        setStatus(ProfileStatus.ACTIVE);
    }
}
