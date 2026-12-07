package com.qamadeeasy.tests.demo;

import com.qamadeeasy.pages.ProductPage;
import com.qamadeeasy.tests.base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Fails on purpose, to see how failures look in the reports. Not part of smoke or regression. */
public class ReportDemoTests extends BaseTest {

    // #region demo
    @Test(groups = "demo", description = "Deliberately wrong price, to show a failure in the reports")
    public void wrongPriceOnPurpose() {
        ProductPage product = new ProductPage().open(1);
        Assert.assertEquals(product.price(), 19999, "Price of " + product.name());
    }
    // #endregion
}
