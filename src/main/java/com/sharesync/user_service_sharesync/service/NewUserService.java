package com.sharesync.user_service_sharesync.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sharesync.user_service_sharesync.config.AwsConfig;
import com.sharesync.user_service_sharesync.config.PasswordEncoderConfig;
import com.sharesync.user_service_sharesync.controller.SignUpcontroller;
import com.sharesync.user_service_sharesync.dto.MailServiceDto;
import com.sharesync.user_service_sharesync.dto.WelcomeMailDto;
import com.sharesync.user_service_sharesync.model.UserLoginTable;
import com.sharesync.user_service_sharesync.repository.UserLoginTableRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.UUID;

@Service
public class NewUserService {

    private static final Logger logger = LoggerFactory.getLogger(NewUserService.class);

    private final UserLoginTableRepository userLoginTableRepository;
    private final RedisService redisService;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;
    private final AwsConfig awsConfig;
    private final PasswordEncoderConfig passwordEncoderConfig;


    public NewUserService(PasswordEncoderConfig passwordEncoderConfig,AwsConfig awsConfig,ObjectMapper objectMapper,RabbitTemplate rabbitTemplate,UserLoginTableRepository userLoginTableRepository,RedisService redisService) {
        this.userLoginTableRepository = userLoginTableRepository;
        this.redisService=redisService;
        this.rabbitTemplate=rabbitTemplate;
        this.objectMapper=objectMapper;
        this.awsConfig=awsConfig;
        this.passwordEncoderConfig=passwordEncoderConfig;
    }

    public boolean isMailIdAlreadyAvailable( String userMailId) {

        logger.info("Checking if mail Id exists in service layer for mailId:{}",userMailId);
        return userLoginTableRepository.existsByUserMailId(userMailId);
    }



    public static String generateOtp()
    {
        Random random = new Random();
        int sixDigitNumber = 100000 + random.nextInt(900000);
        return String.valueOf(sixDigitNumber);
    }


    public void processOtpForRegistration( String userMailId) {
        logger.info("Generating OTP for mail ID:{}",userMailId);
        String otp=generateOtp();
        String message="";
        redisService.storeOtp(userMailId,otp);
        logger.info("Otp sent to rabbitmq service");
        MailServiceDto mailServiceDto=new MailServiceDto(userMailId,otp);
        try {
            message= objectMapper.writeValueAsString(mailServiceDto);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        System.out.println(message);
        rabbitTemplate.convertAndSend(awsConfig.getUserRegistrationExchnage(),awsConfig.getUserRegistrationRoutingKey(),message);

    }

    public String storeMailIdWithUUID( String userMailId) {
        logger.info("Storing user mail Id with identifier");
        String uuid= String.valueOf(UUID.randomUUID());
        redisService.storeMailId(uuid,userMailId);
        return uuid;
    }

    public void removeOtp(String mailId) {
        logger.info("Deleting otp");
        redisService.deleteOtp(mailId);
    }

    public boolean verifyOtp(String mailId, String otp) {

        String storedOtp=redisService.findOtp(mailId);
        if(storedOtp.equals(otp))
        {
            return true;
        }
        return false;
    }

    @Transactional
    public void saveUser(String mailId, String password) {

        logger.info("Request received for mailId{} and password{} ",mailId,password);
        UserLoginTable userLoginTable=new UserLoginTable();
        userLoginTable.setUserMailId(mailId);
        userLoginTable.setUserPassword(passwordEncoderConfig.passwordEncoder().encode(password));
        userLoginTableRepository.save(userLoginTable);
        logger.info("User saved successfully with mailId: {}", mailId);
        String message="";
        WelcomeMailDto welcomeMailDto=new WelcomeMailDto(mailId);
        try {
            message=objectMapper.writeValueAsString(welcomeMailDto);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        logger.info("Request will be sent to rabbitmq for welcome mail");
        rabbitTemplate.convertAndSend(awsConfig.getUserRegistrationExchnage(),awsConfig.getUserWelcomeMailRoutingKey(),message);
    }
}
