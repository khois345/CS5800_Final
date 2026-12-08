package org.example.matchinquiryservice.inquiry;

import java.util.Optional;

/**
 * Pattern: Builder.
 * Why: an inquiry has required fields (breed, buyer name, email) and optional ones (phone, message);
 * callers set only what they know, then call build().
 */
public class Inquiry {
    private final int id;
    private final String breed;
    private final String buyerName;
    private final String email;
    private final String contactMethod;
    private final String phone;
    private final String message;

    private Inquiry(int id, String breed, String buyerName, String email, String contactMethod, String phone,
                    String message) {
        this.id = id;
        this.breed = breed;
        this.buyerName = buyerName;
        this.email = email;
        this.contactMethod = contactMethod;
        this.phone = phone;
        this.message = message;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** A copy with the id the store gave it. */
    Inquiry withId(int newId) {
        return new Inquiry(newId, breed, buyerName, email, contactMethod, phone, message);
    }

    public int getId() {
        return id;
    }

    public String getBreed() {
        return breed;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getEmail() {
        return email;
    }

    public String getContactMethod() {
        return contactMethod;
    }

    public Optional<String> getPhone() {
        return Optional.ofNullable(phone);
    }

    public Optional<String> getMessage() {
        return Optional.ofNullable(message);
    }

    public static class Builder {
        private String breed;
        private String buyerName;
        private String email;
        private String contactMethod = "email";
        private String phone;
        private String message;

        public Builder breed(String breed) {
            this.breed = breed;
            return this;
        }

        public Builder buyerName(String buyerName) {
            this.buyerName = buyerName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder contactMethod(String contactMethod) {
            if (contactMethod != null) {
                this.contactMethod = contactMethod;
            }
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Inquiry build() {
            return new Inquiry(0, breed, buyerName, email, contactMethod, phone, message);
        }
    }
}
