package creational.builder;

import java.util.Objects;

public class User {
    final String firstName; // Required - But CAN'T have a default
    private final String lastName; // Required - But CAN'T have a default
    private String address; // Optional
    private boolean isDisabled = true; // Required - But CAN have a default

    private User(Builder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.address = builder.address;
        this.isDisabled = builder.isDisabled;
    }

    static class Builder {
        private String firstName;
        private String lastName;
        private String address;
        private boolean isDisabled;

        Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        Builder address(String address) {
            this.address = address;
            return this;
        }

        Builder isDisabled(boolean isDisabled) {
            this.isDisabled = isDisabled;
            return this;
        }

        User build() {
            if (Objects.isNull(firstName) || Objects.isNull(lastName)) {
                throw new IllegalArgumentException("Null firstName or lastName not allowed");
            }
            return new User(this);
        }
    }
}
