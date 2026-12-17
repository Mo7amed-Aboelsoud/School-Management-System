package tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Mohamed Ali | Scenario S03 =====
// Wrong password is rejected; after logout the protected pages send the user back to login;
// a Teacher cannot open the Admin panel.
// Screens: LoginPage > TeacherDashboardPage > (Admin panel is blocked)
public class S03_LoginGuardsAndAccessControlTest extends BaseTest {

    @Test
    public void testLoginGuardsAndAccessControl(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();

        // 1. wrong password
        loginPage.login(LoginPage.TEACHER_EMAIL, "wrong-password");
        Assert.assertTrue(loginPage.getErrorMessage().contains("Invalid email or password"),
                "Error message for the wrong password was not displayed!");

        // 2. correct login, then logout
        loginPage.loginAsTeacher();
        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after the correct login!");
        dashboard.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page was not displayed after logout!");

        // 3. after logout the dashboard must not open any more
        loginPage.openPath("/teacher_panel/dashboard.php");
        Assert.assertFalse(loginPage.isUrlContaining("/teacher_panel/dashboard.php", 3),
                "The teacher dashboard was still reachable after logout!");

        // 4. a logged-in Teacher must not get the Admin panel
        loginPage.open();
        loginPage.loginAsTeacher();
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after the second login!");
        loginPage.openPath("/admin_panel/dashboard.php");
        // "Subjects" exists only in the Admin sidebar
        Assert.assertTrue(driver.findElements(By.cssSelector(".sidebar a[href='subjects.php']")).isEmpty(),
                "A teacher could open the Admin panel!");
    }
}
