package ma.youcode.affiliatelink.security.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterAdvertiserRequest(

        @NotBlank @Email String email,

        @NotBlank @Size(min = 8, max = 16) String password,

        @NotBlank @Size(max = 150) String companyName,

        @NotBlank String sector,

        @Size(max = 255) String website) {
}
