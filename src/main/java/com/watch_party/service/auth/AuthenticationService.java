
package com.watch_party.service.auth;
import com.watch_party.dto.auth.AuthResponse;
import com.watch_party.dto.auth.LoginRequest;
import com.watch_party.dto.auth.RegisterRequest;

public interface AuthenticationService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}

