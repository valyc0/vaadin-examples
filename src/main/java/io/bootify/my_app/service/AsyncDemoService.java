package io.bootify.my_app.service;

import io.bootify.my_app.model.City;
import io.bootify.my_app.model.Country;
import io.bootify.my_app.model.Employee;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class AsyncDemoService {

    private static final long FAKE_DELAY_MS = 600L;

    private static final List<Country> COUNTRIES = List.of(
            new Country("IT", "Italia"),
            new Country("FR", "Francia"),
            new Country("DE", "Germania"),
            new Country("ES", "Spagna"));

    private static final List<City> CITIES = List.of(
            new City(1, "Roma", "IT"),
            new City(2, "Milano", "IT"),
            new City(3, "Napoli", "IT"),
            new City(4, "Parigi", "FR"),
            new City(5, "Lione", "FR"),
            new City(6, "Berlino", "DE"),
            new City(7, "Monaco", "DE"),
            new City(8, "Madrid", "ES"),
            new City(9, "Barcellona", "ES"));

    private static final List<Employee> EMPLOYEES = List.of(
            new Employee(1, "Mario Rossi", "mario.rossi@example.com", "Roma", "IT"),
            new Employee(2, "Luca Bianchi", "luca.bianchi@example.com", "Milano", "IT"),
            new Employee(3, "Giulia Verdi", "giulia.verdi@example.com", "Napoli", "IT"),
            new Employee(4, "Sophie Martin", "sophie.martin@example.com", "Parigi", "FR"),
            new Employee(5, "Jean Dupont", "jean.dupont@example.com", "Lione", "FR"),
            new Employee(6, "Hans Muller", "hans.muller@example.com", "Berlino", "DE"),
            new Employee(7, "Anna Schmidt", "anna.schmidt@example.com", "Monaco", "DE"),
            new Employee(8, "Carlos Lopez", "carlos.lopez@example.com", "Madrid", "ES"),
            new Employee(9, "Maria Garcia", "maria.garcia@example.com", "Barcellona", "ES"));

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Async
    public CompletableFuture<String> getCountriesJson() {
        return CompletableFuture.completedFuture(delayedJson(COUNTRIES));
    }

    @Async
    public CompletableFuture<String> getCitiesJson(String countryCode) {
        List<City> cities = CITIES.stream()
                .filter(c -> c.countryCode().equals(countryCode))
                .toList();
        return CompletableFuture.completedFuture(delayedJson(cities));
    }

    @Async
    public CompletableFuture<String> getEmployeesJson(String countryCode) {
        List<Employee> employees = EMPLOYEES.stream()
                .filter(e -> e.countryCode().equals(countryCode))
                .toList();
        return CompletableFuture.completedFuture(delayedJson(employees));
    }

    private String delayedJson(Object value) {
        sleep();
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Unable to serialize fake data", e);
        }
    }

    private void sleep() {
        try {
            Thread.sleep(FAKE_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
