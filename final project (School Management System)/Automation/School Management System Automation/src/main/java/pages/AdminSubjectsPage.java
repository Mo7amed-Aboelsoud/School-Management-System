package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Scenario S09. Written by: Menna
public class AdminSubjectsPage extends BasePage {

    public AdminSubjectsPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "search-class") WebElement classSelect;
    @FindBy(id = "find-btn") WebElement findButton;
    @FindBy(id = "subject-table-body") WebElement tableBody;

    public void findSubjects(String classValue){
        selectFlexible(classSelect, classValue);
        click(findButton);
    }

    // Waits until the table has rows, then returns all of its text (every subject name is inside it)
    public String getSubjectsText(){
        wait.until(d -> !d.findElements(By.cssSelector("#subject-table-body tr")).isEmpty());
        return tableBody.getText();
    }
}
