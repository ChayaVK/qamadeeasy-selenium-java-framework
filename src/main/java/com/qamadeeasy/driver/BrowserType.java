package com.qamadeeasy.driver;

import com.qamadeeasy.exceptions.FrameworkException;

import java.util.Arrays;

/** The browsers the framework can start. */
public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String name) {
        try {
            return valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new FrameworkException("Unknown browser '" + name + "'. Use one of " + Arrays.toString(values()));
        }
    }
}
