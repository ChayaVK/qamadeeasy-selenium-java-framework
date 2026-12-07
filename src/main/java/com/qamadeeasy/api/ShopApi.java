package com.qamadeeasy.api;

import com.qamadeeasy.config.ConfigReader;
import com.qamadeeasy.models.User;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

/**
 * Talks to the shop's REST API. UI tests use it to set up data fast
 * (reset, create users, fill carts) and to check things the UI can't show.
 */
public final class ShopApi {

    private ShopApi() {
    }

    // #region spec
    private static RequestSpecification request() {
        return RestAssured.given()
                .baseUri(ConfigReader.get("apiUrl"))
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
    }

    private static RequestSpecification asUser(String token) {
        return request().header("Authorization", "Bearer " + token);
    }
    // #endregion

    // #region calls
    public static void resetData() {
        request().post("/reset").then().statusCode(200);
    }

    public static void register(User user) {
        request().body(Map.of("name", user.name(), "email", user.email(),
                        "password", user.password(), "phone", "9876543210"))
                .post("/auth/register").then().statusCode(201);
    }

    /** Logs in and returns the token. The same value works as the browser's qms_session cookie. */
    public static String login(String email, String password) {
        return request().body(Map.of("email", email, "password", password))
                .post("/auth/login").then().statusCode(200)
                .extract().path("token");
    }

    public static void addToCart(String token, int productId, int qty) {
        asUser(token).body(Map.of("productId", productId, "qty", qty))
                .post("/cart/items").then().statusCode(201);
    }

    public static void emptyCart(String token) {
        asUser(token).delete("/cart").then().statusCode(200);
    }

    public static int cartItemCount(String token) {
        return asUser(token).get("/cart").then().statusCode(200).extract().path("items.size()");
    }

    public static Response invoice(String token, String orderId) {
        return asUser(token).accept("application/pdf").get("/orders/" + orderId + "/invoice");
    }
    // #endregion
}
