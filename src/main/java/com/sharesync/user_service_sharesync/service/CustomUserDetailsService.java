package com.sharesync.user_service_sharesync.service;

import com.sharesync.user_service_sharesync.model.UserLoginTable;
import com.sharesync.user_service_sharesync.repository.UserLoginTableRepository;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserLoginTableRepository userLoginTableRepository;

    public CustomUserDetailsService(UserLoginTableRepository userLoginTableRepository)
    {
        this.userLoginTableRepository=userLoginTableRepository;
    }


    @Override
    public UserDetails loadUserByUsername(String userMailId) throws UsernameNotFoundException {

        UserLoginTable user=userLoginTableRepository.findByUserMailId(userMailId)
                .orElseThrow(()->new UsernameNotFoundException("Mail ID does not exist"));

        System.out.println(user.getUserMailId());
        System.out.println("Encoded password from DB: " + user.getUserPassword());
        return new org.springframework.security.core.userdetails.User(
                user.getUserMailId(),
                user.getUserPassword(),
                new ArrayList<>()
        );
    }

    public Long findUserId(@NotNull(message = "Mail id should not be empty") @Email(message = "Invalid mail format") String userMailId) {

        UserLoginTable userLoginTable=userLoginTableRepository.findByUserMailId(userMailId)
                .orElseThrow(()->new UsernameNotFoundException("User not found"));

        return userLoginTable.getUserId();
    }
}
