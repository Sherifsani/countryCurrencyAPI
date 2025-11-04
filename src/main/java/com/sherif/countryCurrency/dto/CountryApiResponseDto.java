package com.sherif.countryCurrency.dto;

import java.util.List;

public record CountryApiResponseDto(
    String name,
    String capital,
    String region,
    Integer population,
    List<Currencies> currencies,
    String flag,
    boolean independent
){
}
