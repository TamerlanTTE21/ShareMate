package com.sharemate.gateway.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class ClientConfig {

    @Bean
    public RestClient serverRestClient(@Value("${sharemate-server.url}") String serverUrl) {
        return RestClient.builder()
                .baseUrl(serverUrl)
                .requestFactory(new JdkClientHttpRequestFactory())
                .build();
    }
}