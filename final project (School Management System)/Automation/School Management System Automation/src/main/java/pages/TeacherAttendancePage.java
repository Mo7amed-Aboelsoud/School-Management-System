package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Scenario S06. Written by: Ahmed Abdelaziz
// Only lists the students. It never clicks Submit, so no attendance data is changed.
public class TeacherAttendancePage extends BasePage {

    public TeacherAttendancePage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "classTakeAttendence") WebElement classSelect;
    @FindBy(id = "sectionTakeAttendence") WebElement sectionSelect;
    @FindBy(id = "findForAttendence") WebElement findButton;
    @FindBy(id = "takeAttendenceTable") WebElement attendanceTableBody;

    public void findStudents(String classValue, String section){
        selectFlexible(classSelect, classValue);
        selectFlexible(sectionSelect, section);
        click(findButton);
    }

    public void waitForStudent(String text){
        waitForTextInElement(attendanceTableBody, text);
    }

    public String getTableText(){
        return attendanceTableBody.getText();
    }
}
