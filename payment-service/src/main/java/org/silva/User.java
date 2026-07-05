package org.silva;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public class User {
    String name;

    public User(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
