package ma.youcode.affiliatelink.profile.entity;

import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.enums.Role;
import jakarta.persistence.*;

@Entity
@Table(name = "profile_profiles")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Profile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProfileStatus status = ProfileStatus.PENDING;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "token_version", nullable = false)
    private Integer tokenVersion = 0;

    protected Profile() {
    }

    protected Profile(String email) {
        this.email = email;
        this.status = ProfileStatus.PENDING;
    }

    protected Profile(String email, String passwordHash, Role role) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.status = ProfileStatus.PENDING;
        this.tokenVersion = 0;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public ProfileStatus getStatus() {
        return status;
    }

    public Role getRole() {
        return role;
    }

    public Integer getTokenVersion() {
        return tokenVersion;
    }

    public void setStatus(ProfileStatus status) {
        this.status = status;

        if (status == ProfileStatus.SUSPENDED) {
            this.tokenVersion++;
        }
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void suspend() {
        this.status = ProfileStatus.SUSPENDED;
    }

}
