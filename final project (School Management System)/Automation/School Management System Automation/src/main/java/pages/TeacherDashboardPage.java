package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Shared page, used by S01, S02, S03, S06, S07, S08, S09, S11, S12. Written by: Rowaida
public class TeacherDashboardPage extends BasePage {

    public TeacherDashboardPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "text-heading") WebElement latestNoticesHeading;

    public boolean isLoaded(){
        waitForUrlContains("teacher_panel/dashboard.php");
        return getText(latestNoticesHeading).equals("Latest Notices");
    }

    public void openStudents(){ openFromSidebar("student.php"); }
    public void openAttendance(){ openFromSidebar("attendence.php"); }
    public void openNoticeBoard(){ openFromSidebar("noticeboard.php"); }
    public void openTimeTable(){ openFromSidebar("timetable.php"); }
    public void openSyllabus(){ openFromSidebar("syllabus.php"); }
    public void openNotes(){ openFromSidebar("notes.php"); }
    public void openLeaves(){ openFromSidebar("leaves.php"); }
    public void openSettings(){ openFromSidebar("settings.php"); }

    public void logout(){
        logoutFromSidebarModal();
    }
}
