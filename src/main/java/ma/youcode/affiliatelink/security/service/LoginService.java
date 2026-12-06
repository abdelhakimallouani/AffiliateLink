package ma.youcode.affiliatelink.security.service;

import ma.youcode.affiliatelink.security.dto.request.LoginRequest;
import ma.youcode.affiliatelink.security.dto.response.AuthResponse;

public interface LoginService {

    AuthResponse login(LoginRequest requestDTO);
}