package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Menna | Scenario S10 =====
// The totals on the Owner's home cards are equal to the number of rows in the Students List and the Teachers List.
// Screens: OwnerHomePage > OwnerStudentListPage > OwnerTeacherListPage   (read only)
public class S10_OwnerTotalsMatchListsTest extends BaseTest {

    @Test
    public void testOwnerTotalsMatchLists(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsOwner();

        OwnerHomePage ownerHome = new OwnerHomePage(driver);
        Assert.assertTrue(ownerHome.isLoaded(), "Owner home page was not displayed after login!");
        int totalStudents = ownerHome.getTotalStudents();
        int totalTeachers = ownerHome.getTotalTeachers();

        ownerHome.openStudentsList();
        OwnerStudentListPage studentList = new OwnerStudentListPage(driver);
        Assert.assertEquals(studentList.getRowsCount(), totalStudents,
                "'Total Students' on the home page is different from the rows of the Students List!");

        driver.navigate().back();
        ownerHome.openTeachersList();
        OwnerTeacherListPage teacherList = new OwnerTeacherListPage(driver);
        Assert.assertEquals(teacherList.getRowsCount(), totalTeachers,
                "'Total Teachers' on the home page is different from the rows of the Teachers List!");
    }
}
