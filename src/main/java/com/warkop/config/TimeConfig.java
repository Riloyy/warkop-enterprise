package com.warkop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class TimeConfig {

    @Bean
    public Clock appClock(@Value("${warkop.timezone:Asia/Jakarta}") String timezone) {
        return Clock.system(ZoneId.of(timezone));
    }
}
