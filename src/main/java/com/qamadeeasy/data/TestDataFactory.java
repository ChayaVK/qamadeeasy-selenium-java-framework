package com.qamadeeasy.data;

import com.qamadeeasy.api.ShopApi;
import com.qamadeeasy.models.User;

import java.util.UUID;

/** Creates fresh, unique test data, so tests never fight over the same user or cart. */
public final class TestDataFactory {

    private TestDataFactory() {
    }

    // #region fresh
    public static User newCustomer() {
        String id = UUID.randomUUID().toString().substring(0, 8);
        User user = new User("Test " + id, "test." + id + "@example.com", "Test@" + id.toUpperCase() + "a1", "customer");
        ShopApi.register(user);                         // created through the API in a fraction of a second
        return user;
    }
    // #endregion
}
