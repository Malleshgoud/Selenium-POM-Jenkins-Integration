package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.Log;
import utils.ReportManager;
import utils.ScreenshotUtils;

public class CartPage extends BasePage{


    public CartPage(WebDriver driver) {
        super(driver);
        //this.driver = driver;
    }

    private By cartItem =
            By.className("inventory_item_name");
    private By checkoutButton =
            By.id("checkout");

    public boolean verifyProductInCart() {
        ReportManager.pass("Verifying if product is present in cart");

        waitUtils.waitForElementVisible(cartItem);

        String productName =
                driver.findElement(cartItem)
                        .getText();

        boolean status =
                productName.equals("Sauce Labs Backpack");

        if(status) {

            ReportManager.pass(
                    "Product is present in cart : "
                            + productName);
        }
        else {

            ReportManager.fail(
                    "Product is not present in cart");
        }

        return status;
    }

    public void clickCheckout() {

        ReportManager.info(
                "Attempting to click checkout button");

        waitUtils.waitForElementClickable(
                checkoutButton);

        try {

            driver.findElement(checkoutButton)
                    .click();

            Log.getLogger().info(
                    "Normal click used");

        } catch (Exception e) {

            Log.getLogger().warn(
                    "Normal click failed. Using JS click.");

            javaScriptUtils.clickUsingJS(
                    driver.findElement(
                            checkoutButton));
        }

        ScreenshotUtils
                .captureAndAttachScreenshot(
                        driver,
                        "CheckoutClick",
                        "Checkout button clicked");

        ReportManager.pass(
                "Checkout button clicked");
    }
}