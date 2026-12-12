package testdataProvider;

import org.testng.annotations.DataProvider;
import utils.ExcelUtils;

public class TestDataProvider {

/** this method used for to fetch data through @Test NG Data provide
    @DataProvider(name = "loginData")
    public Object[][] loginData() {

        return new Object[][]{

                {"standard_user",
                        "secret_sauce"}

//                {"problem_user",
//                        "secret_sauce"},
//
//                {"performance_glitch_user",
//                        "secret_sauce"}
        };
    }
    */
//red data from excel sheet to pass respective test class
@DataProvider(name = "loginData")
public Object[][] loginData() {

    Object[][] data =
            ExcelUtils.getTestData("LoginData");

    System.out.println(
            "Rows Count : "
                    + data.length);

    return data;
}
}