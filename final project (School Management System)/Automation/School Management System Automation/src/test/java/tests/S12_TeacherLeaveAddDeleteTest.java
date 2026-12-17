package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.time.LocalDate;

// ===== Owner: Rowaida | Scenario S12 =====
// Teacher submits a leave request, sees it in the list, then deletes it and it disappears.
// Screens: LoginPage > TeacherDashboardPage > TeacherLeavesPage
public class S12_TeacherLeaveAddDeleteTest extends BaseTest {

    @Test
    public void testTeacherLeaveAddThenDelete(){
        String description = TestData.unique("Leave");
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsTeacher();

        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        dashboard.openLeaves();

        TeacherLeavesPage leavesPage = new TeacherLeavesPage(driver);
        boolean submitted = false;
        try {
            leavesPage.submitLeave(description, LocalDate.now().plusDays(30), LocalDate.now().plusDays(31));
            submitted = true;
            Assert.assertTrue(leavesPage.isLeaveListed(description), "The new leave was not listed after it was submitted!");
        } finally {
            if (submitted) {
                leavesPage.deleteLeave(description);
            }
        }
        Assert.assertTrue(leavesPage.isLeaveRemoved(description), "The leave was still listed after it was deleted!");
    }
}
