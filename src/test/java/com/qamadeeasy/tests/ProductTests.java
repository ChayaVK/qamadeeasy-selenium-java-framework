package com.qamadeeasy.tests;

import com.qamadeeasy.models.SearchCase;
import com.qamadeeasy.pages.ProductPage;
import com.qamadeeasy.pages.ProductsPage;
import com.qamadeeasy.tests.base.BaseTest;
import com.qamadeeasy.tests.dataproviders.TestDataProviders;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProductTests extends BaseTest {

    // #region search
    @Test(groups = {"smoke", "regression"}, dataProvider = "searchJson", dataProviderClass = TestDataProviders.class,
            description = "Search returns the right products (search-data.json)")
    public void searchShowsMatchingProducts(SearchCase c) {
        List<String> cards = new ProductsPage().open().header().search(c.term()).cardTexts();

        Assert.assertEquals(cards.size(), c.expectedCount(), "Results for '" + c.term() + "'");
        cards.forEach(card -> Assert.assertTrue(card.contains(c.mustContain()),
                "A result without '" + c.mustContain() + "': " + card));
    }
    // #endregion

    // #region sort
    @Test(groups = "regression", description = "Sorting by price works in both directions")
    public void sortByPrice() {
        ProductsPage page = new ProductsPage().open();

        List<Integer> lowToHigh = page.sortBy("price-asc").prices();
        List<Integer> expectedUp = new ArrayList<>(lowToHigh);
        expectedUp.sort(Comparator.naturalOrder());
        Assert.assertEquals(lowToHigh, expectedUp, "price-asc order");

        List<Integer> highToLow = page.sortBy("price-desc").prices();
        List<Integer> expectedDown = new ArrayList<>(highToLow);
        expectedDown.sort(Comparator.reverseOrder());
        Assert.assertEquals(highToLow, expectedDown, "price-desc order");
    }
    // #endregion

    @Test(groups = "regression", description = "The Audio filter shows only Audio products")
    public void filterByCategory() {
        List<String> cards = new ProductsPage().open().filterByCategory("Audio").cardTexts();
        Assert.assertFalse(cards.isEmpty(), "No products shown");
        cards.forEach(card -> Assert.assertTrue(card.contains("Audio"), "Not an Audio product: " + card));
    }

    @Test(groups = "regression", description = "A product page shows its name, price and stock")
    public void productDetails() {
        ProductPage product = new ProductPage().open(1);
        Assert.assertEquals(product.name(), "Nova X1 Phone");
        Assert.assertEquals(product.price(), 24999);
        Assert.assertEquals(product.stockStatus(), "In stock");
    }
}
