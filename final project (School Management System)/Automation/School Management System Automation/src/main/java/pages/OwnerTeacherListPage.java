package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Scenarios S08 and S10. Written by: Mohamed Ali
public class OwnerTeacherListPage extends BasePage {

    public OwnerTeacherListPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "tb") WebElement teachersTableBody;

    public void waitForTeacher(String text){
        waitForTextInElement(teachersTableBody, text);
    }

    public String getTableText(){
        return teachersTableBody.getText();
    }

    public int getRowsCount(){
        wait.until(d -> !d.findElements(By.cssSelector("#tb tr")).isEmpty());
        return driver.findElements(By.cssSelector("#tb tr")).size();
    }
}
