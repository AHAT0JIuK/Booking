package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;

import java.time.Duration;
import java.util.List;

public class SearchStep {

    WebDriver driver;
    WebDriverWait wait;

    @Before
    public void setUp() {
        // объявляю настройки для тестового браузера
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--incognito");
        // объявляю тестовый браузер
        driver = new ChromeDriver(options);
        // неявное ожидание
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
    }

    @Given("открыта страница Booking.com")
    public void openPageBookingCom() {
        driver.get("https://www.booking.com/searchresults.en-gb.html");
        // жду загрузки страницы
        wait = new WebDriverWait(driver, Duration.ofSeconds(60));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//button[@type='submit']")));
    }

    @When("поиск {string}")
    public void searchSkylodgeAdventure(String hotel) {
        driver.findElement(By.xpath("//input[@name='ss']")).sendKeys(hotel);
        driver.findElement(By.xpath(String.format("//ul[@role='group']//*[contains(text(), '%s')]", hotel))).click();
        driver.findElement(By.xpath("//button[@type='submit']")).click();
    }

    @Then("{string} есть в выдаче поиска")
    public void skylodgeAdventureSuitesExistInSearchPage(String expectedResult) {
        // кликаю по всплывашке "Genius"
        driver.findElement(By.xpath("//button[@aria-label='Скрыть меню входа в аккаунт.']")).click();
        // поиск в тайтлах результатов поиска отеля
        List<WebElement> titles = driver.findElements(By.xpath("//div[@data-testid='title']"));
        boolean isHotelFound = false;
        for (WebElement title : titles) {
            if (title.getText().equals(expectedResult)) {
                isHotelFound = true;
                break;
            }
        }
        Assert.assertTrue(isHotelFound);
    }

    @And("отель {string} имеет рейтинг {string}")
    public void hotelHasRating(String hotel, String rating) {
        Assert.assertEquals(driver.findElement(By.xpath(String.format("//div[@data-testid='title' and contains(" +
                "text(), '%s')]//ancestor::div[@data-testid='property-card']" +
                "//descendant::div[@aria-hidden='true']", hotel))).getText(), rating);
    }

    @After
    public void tearDawn() {
        if (driver != null) {
            driver.quit();
        }
    }
}
