package com.qamadeeasy.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.qamadeeasy.constants.FrameworkConstants;
import com.qamadeeasy.exceptions.FrameworkException;
import com.qamadeeasy.models.SearchCase;
import com.qamadeeasy.models.User;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

/** Reads JSON test data from src/test/resources/testdata into Java objects. */
public final class JsonDataReader {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JsonDataReader() {
    }

    // #region users
    public static User user(String key) {
        Map<String, User> users = read(FrameworkConstants.USERS_JSON, new TypeReference<>() { });
        User user = users.get(key);
        if (user == null) {
            throw new FrameworkException("No user '" + key + "' in " + FrameworkConstants.USERS_JSON
                    + ". Known users: " + users.keySet());
        }
        // a production password should come from a secret: e.g. ADMIN_PASSWORD overrides "admin"
        String secret = System.getenv(key.toUpperCase() + "_PASSWORD");
        return secret == null || secret.isBlank() ? user
                : new User(user.name(), user.email(), secret, user.role());
    }
    // #endregion

    public static List<SearchCase> searchCases() {
        return read(FrameworkConstants.SEARCH_JSON, new TypeReference<>() { });
    }

    private static <T> T read(String resource, TypeReference<T> type) {
        try (InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new FrameworkException("Test data file not found: " + resource);
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + resource + ": " + e.getMessage(), e);
        }
    }
}
