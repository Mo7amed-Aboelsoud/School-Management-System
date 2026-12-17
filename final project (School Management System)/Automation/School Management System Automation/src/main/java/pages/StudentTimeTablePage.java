package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Scenario S07. Written by: Ahmed Salama
// The title (h2) shows the name of the displayed day, and the < > arrows move between days.
public class StudentTimeTablePage extends BasePage {

    public StudentTimeTablePage(WebDriver driver){
        super(driver);
    }

    @FindBy(css = ".timetable div h2") WebElement dayTitle;
    @FindBy(id = "prevDay") WebElement previousDayArrow;
    @FindBy(id = "nextDay") WebElement nextDayArrow;

    // Waits for a real day name. The page first shows a temporary title ("Today's Timetable"),
    // and reading it too early made the old S09 fail.
    public String getDayName(){
        wait.until(d -> {
            String t = dayTitle.getText().trim();
            return !t.isEmpty() && !t.contains("Timetable");
        });
        return dayTitle.getText().trim();
    }

    public void goToNextDay(){
        String before = getDayName();
        click(nextDayArrow);
        wait.until(d -> !dayTitle.getText().trim().equals(before) && !dayTitle.getText().trim().isEmpty());
    }

    // Moves forward with the arrow until the title is the wanted day (a week has 7 days, so 7 clicks at most)
    public void goToDay(String dayName){
        for (int i = 0; i < 7 && !getDayName().equalsIgnoreCase(dayName); i++) {
            goToNextDay();
        }
    }

    public Set<String> getPeriodTimes(){
        Matcher m = Pattern.compile("\\b\\d{2}:\\d{2}\\b").matcher(getPageText());
        Set<String> times = new TreeSet<>();
        while (m.find()) {
            times.add(m.group());
        }
        return times;
    }
}
