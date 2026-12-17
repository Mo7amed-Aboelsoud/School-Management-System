package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

// Scenario S02. Written by: Mohamed Aboelsoud
// The search box filters the table by the Subject column (first column), not by the Title.
public class StudentWorkspacePage extends BasePage {

    public StudentWorkspacePage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "myInput") WebElement searchField;

    public void searchBySubject(String subject){
        type(searchField, subject);
    }

    // Text of the rows that are currently visible (the header row is not included)
    public List<String> getVisibleRows(){
        return driver.findElements(By.cssSelector("#myTable tr")).stream()
                .filter(r -> !r.findElements(By.tagName("td")).isEmpty())
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .collect(Collectors.toList());
    }

    public boolean isRowListed(String title){
        try {
            wait.until(d -> getVisibleRows().stream().anyMatch(r -> r.contains(title)));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public void waitForNoVisibleRows(){
        wait.until(d -> getVisibleRows().isEmpty());
    }
}
