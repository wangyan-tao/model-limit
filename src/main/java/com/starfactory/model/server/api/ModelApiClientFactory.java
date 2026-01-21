package com.starfactory.model.server.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.OkHttpClient;
import org.springframework.stereotype.Component;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

import java.util.concurrent.TimeUnit;

@Component
public class ModelApiClientFactory {

    private final ObjectMapper objectMapper;

    public ModelApiClientFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public ModelApiClient createClient(String baseUrl) {
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(4, TimeUnit.MINUTES)
                .build();

        return new Retrofit.Builder()
                .baseUrl(baseUrl.endsWith("/") ? baseUrl : baseUrl + "/")
                .addConverterFactory(JacksonConverterFactory.create(objectMapper))
                .client(client)
                .build()
                .create(ModelApiClient.class);
    }
}

