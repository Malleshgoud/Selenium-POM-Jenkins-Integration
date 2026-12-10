package tests;

import listeners.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;
import testdata.TestDataProvider;
import utils.ConfigReader;
import utils.DriverFactory;
import utils.Log;
import utils.ReportManager;

public class CartTest extends BaseTest{

   @Test(dataProvider = "loginData", dataProviderClass = TestDataProvider.class, retryAnalyzer = RetryAnalyzer.class)

    public void verifyEndToEndPurchase(String username, String password) throws InterruptedException {

        LoginPage loginPage = new LoginPage(DriverFactory.getDriver());
        ProductsPage productsPage = new ProductsPage(DriverFactory.getDriver());
        CartPage cartPage = new CartPage(DriverFactory.getDriver());

        ReportManager.info("Starting end-to-end purchase test");
       //String username = ConfigReader.getProperty("username");
       // String password = ConfigReader.getProperty("password");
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
    }



}