package com.qa.orangehrm.pages;

import com.qa.orangehrm.config.ConfigReader;
import com.qa.orangehrm.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Base class for every Page Object. Holds the shared WebDriver instance and
 * a WaitUtils helper so individual page classes only contain locators and
 * page-specific actions (Page Object Model — see README "Framework Design").
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WaitUtils waitUtils;

    // The top navigation menu is part of the shared application header and is
    // present on every authenticated page, so its locators and navigation
    // actions live here rather than being duplicated in each page class.
    private final By pimMenuItem = By.xpath("//span[text()='PIM']");
    private final By leaveMenuItem = By.xpath("//span[text()='Leave']");
    private final By formLoader = By.cssSelector(".oxd-form-loader");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver, ConfigReader.getInt("explicit.wait.seconds"));
    }

    public PimEmployeeListPage goToPimEmployeeList() {
        click(pimMenuItem);
        return new PimEmployeeListPage(driver);
    }

    public LeaveMenuPage goToLeave() {
        click(leaveMenuItem);
        return new LeaveMenuPage(driver);
    }

    protected void click(By locator) {
        WebDriverWait clickWait = new WebDriverWait(
                driver,
                Duration.ofSeconds(ConfigReader.getInt("explicit.wait.seconds"))
        );
        clickWait.ignoring(StaleElementReferenceException.class)
                .ignoring(ElementClickInterceptedException.class);

        clickWait.until(ExpectedConditions.invisibilityOfElementLocated(formLoader));
        clickWait.until(currentDriver -> {
            currentDriver.findElement(locator).click();
            return true;
        });
    }

    protected void type(By locator, String text) {
        WebElement field = waitUtils.waitForVisible(locator);
        field.clear();
        field.sendKeys(text);
    }

    protected String getText(By locator) {
        return waitUtils.waitForVisible(locator).getText();
    }

    protected boolean isDisplayed(By locator) {
        try {
            return waitUtils.waitForVisible(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * OrangeHRM's dropdowns are custom Vue components, not native &lt;select&gt; elements,
     * so a plain Selenium Select cannot be used. This clicks the dropdown to open it,
     * then clicks the matching option from the rendered list.
     */
    protected void selectCustomDropdownOption(By dropdownLocator, By optionsLocator, String visibleText) {
        click(dropdownLocator);
        for (WebElement option : driver.findElements(optionsLocator)) {
            if (option.getText().trim().equalsIgnoreCase(visibleText.trim())) {
                option.click();
                return;
            }
        }
        throw new NoSuchDropdownOptionException(visibleText);
    }

    public static class NoSuchDropdownOptionException extends RuntimeException {
        public NoSuchDropdownOptionException(String optionText) {
            super("Dropdown option not found: " + optionText);
        }
    }
}
