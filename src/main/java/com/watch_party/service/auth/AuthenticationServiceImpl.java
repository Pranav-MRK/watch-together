
package com.watch_party.service.auth;

import com.watch_party.dto.UserCreateRequest;
import com.watch_party.dto.auth.AuthResponse;
import com.watch_party.dto.auth.LoginRequest;
import com.watch_party.dto.auth.RegisterRequest;

import com.watch_party.security.CustomUserDetailsService;
import com.watch_party.security.JwtService;
import com.watch_party.service.UserService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtService jwtService;

    @Override
    public AuthResponse register(RegisterRequest request) {

        UserCreateRequest userRequest = new UserCreateRequest();

        userRequest.setUsername(request.getUsername());
        userRequest.setEmail(request.getEmail());
        userRequest.setPassword(request.getPassword());

        // Reuse existing registration logic
        userService.createUser(userRequest);

        // Load the newly registered user
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(request.getEmail());

        // Generate JWT
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token, "Bearer");
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        // Authenticate email and password
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // Load authenticated user details
        UserDetails userDetails =
                userDetailsService.loadUserByUsername(request.getEmail());

        // Generate JWT
        String token = jwtService.generateToken(userDetails);

        return new AuthResponse(token, "Bearer");
    }
}
