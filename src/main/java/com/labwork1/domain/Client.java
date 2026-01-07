package com.labwork1.domain;

/**
 * Represents a bank client with personal information.
 * Clients can be created step-by-step: first name and last name are required,
 * address and passport number are optional.
 */
public class Client {
    private final String clientId;
    private final String firstName;
    private final String lastName;
    private String address;
    private String passportNumber;

    /**
     * Creates a new client with required information.
     *
     * @param firstName First name (required)
     * @param lastName Last name (required)
     * @param clientId Unique client identifier
     */
    public Client(String firstName, String lastName, String clientId) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.clientId = clientId;
    }

    /**
     * Gets the client's unique identifier.
     *
     * @return Client ID
     */
    public String getClientId() {
        return clientId;
    }

    /**
     * Gets the client's first name.
     *
     * @return First name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Gets the client's last name.
     *
     * @return Last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Gets the client's address.
     *
     * @return Address, or null if not set
     */
    public String getAddress() {
        return address;
    }

    /**
     * Gets the client's passport number.
     *
     * @return Passport number, or null if not set
     */
    public String getPassportNumber() {
        return passportNumber;
    }

    /**
     * Sets the client's address.
     * Used for step-by-step client creation.
     *
     * @param address Client address
     */
    public void setAddress(String address) {
        this.address = address;
    }

    /**
     * Sets the client's passport number.
     * Used for step-by-step client creation.
     *
     * @param passportNumber Passport number
     */
    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    /**
     * Checks if the client is suspicious.
     * A client is considered suspicious if address or passport number is missing.
     *
     * @return true if client is suspicious, false otherwise
     */
    public boolean isSuspicious() {
        return address == null || address.isEmpty() || passportNumber == null || passportNumber.isEmpty();
    }

    @Override
    public String toString() {
        return "Client{" +
                "id='" + clientId + '\'' +
                ", name='" + firstName + " " + lastName + '\'' +
                ", suspicious=" + isSuspicious() +
                '}';
    }
}

