package com.qamadeeasy.tests.dataproviders;

import com.qamadeeasy.constants.FrameworkConstants;
import com.qamadeeasy.data.ExcelReader;
import com.qamadeeasy.data.JsonDataReader;
import org.testng.annotations.DataProvider;

import java.util.List;
import java.util.Map;

/** All DataProviders in one place. Each one reads a test data file and returns rows. */
public final class TestDataProviders {

    // #region excel
    @DataProvider(name = "loginExcel")
    public static Object[][] loginRowsFromExcel() {
        List<Map<String, String>> rows = ExcelReader.readSheet(FrameworkConstants.LOGIN_EXCEL, "login");
        return rows.stream().map(row -> new Object[]{row}).toArray(Object[][]::new);
    }
    // #endregion

    // #region json
    @DataProvider(name = "searchJson")
    public static Object[][] searchCases() {
        return JsonDataReader.searchCases().stream().map(c -> new Object[]{c}).toArray(Object[][]::new);
    }
    // #endregion

    @DataProvider(name = "coupons")
    public static Object[][] coupons() {
        // code, product id, quantity, expected discount rule
        return new Object[][]{
                {"QA10", 12, 2, "10%"},
                {"WELCOME100", 12, 1, "100"},
                {"FLAT500", 7, 1, "500"},
        };
    }
}
