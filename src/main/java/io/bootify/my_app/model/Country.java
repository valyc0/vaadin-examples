package io.bootify.my_app.model;

public record Country(String code, String name) {
    @Override
    public String toString() {
        return name;
    }
}
