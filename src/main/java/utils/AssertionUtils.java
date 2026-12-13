package utils;

import org.testng.asserts.SoftAssert;

public class AssertionUtils {

    private static final ThreadLocal<SoftAssert>
            softAssert =
            ThreadLocal.withInitial(
                    SoftAssert::new);

    public static SoftAssert getSoftAssert() {

        return softAssert.get();
    }

    public static void assertAll() {

        softAssert.get()
                .assertAll();

        softAssert.remove();
    }
}