package com.sharesync.user_service_sharesync.config;

import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.ssm.SsmClient;
import software.amazon.awssdk.services.ssm.model.GetParameterRequest;
import software.amazon.awssdk.services.ssm.model.GetParameterResponse;

@Configuration
public class AwsConfig {

    private static final SsmClient ssmClient=SsmClient.create();

    public static String getParamaterName(String parameterName)
    {
        GetParameterRequest parameterRequest=GetParameterRequest.builder()
                .name(parameterName)
                .withDecryption(true)
                .build();

        GetParameterResponse parameterResponse=ssmClient.getParameter(parameterRequest);
        System.out.println(parameterResponse.parameter().value());
        return parameterResponse.parameter().value();
    }

    public String getUserRegistrationExchnage()
    {
        return getParamaterName("/rabbitmq/user/registration/exchange");
    }
    public String getUserRegistrationQueue()
    {
        return getParamaterName("/rabbitmq/user/registration/queue");
    }
    public String getUserRegistrationRoutingKey()
    {
        return getParamaterName("/rabbitmq/user/registration/queue");
    }
    public String getUserWelcomeMailQueue()
    {
        return getParamaterName("/rabbitmq/user/welcome.mail/queue");
    }
    public String getUserWelcomeMailRoutingKey()
    {
        return getParamaterName("/rabbitmq/user/welcome.mail/routing_key");
    }
    public String getDbUrl()
    {
        return getParamaterName("/sharesync/db/url");
    }
    public String getDbUserName()
    {
        return getParamaterName("/sharesync/db/username");
    }
    public String getDbPassword()
    {
        return getParamaterName("/sharesync/db/password");
    }
}
