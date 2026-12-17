package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Shared page, used by S03, S05, S09. Written by: Mohamed Aboelsoud (team lead)
public class AdminDashboardPage extends BasePage {

    public AdminDashboardPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "text-heading") WebElement latestNoticesHeading;

    public boolean isLoaded(){
        waitForUrlContains("admin_panel/dashboard.php");
        return getText(latestNoticesHeading).equals("Latest Notices");
    }

    public void openStudents(){ openFromSidebar("student.php"); }
    public void openSubjects(){ openFromSidebar("subjects.php"); }
}
