package com.qamadeeasy.driver;

import com.qamadeeasy.exceptions.FrameworkException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Waits until Selenium Grid says it is ready, so the first tests don't fail while browsers are still starting. */
final class GridStatus {

    private static final Logger LOG = LogManager.getLogger(GridStatus.class);
    private static volatile boolean ready = false;

    private GridStatus() {
    }

    static synchronized void waitUntilReady(String gridUrl) {
        if (ready) return;
        HttpClient http = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(URI.create(gridUrl + "/status"))
                .timeout(Duration.ofSeconds(5)).build();
        long deadline = System.currentTimeMillis() + Duration.ofMinutes(2).toMillis();
        while (System.currentTimeMillis() < deadline) {
            try {
                String body = http.send(request, HttpResponse.BodyHandlers.ofString()).body();
                if (body.replace(" ", "").contains("\"ready\":true")) {
                    LOG.info("Selenium Grid is ready at {}", gridUrl);
                    ready = true;
                    return;
                }
            } catch (Exception e) {
                // the hub isn't up yet: try again
            }
            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        throw new FrameworkException("Selenium Grid at " + gridUrl + " was not ready within 2 minutes");
    }
}
