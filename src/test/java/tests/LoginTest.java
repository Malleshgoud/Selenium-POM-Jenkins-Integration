package tests;

import listeners.RetryAnalyzer;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.*;

import pages.*;
import testdata.TestDataProvider;
import utils.*;

import java.io.FileNotFoundException;

public class LoginTest extends BaseTest{

    @Test(dataProvider = "loginData",
            dataProviderClass =
                    TestDataProvider.class, retryAnalyzer = RetryAnalyzer.class)

    public void verifyEndToEndPurchase(String username,String password) throws InterruptedException {

        LoginPage loginPage = new LoginPage(DriverFactory.getDriver());
        ProductsPage productsPage = new ProductsPage(DriverFactory.getDriver());
        CartPage cartPage = new CartPage(DriverFactory.getDriver());
        CheckoutPage checkoutPage = new CheckoutPage(DriverFactory.getDriver());
        CheckoutCompletePage checkoutCompletePage = new CheckoutCompletePage(DriverFactory.getDriver());
        LogoutPage logoutpage=new LogoutPage(DriverFactory.getDriver());

        ReportManager.info("Starting end-to-end purchase test");
       // String username = ConfigReader.getProperty("username");
        //String password = ConfigReader.getProperty("password");
        ReportManager.info("Login into Application");

        loginPage.login(
                username, password);
        Log.getLogger().info(
                "Entering username and password for login");
        System.out.println("Login is success and user is navigated to products page");

        Assert.assertTrue(
                productsPage.isProductsPageDisplayed());

        System.out.println("Products page is displayed");
        Thread.sleep(2000); // Added sleep to wait for the page to load completely
        ReportManager.info("Adding backpack to cart");
        Log.getLogger().info(
                "adding backpack to cart");
           productsPage.addBackpackToCart();
        Thread.sleep(2000); // Added sleep to wait for the page to load completely
        ReportManager.info("Navigating to shopping cart");
        System.out.println("Clicked on add to cart button - Backpack is added to cart");
        productsPage.clickShoppingCart();
        Thread.sleep(2000); // Added sleep to wait for the page to load completely
        System.out.println("Clicked on shopping cart Icon and navigated to cart details page");
        System.out.println("Verifying the product is added to cart");
        Assert.assertTrue(cartPage.verifyProductInCart());
        System.out.println("Product is added to cart successfully");
        ReportManager.info("Proceed to Checkout");
        Log.getLogger().info(
                "Clicking on checkout button to proceed to checkout information page");
        cartPage.clickCheckout();
        Thread.sleep(2000); // Added sleep to wait for the page to load completely

        System.out.println("Clicked on checkout button and navigated to checkout information page");
        checkoutPage.enterCheckoutInfo(
                "Mallesh",
                "Goud",
                "500005");
        Log.getLogger().info(
                "Entered checkout information and clicked continue button");
        System.out.println("Entered checkout information and clicked continue button");
        Thread.sleep(2000); // Added sleep to wait for the page to load completely
        ReportManager.info("Clicking on continue button to proceed to overview page");
        checkoutPage.clickContinue();
        System.out.println("Clicked on continue button and navigated to overview page");
        Thread.sleep(2000); // Added sleep to wait for the page to load completely
        ReportManager.info("Clicking on finish button to complete the order");
        checkoutCompletePage.clickFinish();
        Log.getLogger().info(
                "Clicked on finish button and navigated to checkout complete page");
        System.out.println("Clicked on finish button and navigated to checkout complete page");
        Assert.assertTrue(
                checkoutCompletePage.verifyOrderSuccess(),
                "Order was not completed successfully");
        System.out.println("Order is placed successfully and user is navigated to checkout complete page");
        ReportManager.info("Clicking on logout button to log out the user");
        logoutpage.logout();
        Log.getLogger().info(
                "Clicked on logout button and user is logged out successfully");
        System.out.println("Clicked on logout button and user is logged out successfully");
    }



}