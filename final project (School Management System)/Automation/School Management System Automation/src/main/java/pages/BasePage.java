package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Shared base page. Written by: Mohamed Aboelsoud (team lead)
// Lessons built in (from the first version of the project):
//  - selectFlexible: a <select> whose options have NO value attribute (like the Section list) is selected by visible text
//  - every read waits for the final text, never for a temporary one
//  - the site address can be changed without editing code:  mvn test -DbaseUrl=http://localhost/school-management-system
public class BasePage {
    public static final String BASE_URL = System.getProperty("baseUrl", "https://school-management-system.xo.je");

    private static final String UP = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOW = "abcdefghijklmnopqrstuvwxyz";
    private static final String MODAL = "//div[contains(@class,'modal') and contains(@class,'show')]";

    // anything that looks like a delete icon/button (trash icon, delete link, onclick="delete...")
    private static final String DELETE_ICON = "*[contains(@class,'trash') or contains(@class,'delete') "
            + "or contains(@class,'remove') or contains(@onclick,'elete') or contains(@onclick,'emove') "
            + "or contains(@href,'elete') or contains(@title,'elete') or contains(@src,'trash') or contains(@src,'elete')]";

    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver){
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    // ---------- basic actions ----------
    public void click(WebElement element){
        wait.until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    public void type(WebElement element, String text){
        wait.until(ExpectedConditions.visibilityOf(element));
        element.clear();
        element.sendKeys(text);
    }

    public void jsClick(WebElement element){
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public String getText(WebElement element){
        wait.until(ExpectedConditions.visibilityOf(element));
        return element.getText();
    }

    // ---------- dropdowns ----------
    public void selectByValue(WebElement element, String value){
        wait.until(ExpectedConditions.visibilityOf(element));
        new Select(element).selectByValue(value);
    }

    public void selectByText(WebElement element, String text){
        wait.until(ExpectedConditions.visibilityOf(element));
        new Select(element).selectByVisibleText(text);
    }

    // Waits for the option to exist (some lists are filled after another list changes), then selects it
    // by value, or by visible text when the options have no value attribute.
    public void selectFlexible(WebElement element, String valueOrText){
        wait.until(ExpectedConditions.visibilityOf(element));
        wait.until(d -> new Select(element).getOptions().stream()
                .anyMatch(o -> valueOrText.equals(o.getAttribute("value")) || valueOrText.equals(o.getText().trim())));
        Select select = new Select(element);
        try {
            select.selectByValue(valueOrText);
        } catch (NoSuchElementException e) {
            select.selectByVisibleText(valueOrText);
        }
    }

    // Selects the first option whose text contains "prefer" (ignoring case); otherwise the first real option.
    public String selectPreferring(WebElement element, String prefer){
        List<String> options = getOptionTexts(element);
        String choice = options.stream().filter(o -> o.toLowerCase().contains(prefer.toLowerCase()))
                .findFirst().orElse(options.get(0));
        new Select(element).selectByVisibleText(choice);
        return choice;
    }

    // Texts of the real options (the "--select--" placeholder is not included)
    public List<String> getOptionTexts(WebElement element){
        wait.until(ExpectedConditions.visibilityOf(element));
        wait.until(d -> new Select(element).getOptions().stream().anyMatch(o -> isRealOption(o.getText())));
        return new Select(element).getOptions().stream().map(o -> o.getText().trim())
                .filter(this::isRealOption).collect(Collectors.toList());
    }

    private boolean isRealOption(String text){
        String t = text.trim();
        return !t.isEmpty() && !t.startsWith("--") && !t.toLowerCase().startsWith("open this select");
    }

    // ---------- finding things ----------
    public List<WebElement> visibleElements(By by){
        return driver.findElements(by).stream().filter(WebElement::isDisplayed).collect(Collectors.toList());
    }

    public WebElement firstVisible(By by){
        wait.until(d -> !visibleElements(by).isEmpty());
        return visibleElements(by).get(0);
    }

    public List<WebElement> visibleSelects(){
        wait.until(d -> !visibleElements(By.tagName("select")).isEmpty());
        return visibleElements(By.tagName("select"));
    }

    // A button or link by its text, ignoring upper/lower case (the site shows some texts in capitals)
    public By buttonLike(String text, boolean exact){
        String t = text.toUpperCase();
        String txt = "translate(normalize-space(.),'" + LOW + "','" + UP + "')";
        String cond = exact ? txt + "='" + t + "'" : "contains(" + txt + ",'" + t + "')";
        return By.xpath("//*[self::button or self::a][" + cond + "] | //input[@type='submit' and contains(translate(@value,'"
                + LOW + "','" + UP + "'),'" + t + "')]");
    }

    public By modalButton(String text){
        String t = text.toUpperCase();
        return By.xpath(MODAL + "//button[contains(translate(normalize-space(.),'" + LOW + "','" + UP + "'),'" + t + "')]");
    }

    public void clickVisible(By by) {
        WebElement el = firstVisible(by);
        wait.until(ExpectedConditions.elementToBeClickable(el));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    public By modalInputs(){
        return By.xpath(MODAL + "//input[not(@type='hidden') and not(@type='file') and not(@type='checkbox') and not(@type='radio')]");
    }

    public By modalTextareas(){ return By.xpath(MODAL + "//textarea"); }
    public By modalSelects(){ return By.xpath(MODAL + "//select"); }
    public By modalFiles(){ return By.xpath(MODAL + "//input[@type='file']"); }

    // ---------- page text ----------
    public String getPageText(){
        return driver.findElement(By.tagName("body")).getText();
    }

    public boolean isTextShown(String text, int seconds){
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> getPageText().contains(text));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isTextGone(String text, int seconds){
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> !getPageText().contains(text));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    // Text that exists in the page even if it is hidden (for example inside a closed accordion)
    public boolean isTextInPage(String text, int seconds){
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> !textNodes(text).isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isTextOutOfPage(String text, int seconds){
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> textNodes(text).isEmpty());
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private List<WebElement> textNodes(String text){
        return driver.findElements(By.xpath("//*[contains(normalize-space(text()),'" + text + "')]"));
    }

    // ---------- navigation ----------
    public void waitForUrlContains(String part){
        wait.until(ExpectedConditions.urlContains(part));
    }

    public boolean isUrlContaining(String part, int seconds){
        try {
            new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(ExpectedConditions.urlContains(part));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public void openPath(String path){
        driver.get(BASE_URL + path);
    }

    public void waitForTextInElement(WebElement element, String text){
        wait.until(ExpectedConditions.textToBePresentInElement(element, text));
    }

    // Admin and Teacher panels share the same left sidebar, e.g. openFromSidebar("student.php")
    public void openFromSidebar(String pageName){
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector(".sidebar a[href='" + pageName + "']")));
        link.click();
        waitForUrlContains(pageName);
    }

    // Admin and Teacher panels: the Logout button opens a confirmation modal.
    public void logoutFromSidebarModal(){
        click(driver.findElement(By.cssSelector(".sidebar a.logout")));
        WebElement confirm = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("#logout-modal .btn-danger")));
        confirm.click();
        waitForUrlContains("login.php");
    }

    // ---------- delete ----------
    // Finds the card/row that contains the text and presses its delete icon (the text must be unique, e.g. AutoTest_...)
    public void deleteItemContaining(String text){
        By icon = By.xpath("(//*[contains(normalize-space(text()),'" + text + "')]/ancestor::*[.//" + DELETE_ICON
                + "][1]//" + DELETE_ICON + ")[1]");
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(icon));
        jsClick(element);
        confirmIfAsked();
    }

    // The site may ask "are you sure?" with a browser alert or a modal. Accept it if it appears, do nothing if not.
    public void confirmIfAsked(){
        long end = System.currentTimeMillis() + 3000;
        while (System.currentTimeMillis() < end){
            try {
                driver.switchTo().alert().accept();
                return;
            } catch (NoAlertPresentException ignored) { }
            List<WebElement> buttons = new ArrayList<>(driver.findElements(
                    By.cssSelector(".swal2-confirm, .modal.show .btn-danger")));
            for (WebElement b : buttons){
                if (b.isDisplayed()){
                    b.click();
                    return;
                }
            }
            pause(200);
        }
    }

    public void pause(long millis){
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
