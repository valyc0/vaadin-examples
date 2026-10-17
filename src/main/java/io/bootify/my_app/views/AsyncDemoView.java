package io.bootify.my_app.views;

import io.bootify.my_app.model.City;
import io.bootify.my_app.model.Country;
import io.bootify.my_app.model.Employee;
import io.bootify.my_app.service.AsyncDemoService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = "async-demo", layout = MainLayout.class)
@PageTitle("Demo Chiamate Asincrone")
public class AsyncDemoView extends VerticalLayout {

    private static final TypeReference<List<Country>> COUNTRIES = new TypeReference<>() {};
    private static final TypeReference<List<City>> CITIES = new TypeReference<>() {};
    private static final TypeReference<List<Employee>> EMPLOYEES = new TypeReference<>() {};

    private static final org.slf4j.Logger LOG = org.slf4j.LoggerFactory.getLogger(AsyncDemoView.class);

    private final AsyncDemoService service;
    private final ObjectMapper mapper = new ObjectMapper();

    private final ComboBox<Country> countryCombo = new ComboBox<>("Paese");
    private final ComboBox<City> cityCombo = new ComboBox<>("Città");
    private final Grid<Employee> employeeGrid = new Grid<>(Employee.class, false);
    private final Span status = new Span();

    private List<Employee> employees = List.of();

    public AsyncDemoView(AsyncDemoService service) {
        this.service = service;

        setPadding(true);
        setSpacing(true);
        setSizeFull();

        countryCombo.setWidth("300px");
        countryCombo.setItemLabelGenerator(Country::name);
        countryCombo.setPlaceholder("Seleziona un paese");

        cityCombo.setWidth("300px");
        cityCombo.setItemLabelGenerator(City::name);
        cityCombo.setPlaceholder("Seleziona una città");
        cityCombo.setEnabled(false);

        employeeGrid.addColumn(Employee::id).setHeader("ID").setWidth("80px").setFlexGrow(0);
        employeeGrid.addColumn(Employee::name).setHeader("Nome");
        employeeGrid.addColumn(Employee::email).setHeader("Email");
        employeeGrid.addColumn(Employee::city).setHeader("Città");
        employeeGrid.setWidthFull();
        employeeGrid.setHeight("300px");

        status.getStyle().set("color", "var(--lumo-secondary-text-color)");

        HorizontalLayout combos = new HorizontalLayout(countryCombo, cityCombo);
        combos.setAlignItems(Alignment.END);

        countryCombo.addValueChangeListener(e -> {
            cityCombo.clear();
            if (e.getValue() == null) {
                cityCombo.setItems(List.of());
                cityCombo.setEnabled(false);
                employees = List.of();
                employeeGrid.setItems(employees);
            } else {
                loadCities(e.getValue().code());
                loadEmployees(e.getValue().code());
            }
        });

        cityCombo.addValueChangeListener(e -> {
            String cityName = e.getValue() == null ? null : e.getValue().name();
            List<Employee> filtered = cityName == null
                    ? employees
                    : employees.stream().filter(emp -> emp.city().equals(cityName)).toList();
            employeeGrid.setItems(filtered);
        });

        add(new H3("Demo chiamate asincrone (@Async + CompletableFuture + ui.access)"), combos, status, employeeGrid);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        loadCountries();
    }

    private void loadCountries() {
        setStatus("Caricamento paesi...");
        service.getCountriesJson()
                .thenAccept(json -> {
                    List<Country> countries = parse(json, COUNTRIES);
                    access(() -> {
                        countryCombo.setItems(countries);
                        setStatus("Seleziona un paese per caricare città e dipendenti.");
                    });
                })
                .exceptionally(error -> {
                    access(() -> fail("Errore nel caricamento dei paesi", error));
                    return null;
                });
    }

    private void loadCities(String countryCode) {
        cityCombo.setEnabled(false);
        setStatus("Caricamento città...");
        service.getCitiesJson(countryCode)
                .thenAccept(json -> {
                    List<City> cities = parse(json, CITIES);
                    access(() -> {
                        cityCombo.setItems(cities);
                        cityCombo.setEnabled(true);
                    });
                })
                .exceptionally(error -> {
                    access(() -> fail("Errore nel caricamento delle città", error));
                    return null;
                });
    }

    private void loadEmployees(String countryCode) {
        setStatus("Caricamento dipendenti...");
        service.getEmployeesJson(countryCode)
                .thenAccept(json -> {
                    List<Employee> loaded = parse(json, EMPLOYEES);
                    access(() -> {
                        employees = loaded;
                        employeeGrid.setItems(employees);
                        setStatus("Caricati " + employees.size() + " dipendenti. Filtra per città dalla combo.");
                    });
                })
                .exceptionally(error -> {
                    access(() -> fail("Errore nel caricamento dei dipendenti", error));
                    return null;
                });
    }

    private <T> List<T> parse(String json, TypeReference<List<T>> type) {
        try {
            return mapper.readValue(json, type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("JSON non valido ricevuto dal servizio", e);
        }
    }

    private void access(Runnable action) {
        getUI().ifPresent(ui -> ui.access(action::run));
    }

    private void setStatus(String text) {
        access(() -> status.setText(text));
    }

    private void fail(String message, Throwable error) {
        status.setText(message);
        Notification notification = Notification.show(message, 5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
        LOG.error(message, error);
    }
}
