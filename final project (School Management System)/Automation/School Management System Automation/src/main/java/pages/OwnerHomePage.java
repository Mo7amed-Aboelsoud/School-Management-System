package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Shared page, used by S04, S05, S08, S10. Written by: Menna
public class OwnerHomePage extends BasePage {

    public OwnerHomePage(WebDriver driver){
        super(driver);
    }

    @FindBy(linkText = "See Students List") WebElement studentsListButton;
    @FindBy(linkText = "See Teachers List") WebElement teachersListButton;
    @FindBy(linkText = "Logout") WebElement logoutLink;

    public boolean isLoaded(){
        waitForUrlContains("owner_panel/index.php");
        return studentsListButton.isDisplayed() && teachersListButton.isDisplayed();
    }

    public void openNotices(){
        List<By> locators = List.of(
                By.linkText("Notice"),
                By.linkText("Notices"),
                By.partialLinkText("Notice"),
                By.cssSelector("a[href*='notices.php']")
        );

        WebElement noticeLink = wait.until(d -> {
            for (By locator : locators) {
                List<WebElement> found = d.findElements(locator);
                for (WebElement el : found) {
                    if (el.isDisplayed()) {
                        return el;
                    }
                }
            }
            return null;
        });

        click(noticeLink);
        waitForUrlContains("notices.php");
    }

    public void openStudentsList(){
        click(studentsListButton);
        waitForUrlContains("student-list.php");
    }

    public void openTeachersList(){
        click(teachersListButton);
        waitForUrlContains("teacher-list.php");
    }

    // The cards show "Total Teachers: 1" and "Total Students: 1"
    public int getTotalTeachers(){ return readTotal("Total Teachers:"); }
    public int getTotalStudents(){ return readTotal("Total Students:"); }

    private int readTotal(String label){
        wait.until(d -> getPageText().contains(label));
        Matcher m = Pattern.compile(Pattern.quote(label) + "\\s*(\\d+)").matcher(getPageText());
        if (!m.find()) {
            throw new IllegalStateException("Could not read the number after '" + label + "'");
        }
        return Integer.parseInt(m.group(1));
    }

    public void logout(){
        click(logoutLink);
        waitForUrlContains("login.php");
    }
}