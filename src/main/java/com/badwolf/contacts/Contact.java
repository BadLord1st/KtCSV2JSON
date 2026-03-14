package com.badwolf.contacts;

public record Contact(long id, String name, String phone) {
    public String phoneOrEmpty() {
        return phone == null ? "" : phone;
    }
}
