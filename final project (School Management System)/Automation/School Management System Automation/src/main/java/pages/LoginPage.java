package pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

// Shared page, used by all 12 scenarios. Written by: Mohamed Aboelsoud (team lead)
public class LoginPage extends BasePage {

    public static final String ADMIN_EMAIL = "admin@gmail.com";
    public static final String TEACHER_EMAIL = "teacher@gmail.com";
    public static final String STUDENT_EMAIL = "student@gmail.com";
    public static final String OWNER_EMAIL = "owner@gmail.com";
    public static final String PASSWORD = "123";

    public LoginPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "loginEmail") WebElement emailField;
    @FindBy(id = "password") WebElement passwordField;
    @FindBy(css = "#login-form button[type='submit']") WebElement submitButton;
    @FindBy(id = "error-msg") WebElement errorMessage;

    // Opens the login page with a clean session (cookies deleted), so every scenario starts logged out.
    public LoginPage open(){
        driver.get(BASE_URL + "/login.php");
        driver.manage().deleteAllCookies();
        driver.get(BASE_URL + "/login.php");
        return this;
    }

    public void login(String email, String password){
        type(emailField, email);
        type(passwordField, password);
        click(submitButton);
    }

    public void loginAsAdmin(){ login(ADMIN_EMAIL, PASSWORD); }
    public void loginAsTeacher(){ login(TEACHER_EMAIL, PASSWORD); }
    public void loginAsStudent(){ login(STUDENT_EMAIL, PASSWORD); }
    public void loginAsOwner(){ login(OWNER_EMAIL, PASSWORD); }

    public String getErrorMessage(){
        wait.until(d -> !errorMessage.getText().trim().isEmpty());
        return errorMessage.getText().trim();
    }

    public boolean isLoginPageDisplayed(){
        return driver.getCurrentUrl().contains("login.php") && emailField.isDisplayed();
    }
}
