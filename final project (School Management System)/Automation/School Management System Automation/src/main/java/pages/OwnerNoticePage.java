package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

// Scenario S04. Written by: Mohamed Ali
// "Send Notice" opens a modal: a dropdown (who gets it), Title, Message, then Close / Send.
public class OwnerNoticePage extends BasePage {

    public OwnerNoticePage(WebDriver driver){
        super(driver);
    }

    public void sendNotice(String title, String message){
        clickVisible(buttonLike("Send Notice", false));
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalSelects()));

        // prefer the "All" option so the student receives it too
        WebElement audience = visibleElements(modalSelects()).get(0);
        selectPreferring(audience, "all");

        type(firstVisible(modalInputs()), title);
        type(firstVisible(modalTextareas()), message);
        clickVisible(modalButton("Send"));
        confirmIfAsked();
    }

    public boolean isNoticeListed(String title){
        driver.navigate().refresh();
        return isTextShown(title, 10);
    }

    public void deleteNotice(String title){
        deleteItemContaining(title);
    }

    public boolean isNoticeRemoved(String title){
        driver.navigate().refresh();
        return isTextGone(title, 10);
    }
}
