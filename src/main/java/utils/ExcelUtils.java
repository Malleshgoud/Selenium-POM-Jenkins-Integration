package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ExcelUtils {

    private static final String TEST_DATA_PATH =
            "src/test/resources/testdata/TestData.xlsx";

    public static Object[][] getTestData(
            String sheetName) {

        List<Object[]> dataList =
                new ArrayList<>();

        try (FileInputStream fis =
                     new FileInputStream(
                             TEST_DATA_PATH);

             Workbook workbook =
                     new XSSFWorkbook(fis)) {

            Sheet sheet =
                    workbook.getSheet(sheetName);

            int lastRow =
                    sheet.getLastRowNum();

            int columnCount =
                    sheet.getRow(0)
                            .getPhysicalNumberOfCells();

            System.out.println(
                    "Sheet Name : "
                            + sheetName);

            System.out.println(
                    "Last Row : "
                            + lastRow);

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
                        || firstCell
                        .toString()
                        .trim()
                        .isEmpty()) {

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
                                    : cell.toString().trim();
                }

                dataList.add(rowData);

                System.out.println(
                        "Reading Row : "
                                + i);
            }

        } catch (IOException e) {

            throw new RuntimeException(
                    "Unable to read Excel file",
                    e);
        }

        Object[][] data =
                new Object[dataList.size()][];

        for (int i = 0;
             i < dataList.size();
             i++) {

            data[i] =
                    dataList.get(i);
        }

        System.out.println(
                "Rows Count : "
                        + data.length);

        Log.getLogger().info(
                "Loaded "
                        + data.length
                        + " rows from "
                        + sheetName);
        return data;
    }
}