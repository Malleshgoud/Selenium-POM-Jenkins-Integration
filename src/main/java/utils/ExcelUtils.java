package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtils {

    private static final String TEST_DATA_PATH =
            "testData/TestData.xlsx";

    public static Object[][] getTestData(
            String sheetName) {

        List<Object[]> dataList =
                new ArrayList<>();

        InputStream inputStream =
                ExcelUtils.class
                        .getClassLoader()
                        .getResourceAsStream(
                                TEST_DATA_PATH);

        if (inputStream == null) {

            throw new RuntimeException(
                    "Excel file not found in classpath: "
                            + TEST_DATA_PATH
            );
        }

        try (InputStream fis = inputStream;
             Workbook workbook =
                     new XSSFWorkbook(fis)) {

            Sheet sheet =
                    workbook.getSheet(sheetName);

            if (sheet == null) {

                throw new IllegalArgumentException(
                        "Excel sheet not found: "
                                + sheetName
                );
            }

            int lastRow =
                    sheet.getLastRowNum();

            Row headerRow =
                    sheet.getRow(0);

            if (headerRow == null) {

                throw new IllegalStateException(
                        "Excel header row is missing: "
                                + sheetName
                );
            }

            int columnCount =
                    headerRow.getLastCellNum();

            if (columnCount <= 0) {

                throw new IllegalStateException(
                        "No columns found in: "
                                + sheetName
                );
            }

            DataFormatter formatter =
                    new DataFormatter();

            System.out.println(
                    "Sheet Name : " + sheetName
            );

            System.out.println(
                    "Last Row : " + lastRow
            );

            for (int i = 1;
                 i <= lastRow;
                 i++) {

                Row row =
                        sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                Cell firstCell =
                        row.getCell(0);

                if (firstCell == null
                        || formatter.formatCellValue(firstCell)
                        .trim().isEmpty()) {

                    continue;
                }

                Object[] rowData =
                        new Object[columnCount];

                for (int j = 0;
                     j < columnCount;
                     j++) {

                    Cell cell =
                            row.getCell(j);

                    rowData[j] =
                            cell == null
                                    ? ""
                                    : formatter
                                    .formatCellValue(cell)
                                    .trim();
                }

                dataList.add(rowData);

                System.out.println(
                        "Reading Row : " + i
                );
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read Excel file: "
                            + TEST_DATA_PATH,
                    e
            );
        }

        Object[][] data =
                dataList.toArray(new Object[0][]);

        System.out.println(
                "Rows Count : " + data.length
        );

        Log.getLogger().info(
                "Loaded "
                        + data.length
                        + " rows from "
                        + sheetName
        );

        return data;
    }
}