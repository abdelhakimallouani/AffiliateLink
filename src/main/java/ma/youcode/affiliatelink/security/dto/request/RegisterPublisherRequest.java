package ma.youcode.affiliatelink.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import ma.youcode.affiliatelink.profile.enums.Niche;

public record RegisterPublisherRequest(

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8, max = 16)
        String password,

        @NotBlank
        String firstName,

        @NotBlank
        String lastName,

        @NotNull
        Niche niche,

        @Size(max = 1000)
        String bio,

        @NotBlank
        String country
) {}
