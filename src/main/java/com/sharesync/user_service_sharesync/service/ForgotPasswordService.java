package com.sharesync.user_service_sharesync.service;

import com.sharesync.user_service_sharesync.config.PasswordEncoderConfig;
import com.sharesync.user_service_sharesync.model.UserLoginTable;
import com.sharesync.user_service_sharesync.repository.UserLoginTableRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class ForgotPasswordService {

    private static final Logger logger = LoggerFactory.getLogger(ForgotPasswordService.class);

    private final UserLoginTableRepository userLoginTableRepository;
    private final PasswordEncoderConfig passwordEncoderConfig;
    public ForgotPasswordService(PasswordEncoderConfig passwordEncoderConfig,UserLoginTableRepository userLoginTableRepository)
    {
        this.userLoginTableRepository=userLoginTableRepository;
        this.passwordEncoderConfig=passwordEncoderConfig;

    }

    public void changePassword(String mailId, String password) {
        logger.info("Password request requested for mailId:{}",mailId);
        try
        {
            UserLoginTable userLoginTable = userLoginTableRepository.findByUserMailId(mailId)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found with mailId: " + mailId));

            userLoginTable.setUserPassword(passwordEncoderConfig.passwordEncoder().encode(password));
            userLoginTableRepository.save(userLoginTable);
            logger.info("Password successfully changed for mailId: {}", mailId);
        }
        catch (Exception e) {
            logger.error("Error changing password for mailId: {}", mailId, e);
            throw new RuntimeException("Failed to change password.", e);
        }

    }
}
