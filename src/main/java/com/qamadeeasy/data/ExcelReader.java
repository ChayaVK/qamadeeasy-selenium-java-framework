package com.qamadeeasy.data;

import com.qamadeeasy.exceptions.FrameworkException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads an Excel sheet into a list of rows; each row is a map of column title -> cell text. */
public final class ExcelReader {

    private ExcelReader() {
    }

    // #region read
    public static List<Map<String, String>> readSheet(String resource, String sheetName) {
        try (InputStream in = ExcelReader.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) throw new FrameworkException("Excel file not found: " + resource);
            try (Workbook workbook = WorkbookFactory.create(in)) {
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) throw new FrameworkException("No sheet '" + sheetName + "' in " + resource);

                DataFormatter formatter = new DataFormatter();          // reads every cell as the text you see in Excel
                Row header = sheet.getRow(0);
                List<Map<String, String>> rows = new ArrayList<>();
                for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                    Row row = sheet.getRow(r);
                    if (row == null) continue;                          // skip empty lines
                    Map<String, String> values = new LinkedHashMap<>();
                    for (int c = 0; c < header.getLastCellNum(); c++) {
                        values.put(formatter.formatCellValue(header.getCell(c)),
                                formatter.formatCellValue(row.getCell(c)));
                    }
                    rows.add(values);
                }
                return rows;
            }
        } catch (IOException e) {
            throw new FrameworkException("Could not read " + resource, e);
        }
    }
    // #endregion
}
