package com.sharesync.user_service_sharesync.controller;

import com.sharesync.user_service_sharesync.apiResponse.ApiResponse;
import com.sharesync.user_service_sharesync.dto.LoginRequestDto;
import com.sharesync.user_service_sharesync.jwt.JwtUtil;
import com.sharesync.user_service_sharesync.service.CustomUserDetailsService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/v1")
public class SignInController {

    private static final Logger logger = LoggerFactory.getLogger(SignInController.class);

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService customUserDetailsService;
    public SignInController(JwtUtil jwtUtil,CustomUserDetailsService customUserDetailsService,AuthenticationManager authenticationManager)
    {
        this.authenticationManager=authenticationManager;
        this.customUserDetailsService=customUserDetailsService;
        this.jwtUtil=jwtUtil;
    }

    @PostMapping("/signin")
    public ResponseEntity<ApiResponse<String>> signIn(@RequestBody @Valid LoginRequestDto loginRequestDto)
    {
        logger.info("Login request received for mailId:{}",loginRequestDto.getUserMailId());
        System.out.println(loginRequestDto.getPassword());
        try
        {
            Authentication authentication=authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequestDto.getUserMailId(),loginRequestDto.getPassword()));

            logger.info("Authentication successful: {}", authentication);
            System.out.println("Authentication object: " + authentication);
            Long userId=customUserDetailsService.findUserId(loginRequestDto.getUserMailId());

            String token= jwtUtil.generateToken(userId);
            logger.info("Generate token is:{}",token);
            HttpHeaders headers=new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION,"Bearer "+token);
            return ResponseEntity.status(HttpStatus.OK)
                    .headers(headers)
                    .body(new ApiResponse<>(HttpStatus.OK,"Login successful",null));
        }
          catch (AuthenticationException ex) {
            logger.error("Authentication failed for mailId: {}", loginRequestDto.getUserMailId());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse<>(HttpStatus.UNAUTHORIZED, "Authentication failed.Inavlid Mail ID or Password", null));

        } catch (Exception ex) {
            logger.error("Unexpected error during login: {}", ex.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", null));
        }



    }
}
