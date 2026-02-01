package com.sharesync.user_service_sharesync.controller;

import com.sharesync.user_service_sharesync.apiResponse.ApiResponse;
import com.sharesync.user_service_sharesync.config.Bucket4jConfig;
import com.sharesync.user_service_sharesync.dto.NewUserDto;
import com.sharesync.user_service_sharesync.dto.PasswordDto;
import com.sharesync.user_service_sharesync.service.ForgotPasswordService;
import com.sharesync.user_service_sharesync.service.NewUserService;
import com.sharesync.user_service_sharesync.service.RedisService;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user/v1")
public class ForgotPasswordController {

    private static final Logger logger = LoggerFactory.getLogger(ForgotPasswordController.class);
    private final NewUserService newUserService;
    private final RedisService redisService;
    private final Bucket4jConfig bucket4jConfig;
    private final ForgotPasswordService forgotPasswordService;

    public ForgotPasswordController(ForgotPasswordService forgotPasswordService,Bucket4jConfig bucket4jConfig,NewUserService newUserService,RedisService redisService)
    {
        this.newUserService=newUserService;
        this.redisService=redisService;
        this.bucket4jConfig=bucket4jConfig;
        this.forgotPasswordService=forgotPasswordService;
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>> forgotPassword(@RequestBody @Valid NewUserDto newUserDto)
    {
        logger.info("Forgot-password request received for mail id:{}",newUserDto.getUserMailId());
        try
        {
            if(newUserService.isMailIdAlreadyAvailable(newUserDto.getUserMailId()))
            {
                logger.info("Mailid exists");
                String uuid= newUserService.storeMailIdWithUUID(newUserDto.getUserMailId());
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(HttpStatus.OK,"Mail id exists",uuid));
            }
            else {
                logger.info("Mail id does not exists");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(HttpStatus.NOT_FOUND,"Mail id does not exist",null));

            }
        }
        catch (Exception exception) {
            logger.error("Internal error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error occurred", null));
        }
    }

    @PatchMapping("/password-change")
    public ResponseEntity<ApiResponse<String>> changePassword(@RequestBody @Valid PasswordDto passwordDto)
    {
        String mailId=redisService.findMailId(passwordDto.getUuid());
        logger.info("Password change request requested for mail id:{}",mailId);
        try
        {
            logger.info("Checking tokens available for password change");
            Bucket passwordBucket= bucket4jConfig.resolveWrongPasswordBucket(mailId);
            if(passwordBucket.tryConsume(1))
            {
                forgotPasswordService.changePassword(mailId,passwordDto.getPassword());
                logger.info("Password changed successfully");
                return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<>(HttpStatus.OK,"Password changed successfully",null));
            }
            else {
                logger.error("Password change limit reached");
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(new ApiResponse<>(HttpStatus.TOO_MANY_REQUESTS,"Password changing limit reached.Try again tomorrow",null));
            }
        }
        catch (Exception exception) {
            logger.error("Internal error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error occurred", null));
        }
    }

}
