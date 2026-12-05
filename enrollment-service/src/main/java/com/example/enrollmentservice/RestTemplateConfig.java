
package com.example.enrollmentservice;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        // Maximum time to establish connection: 3 seconds
        factory.setConnectTimeout(3000);

        // Maximum time to wait for response: 3 seconds
        factory.setReadTimeout(3000);

        return new RestTemplate(factory);
    }
}
