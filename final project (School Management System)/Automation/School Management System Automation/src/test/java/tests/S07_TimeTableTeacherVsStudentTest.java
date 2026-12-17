package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.util.Set;

// ===== Owner: Ahmed Salama | Scenario S07 =====
// The day the Teacher sees for 12c / A has the same periods when the Student moves to that day with the arrows.
// Screens: LoginPage > TeacherTimeTablePage > StudentTimeTablePage   (read only)
public class S07_TimeTableTeacherVsStudentTest extends BaseTest {

    @Test
    public void testTimeTableTeacherVsStudent(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsTeacher();

        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        dashboard.openTimeTable();

        TeacherTimeTablePage teacherTable = new TeacherTimeTablePage(driver);
        teacherTable.findTimeTable(TestData.CLASS_VALUE, TestData.SECTION);
        teacherTable.waitForHeading("Class 12c A");
        String day = teacherTable.getDayText();
        Set<String> teacherTimes = teacherTable.getPeriodTimes();

        loginPage.open();
        loginPage.loginAsStudent();
        StudentHomePage studentHome = new StudentHomePage(driver);
        Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");
        studentHome.openTimeTable();

        StudentTimeTablePage studentTable = new StudentTimeTablePage(driver);
        studentTable.goToDay(day);
        Assert.assertTrue(studentTable.getDayName().equalsIgnoreCase(day),
                "The student could not reach the day " + day + " with the arrows!");
        Assert.assertEquals(studentTable.getPeriodTimes(), teacherTimes,
                "The periods of " + day + " are not the same for the teacher and the student!");
    }
}
