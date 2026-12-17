package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Scenarios S05 and S10. Written by: Menna
public class OwnerStudentListPage extends BasePage {

    public OwnerStudentListPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "tb") WebElement studentsTableBody;

    public void waitForStudent(String text){
        waitForTextInElement(studentsTableBody, text);
    }

    public String getTableText(){
        return studentsTableBody.getText();
    }

    public int getRowsCount(){
        wait.until(d -> !d.findElements(By.cssSelector("#tb tr")).isEmpty());
        return driver.findElements(By.cssSelector("#tb tr")).size();
    }
}
