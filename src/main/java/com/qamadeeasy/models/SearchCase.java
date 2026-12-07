package com.qamadeeasy.models;

/** One row of search-data.json: what to type, and how many results to expect. */
public record SearchCase(String term, int expectedCount, String mustContain) {
}
