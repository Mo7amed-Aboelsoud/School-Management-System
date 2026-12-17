package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Ahmed Salama | Scenario S08 =====
// The name and email in the Teacher's Settings page are the same teacher the Owner sees in the Teachers List.
// Screens: TeacherDashboardPage > TeacherSettingsPage > OwnerTeacherListPage   (read only)
public class S08_TeacherProfileMatchesOwnerListTest extends BaseTest {

    @Test
    public void testTeacherProfileMatchesOwnerList(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsTeacher();

        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        dashboard.openSettings();

        TeacherSettingsPage settings = new TeacherSettingsPage(driver);
        Assert.assertTrue(settings.isProfileShown(TestData.TEACHER_NAME), "The teacher's name was not displayed in Settings!");
        Assert.assertTrue(settings.isProfileShown(LoginPage.TEACHER_EMAIL), "The teacher's email was not displayed in Settings!");

        loginPage.open();
        loginPage.loginAsOwner();
        OwnerHomePage ownerHome = new OwnerHomePage(driver);
        Assert.assertTrue(ownerHome.isLoaded(), "Owner home page was not displayed after login!");
        ownerHome.openTeachersList();

        OwnerTeacherListPage teacherList = new OwnerTeacherListPage(driver);
        teacherList.waitForTeacher("kumar");
        Assert.assertTrue(teacherList.getTableText().toLowerCase().contains(TestData.TEACHER_NAME.toLowerCase()),
                "The owner's Teachers List does not show the same teacher name!");
    }
}
