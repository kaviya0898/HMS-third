package com.sharesync.user_service_sharesync.controller;

import com.sharesync.user_service_sharesync.apiResponse.ApiResponse;
import com.sharesync.user_service_sharesync.config.Bucket4jConfig;
import com.sharesync.user_service_sharesync.dto.NewUserDto;
import com.sharesync.user_service_sharesync.dto.OtpDto;
import com.sharesync.user_service_sharesync.dto.PasswordDto;
import com.sharesync.user_service_sharesync.service.NewUserService;
import com.sharesync.user_service_sharesync.service.RedisService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/v1")
public class SignUpcontroller {
    private static final Logger logger = LoggerFactory.getLogger(SignUpcontroller.class);

    private final NewUserService newUserService;
    private final Bucket4jConfig bucket4jConfig;
    private final RedisService redisService;

    public SignUpcontroller(RedisService redisService,StringRedisTemplate stringRedisTemplate,NewUserService newUserService, Bucket4jConfig bucket4jConfig) {
        this.newUserService = newUserService;
        this.bucket4jConfig = bucket4jConfig;
        this.redisService=redisService;
    }

    @PostMapping("/new/user")
    public ResponseEntity<ApiResponse<String>> newUserRegistration(@RequestBody @Valid NewUserDto newUserDto) {
        logger.info("New user registration request received for mail id:{}", newUserDto.getUserMailId());
        try {
            logger.info("Checking OTP request rate limit");
            Bucket otpBucket = bucket4jConfig.resolveOtpgenerationBucket(newUserDto.getUserMailId());

            if (otpBucket.tryConsume(1)) {
                logger.info("Mail id redirected to service layer to check duplication");
                if (newUserService.isMailIdAlreadyAvailable(newUserDto.getUserMailId())) {
                    logger.info("Mail id already exists");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(HttpStatus.BAD_REQUEST, "Mail id already exists", null));
                } else {
                    logger.info("New user mail Id is redirected to otp service");
                    newUserService.processOtpForRegistration(newUserDto.getUserMailId());
                    String uuid=newUserService.storeMailIdWithUUID(newUserDto.getUserMailId());
                    return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(HttpStatus.OK, "OTP sent to registered mail ID", uuid));

                }
            } else {
                logger.warn("OTP request limit exceeded for mail Id:{}", newUserDto.getUserMailId());
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiResponse<>(HttpStatus.TOO_MANY_REQUESTS, "Too many OTP request.Try again after 5 minutes", null));
            }
        } catch (Exception exception) {
            logger.error("Error in new registration");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error occurred", null));
        }
    }

    @PostMapping("/otp/verification")
    public ResponseEntity<ApiResponse<String>> otpVerification(@RequestBody @Valid OtpDto otpDto)
    {
        String mailId=redisService.findMailId(otpDto.getUuid());
        logger.info("OTP verification request received ");
        try
        {
            logger.info("Checking OTP request rate limit");
            Bucket otpVerificationBucket= bucket4jConfig.resolveWrongOtpBucket(mailId);
            if(otpVerificationBucket.tryConsume(1))
            {
              logger.info("OTP verification request redirected to service layer");
              if(newUserService.verifyOtp(mailId,otpDto.getOtp()))
              {
                  logger.info("OTP verification successful");
                  return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(HttpStatus.OK,"OTP verification successful", otpDto.getUuid()));
              }
              else {
                  logger.info("OTP entered is wrong");
                  return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(HttpStatus.BAD_REQUEST,"OTP is wrong.PLEASE try again.",null));
              }
            }
            else {
                logger.error("OTP attempt exceeded for mail Id:{}",mailId);
                newUserService.removeOtp(mailId);
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiResponse<>(HttpStatus.TOO_MANY_REQUESTS,"Multiple incorrect attempt.Try again after 5 minutes",null));
            }
        }
        catch (Exception exception) {
            logger.error("Error in new registration");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error occurred", null));
        }
    }

    @PostMapping("/new/user/password")
    public ResponseEntity<ApiResponse<String>> userPassword(@RequestBody @Valid PasswordDto passwordDto)
    {
        String mailId=redisService.findMailId(passwordDto.getUuid());
        logger.info("Password request received for mailId:{}",mailId);
        try
        {
            logger.info("Request redirected to service layer");
            newUserService.saveUser(mailId,passwordDto.getPassword());
            logger.info("User saved successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(HttpStatus.CREATED,"New user successfully saved",null));
        }
        catch (Exception exception) {
            logger.error("Error in new registration");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error occurred", null));
        }
    }
}
