package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Shared page, used by S01, S02, S04, S06, S07, S11. Written by: Mohamed Aboelsoud (team lead)
public class StudentHomePage extends BasePage {

    public StudentHomePage(WebDriver driver){
        super(driver);
    }

    @FindBy(css = "a[href='timetable.php']") WebElement timeTableLink;
    @FindBy(css = "a[href='workspace.php']") WebElement workspaceLink;
    @FindBy(css = "a[href='logout.php']") WebElement logoutLink;

    public boolean isLoaded(){
        waitForUrlContains("student_panel/index.php");
        return timeTableLink.isDisplayed();
    }

    public void openTimeTable(){
        click(timeTableLink);
        waitForUrlContains("timetable.php");
    }

    public void openWorkspace(){
        click(workspaceLink);
        waitForUrlContains("workspace.php");
    }

    public void logout(){
        click(logoutLink);
        waitForUrlContains("login.php");
    }

    // Notices, the student ID, syllabus... are all shown on this page
    public boolean isTextShown(String text){
        return isTextShown(text, 10);
    }

    // How many times a text appears on the page (e.g. "Download or View" once for every syllabus subject)
    public int countOccurrences(String text){
        String page = getPageText();
        int count = 0;
        int index = page.indexOf(text);
        while (index >= 0) {
            count++;
            index = page.indexOf(text, index + text.length());
        }
        return count;
    }
}
