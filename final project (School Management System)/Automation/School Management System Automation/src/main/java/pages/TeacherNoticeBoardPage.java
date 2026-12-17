package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

// Scenario S01. Written by: Mohamed Aboelsoud
// Tabs: "Create Notice" (form) and "Notice Board" (cards, each with edit and delete icons).
public class TeacherNoticeBoardPage extends BasePage {

    public TeacherNoticeBoardPage(WebDriver driver){
        super(driver);
    }

    private final By noticeBoardTab = By.xpath("//button[normalize-space()='Notice Board']");
    private final By titleInput = By.cssSelector("input[placeholder='title of notice']");

    public void createNotice(String title, String body){
        type(firstVisible(titleInput), title);
        type(firstVisible(By.tagName("textarea")), body);
        clickVisible(buttonLike("Post", true));
        confirmIfAsked();
    }

    public void openNoticeBoardTab(){
        clickVisible(noticeBoardTab);
    }

    public boolean isNoticeListed(String title){
        return isTextShown(title, 8);
    }

    public void deleteNotice(String title){
        deleteItemContaining(title);
    }

    public boolean isNoticeRemoved(String title){
        return isTextGone(title, 8);
    }
}
