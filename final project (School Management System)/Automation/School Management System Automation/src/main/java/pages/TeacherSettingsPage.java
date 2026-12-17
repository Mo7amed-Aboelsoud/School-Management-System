package pages;

import org.openqa.selenium.WebDriver;

// Scenario S08. Written by: Ahmed Salama
// Profile page: shows the teacher's name, email, class, phone...
public class TeacherSettingsPage extends BasePage {

    public TeacherSettingsPage(WebDriver driver){
        super(driver);
    }

    public boolean isProfileShown(String text){
        return isTextShown(text, 10);
    }
}
