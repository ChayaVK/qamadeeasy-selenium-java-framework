package com.qamadeeasy.models;

/** A shipping address for checkout. */
public record Address(String fullName, String line1, String city, String pincode, String phone) {

    public static Address sample() {
        return new Address("Asha Rao", "Lake View Street 4", "Mysuru", "570001", "9000000002");
    }
}
