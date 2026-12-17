package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Scenario S05. Written by: Ahmed Abdelaziz
public class AdminStudentPage extends BasePage {

    public AdminStudentPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "view-students-tab") WebElement showStudentsTab;
    @FindBy(id = "search-class") WebElement classSelect;
    @FindBy(id = "search-section") WebElement sectionSelect;
    @FindBy(css = "#profile a.find") WebElement findButton;
    @FindBy(id = "teacher-table-body") WebElement studentsTableBody;

    public void openShowStudentsTab(){
        click(showStudentsTab);
    }

    // classValue: e.g. "12c" (12 Commerce), section: e.g. "A"
    public void findStudents(String classValue, String section){
        selectFlexible(classSelect, classValue);
        selectFlexible(sectionSelect, section);
        click(findButton);
    }

    public void waitForStudent(String text){
        waitForTextInElement(studentsTableBody, text);
    }

    public String getTableText(){
        return studentsTableBody.getText();
    }
}
