package com.qamadeeasy.bdd.types;

import com.qamadeeasy.models.Address;
import io.cucumber.java.DataTableType;
import io.cucumber.java.ParameterType;

import java.util.Map;

/** Teaches Cucumber to turn text from feature files into our own Java types. */
public class DataTypes {

    // #region tabletype
    /** One row of a table with fullName, line1, city, pincode and phone columns becomes an Address. */
    @DataTableType
    public Address address(Map<String, String> row) {
        return new Address(row.get("fullName"), row.get("line1"), row.get("city"),
                row.get("pincode"), row.get("phone"));
    }
    // #endregion

    // #region paramtype
    /** {payment} matches "cash on delivery", "UPI" or "card" and gives the value the checkout page uses. */
    @ParameterType("cash on delivery|UPI|card")
    public String payment(String shown) {
        return switch (shown) {
            case "cash on delivery" -> "cod";
            case "UPI" -> "upi";
            default -> "card";
        };
    }
    // #endregion
}
