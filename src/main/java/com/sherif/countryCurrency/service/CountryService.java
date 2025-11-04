package com.sherif.countryCurrency.service;

import com.sherif.countryCurrency.dto.CountryApiResponseDto;
import com.sherif.countryCurrency.dto.ExchangeRateApiResponse;
import com.sherif.countryCurrency.entity.Country;
import com.sherif.countryCurrency.repository.CountryRepository;
import com.sherif.countryCurrency.util.ImageGenerator;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@Service
public class CountryService {

    private final ApiFetchService apiFetchService;
    private final CountryRepository countryRepository;

    public CountryService(ApiFetchService apiFetchService, CountryRepository countryRepository) {
        this.apiFetchService = apiFetchService;
        this.countryRepository = countryRepository;
    }

    public void matchCountriesWithCurrencies() throws IOException, InterruptedException {
        List<CountryApiResponseDto> countries = apiFetchService.fetchCountriesData();
        ExchangeRateApiResponse rates = apiFetchService.fetchExchangeRates();

        for (CountryApiResponseDto country : countries) {
            String currencyCode = null;

            if (country.currencies() != null && !country.currencies().isEmpty()) {
                currencyCode = country.currencies().get(0).code();
            }

            Double exchangeRate = currencyCode != null ? rates.rates().get(currencyCode) : null;
            
            if (exchangeRate == null) {
                continue; // Skip countries without valid exchange rates
            }
            Country country1 = countryRepository.findByName(country.name());
            if(country1 == null){
                Country newCountry = new Country();
                newCountry.setCapital(country.capital());
                newCountry.setCurrencyCode(currencyCode);
                newCountry.setName(country.name());
                setFields(country, exchangeRate, newCountry);
            }else{
                country1.setCapital(country.capital());
                country1.setCurrencyCode(currencyCode);
                setFields(country, exchangeRate, country1);
            }

        }

        ImageGenerator.generateImage(countries.size(), countryRepository.findTop5ByOrderByEstimatedGDPDesc(), "cache/image.png");
    }

    private void setFields(CountryApiResponseDto country, Double exchangeRate, Country country1) {
        country1.setRegion(country.region());
        country1.setExchangeRate(exchangeRate);
        country1.setFlagUrl(country.flag());
        country1.setPopulation(country.population());

        double estimatedGdp = country.population() * (Math.random() * 1000 + 1000) / exchangeRate;
        country1.setEstimatedGDP(estimatedGdp);
        countryRepository.save(country1);
    }

    public List<Country> getCountries(String region, String currency) {
        if(region == null && currency == null) {
            return countryRepository.findAll();
        }
        if(region != null && currency != null) {
            return countryRepository.findByRegionAndCurrencyCode(region, currency);
        }
        if(region == null ){
            return countryRepository.findByCurrencyCode(currency);
        }
        return countryRepository.findByRegion(region);
    }

    public List<Country> getCountries(){
        return countryRepository.findAll();
    }

    public Country getCountryByName(String countryName) {
        return countryRepository.findByName(countryName);
    }

    public Map<String, String > getStatus() {
        String totalCountries = String.valueOf(countryRepository.count());
        String lastUpdated = countryRepository.findAll().stream()
                .map(country -> country.getLastUpdated().toString())
                .max(String::compareTo)
                .orElse("N/A");
        return Map.of("totalCountries", totalCountries, "last_Updated_at", lastUpdated);
    }


}

