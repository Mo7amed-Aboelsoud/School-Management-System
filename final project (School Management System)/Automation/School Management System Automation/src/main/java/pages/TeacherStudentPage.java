package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

// Scenario S05. Written by: Ahmed Abdelaziz
// Tabs: Add Students | Show Students | Feedback. This scenario only reads (Show Students).
public class TeacherStudentPage extends BasePage {

    public TeacherStudentPage(WebDriver driver){
        super(driver);
    }

    private final By showStudentsTab = By.xpath("//*[self::button or self::a or self::li][normalize-space()='Show Students']");

    public void openShowStudentsTab(){
        clickVisible(showStudentsTab);
    }

    // The first two visible dropdowns of the tab are Class and Section
    public void findStudents(String classValue, String section){
        List<WebElement> selects = visibleSelects();
        selectFlexible(selects.get(0), classValue);
        selectFlexible(selects.get(1), section);
        clickVisible(buttonLike("Find", false));
    }

    public boolean isStudentListed(String text){
        return isTextShown(text, 10);
    }
}
