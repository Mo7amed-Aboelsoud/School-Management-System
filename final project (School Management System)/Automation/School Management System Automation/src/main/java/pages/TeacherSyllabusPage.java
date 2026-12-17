package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

// Scenario S11. Written by: Rowaida
public class TeacherSyllabusPage extends BasePage {

    public TeacherSyllabusPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "selected-class") WebElement classSelect;
    @FindBy(id = "find-btn") WebElement findButton;

    public void findSyllabus(String classValue){
        selectFlexible(classSelect, classValue);
        click(findButton);
    }

    // The subject name of every row (second column of #sllyabusTable)
    public List<String> getSubjects(){
        wait.until(d -> !d.findElements(By.cssSelector("#sllyabusTable tr")).isEmpty());
        return driver.findElements(By.cssSelector("#sllyabusTable tr")).stream()
                .map(r -> r.findElements(By.tagName("td")))
                .filter(cells -> cells.size() > 1)
                .map(cells -> cells.get(1).getText().trim())
                .collect(Collectors.toList());
    }
}
