package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Ahmed Abdelaziz | Scenario S06 =====
// The roll number in the Teacher's attendance list is the same ID the Student sees on his own home page.
// Screens: LoginPage > TeacherAttendancePage > StudentHomePage
// The attendance is never submitted, so no data is changed.
public class S06_AttendanceListMatchesStudentIdTest extends BaseTest {

    @Test
    public void testAttendanceListMatchesStudentId(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsTeacher();

        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        dashboard.openAttendance();

        TeacherAttendancePage attendancePage = new TeacherAttendancePage(driver);
        attendancePage.findStudents(TestData.CLASS_VALUE, TestData.SECTION);
        attendancePage.waitForStudent("kumar");
        String table = attendancePage.getTableText();
        Assert.assertTrue(table.contains("kumar"), "Student kumar was not listed in the attendance list of 12c / A!");
        Assert.assertTrue(table.contains(TestData.STUDENT_ID), "The roll number of Student kumar was not displayed!");

        loginPage.open();
        loginPage.loginAsStudent();
        StudentHomePage studentHome = new StudentHomePage(driver);
        Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");
        Assert.assertTrue(studentHome.isTextShown(TestData.STUDENT_ID),
                "The student's own page does not show the same ID as the attendance list!");
    }
}
