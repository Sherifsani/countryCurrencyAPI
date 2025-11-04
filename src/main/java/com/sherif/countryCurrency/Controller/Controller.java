package com.sherif.countryCurrency.Controller;

import com.sherif.countryCurrency.dto.CountryApiResponseDto;
import com.sherif.countryCurrency.dto.ExchangeRateApiResponse;
import com.sherif.countryCurrency.entity.Country;
import com.sherif.countryCurrency.service.ApiFetchService;
import com.sherif.countryCurrency.service.CountryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/countries")
public class Controller {
    private final ApiFetchService apiFetchService;
    private final CountryService countryService;

    @PostMapping("/refresh")
    public ResponseEntity<List<Country>> refreshCountriesData() throws IOException, InterruptedException {
        countryService.matchCountriesWithCurrencies();
        return ResponseEntity.ok(countryService.getCountries());
    }

    @GetMapping
    public ResponseEntity<List<Country>> getCountries(
            @RequestParam (required = false) String region,
            @RequestParam(required = false) String currency
    ) {
        return ResponseEntity.ok(countryService.getCountries(region, currency));
    }

    @GetMapping("/{countryName}")
    public ResponseEntity<Country> getCountryByName(@PathVariable String countryName){
        return ResponseEntity.ok(countryService.getCountryByName(countryName));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Country>> get(){
        return ResponseEntity.ok(countryService.getCountries());
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String , String>> getStatus(){
        return ResponseEntity.ok(countryService.getStatus());
    }

    @GetMapping("/image")
    public ResponseEntity<?> getSummaryImage() throws IOException {
        File image = new File("cache/image.png");
        if(!image.exists()){
            return ResponseEntity.status(404).body("Image not found. Please refresh the data first.");
        }
        byte[] imageBytes = java.nio.file.Files.readAllBytes(image.toPath());
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(imageBytes);
    }

}
