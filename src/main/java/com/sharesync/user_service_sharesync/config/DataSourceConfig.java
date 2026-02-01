package com.sharesync.user_service_sharesync.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    private final AwsConfig awsConfig;
   public  DataSourceConfig(AwsConfig awsConfig)
    {
        this.awsConfig=awsConfig;
    }


    @Bean
    @Profile("dev")
    public DataSource devDataSource()
    {
        HikariDataSource dataSource=new HikariDataSource();
        dataSource.setJdbcUrl(System.getenv("SHARESYNC_USER_DATABASE_URL"));
        dataSource.setUsername(System.getenv("SHARESYNC_USER_DATABASE_USERNAME"));
        dataSource.setPassword(System.getenv("SHARESYNC_USER_DATABASE_PASSWORD"));
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return dataSource;
    }

    @Bean
    @Profile("prod")
    public DataSource prodDataSource()
    {
        HikariDataSource dataSource=new HikariDataSource();

        dataSource.setJdbcUrl("jdbc:mysql://"+awsConfig.getDbUrl()+":3306/");
        dataSource.setUsername(awsConfig.getDbUserName());
        dataSource.setPassword(awsConfig.getDbPassword());
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        return dataSource;
    }
}
