package com.qamadeeasy.models;

/** A shop user, read from users.json or created through the API. */
public record User(String name, String email, String password, String role) {

    @Override
    public String toString() {
        return name + " <" + email + ">";      // never print passwords in logs or reports
    }
}
