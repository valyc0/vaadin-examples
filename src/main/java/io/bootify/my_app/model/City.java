package io.bootify.my_app.model;

public record City(long id, String name, String countryCode) {
    @Override
    public String toString() {
        return name;
    }
}
