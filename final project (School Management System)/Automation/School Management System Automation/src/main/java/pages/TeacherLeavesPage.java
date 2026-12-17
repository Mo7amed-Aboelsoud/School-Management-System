package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.util.List;

// Scenario S12. Written by: Rowaida
// Left card: "New Leave" form. Right card: the list of leaves (accordion, each one has a delete icon).
public class TeacherLeavesPage extends BasePage {

    public TeacherLeavesPage(WebDriver driver){
        super(driver);
    }

    public void submitLeave(String description, LocalDate start, LocalDate end){
        // first visible dropdown = Leave Type
        WebElement leaveType = visibleSelects().get(0);
        selectPreferring(leaveType, "casual");
        type(firstVisible(By.tagName("textarea")), description);

        List<WebElement> dates = visibleElements(By.cssSelector("input[type='date']"));
        setDate(dates.get(0), start);
        setDate(dates.get(1), end);

        clickVisible(buttonLike("Submit", true));
        confirmIfAsked();
    }

    // date inputs are filled with JavaScript so the result does not depend on the computer's language
    private void setDate(WebElement input, LocalDate date){
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                input, date.toString());
    }

    // The description is inside the closed accordion, so we check the page content, not only what is visible
    public boolean isLeaveListed(String description){
        return isTextInPage(description, 10);
    }

    public void deleteLeave(String description){
        deleteItemContaining(description);
    }

    public boolean isLeaveRemoved(String description){
        return isTextOutOfPage(description, 10);
    }
}
