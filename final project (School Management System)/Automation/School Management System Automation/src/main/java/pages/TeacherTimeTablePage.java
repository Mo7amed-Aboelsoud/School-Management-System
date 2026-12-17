package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Scenario S07. Written by: Ahmed Salama
public class TeacherTimeTablePage extends BasePage {

    public TeacherTimeTablePage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "search-class") WebElement classSelect;
    @FindBy(id = "search-section") WebElement sectionSelect;
    @FindBy(id = "findTimeTableBtn") WebElement findButton;
    @FindBy(id = "timeTableClassSection") WebElement classSectionHeading;
    @FindBy(id = "__day__") WebElement dayLabel;

    public void findTimeTable(String classValue, String section){
        selectFlexible(classSelect, classValue);
        selectFlexible(sectionSelect, section);   // the Section options have no value, so the text is used
        click(findButton);
    }

    public void waitForHeading(String text){
        waitForTextInElement(classSectionHeading, text);
    }

    public String getHeadingText(){
        return classSectionHeading.getText();
    }

    public String getDayText(){
        wait.until(d -> !dayLabel.getText().trim().isEmpty());
        return dayLabel.getText().trim();
    }

    // All the period times (07:00, 08:00 ...) shown for the day, without repeats
    public Set<String> getPeriodTimes(){
        Matcher m = Pattern.compile("\\b\\d{2}:\\d{2}\\b").matcher(getPageText());
        Set<String> times = new TreeSet<>();
        while (m.find()) {
            times.add(m.group());
        }
        return times;
    }
}
