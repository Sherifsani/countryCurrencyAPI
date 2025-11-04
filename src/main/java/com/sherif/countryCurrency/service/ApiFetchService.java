package com.sherif.countryCurrency.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sherif.countryCurrency.dto.CountryApiResponseDto;
import com.sherif.countryCurrency.dto.ExchangeRateApiResponse;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Service
public class ApiFetchService {
    private static final String COUNTRIES_API_URL = "https://restcountries.com/v2/all?fields=name,capital,region,population,flag,currencies";
    private static final String EXCHANGE_RATE_API_URL = "https://open.er-api.com/v6/latest/USD";
    private final HttpClient client;
    private final ObjectMapper objectMapper;

    public ApiFetchService(ObjectMapper objectMapper) {
        client = HttpClient.newHttpClient();
        this.objectMapper = objectMapper;
    }

    public List<CountryApiResponseDto> fetchCountriesData() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(COUNTRIES_API_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<List<CountryApiResponseDto>>() {});
    }

    public ExchangeRateApiResponse fetchExchangeRates() throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(EXCHANGE_RATE_API_URL))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return objectMapper.readValue(response.body(), new TypeReference<ExchangeRateApiResponse>() {});
    }


}
