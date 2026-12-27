package ru.practice.api.models;

import java.util.LinkedHashMap;
import java.util.Map;

public record AccountData(
        String name,
        String email,
        String password,
        String title,
        String birthDate,
        String birthMonth,
        String birthYear,
        String firstName,
        String lastName,
        String company,
        String address1,
        String address2,
        String country,
        String zipcode,
        String state,
        String city,
        String mobileNumber
) {
    public static final String DEFAULT_PASSWORD = "Passw0rd123";

    public static AccountData valid(String email) {
        return new AccountData(
                "Yaroslav", email, DEFAULT_PASSWORD, "Mr",
                "15", "5", "1990",
                "Yaroslav", "Tester", "QA",
                "TestStreet1", "Flat2", "India",
                "123456", "Moscow", "Moscow", "71234567890");
    }

    public Map<String, String> toFormParams() {
        Map<String, String> params = new LinkedHashMap<>();
        params.put("name", name);
        params.put("email", email);
        params.put("password", password);
        params.put("title", title);
        params.put("birth_date", birthDate);
        params.put("birth_month", birthMonth);
        params.put("birth_year", birthYear);
        params.put("firstname", firstName);
        params.put("lastname", lastName);
        params.put("company", company);
        params.put("address1", address1);
        params.put("address2", address2);
        params.put("country", country);
        params.put("zipcode", zipcode);
        params.put("state", state);
        params.put("city", city);
        params.put("mobile_number", mobileNumber);
        return params;
    }
}