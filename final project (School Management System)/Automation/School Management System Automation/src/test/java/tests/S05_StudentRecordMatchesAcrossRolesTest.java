package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Ahmed Abdelaziz | Scenario S05 =====
// The same student (Student kumar, 12 Commerce / A) is shown consistently to the Teacher, the Owner and the Admin.
// Screens: TeacherStudentPage > OwnerStudentListPage > AdminStudentPage   (read only, nothing is changed)
public class S05_StudentRecordMatchesAcrossRolesTest extends BaseTest {

    @Test
    public void testStudentRecordMatchesAcrossRoles(){
        LoginPage loginPage = new LoginPage(driver);

        // Teacher
        loginPage.open();
        loginPage.loginAsTeacher();
        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(teacherDashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        teacherDashboard.openStudents();
        TeacherStudentPage teacherStudents = new TeacherStudentPage(driver);
        teacherStudents.openShowStudentsTab();
        teacherStudents.findStudents(TestData.CLASS_VALUE, TestData.SECTION);
        Assert.assertTrue(teacherStudents.isStudentListed(TestData.STUDENT_ID), "The teacher's list does not show the student ID!");
        Assert.assertTrue(teacherStudents.isStudentListed(TestData.STUDENT_NAME), "The teacher's list does not show the student name!");

        // Owner
        loginPage.open();
        loginPage.loginAsOwner();
        OwnerHomePage ownerHome = new OwnerHomePage(driver);
        Assert.assertTrue(ownerHome.isLoaded(), "Owner home page was not displayed after login!");
        ownerHome.openStudentsList();
        OwnerStudentListPage ownerStudents = new OwnerStudentListPage(driver);
        ownerStudents.waitForStudent("kumar");
        String ownerTable = ownerStudents.getTableText();
        Assert.assertTrue(ownerTable.contains(TestData.STUDENT_NAME), "The owner's list does not show Student kumar!");
        Assert.assertTrue(ownerTable.contains("12c A"), "The owner's list does not show the class 12c A!");

        // Admin
        loginPage.open();
        loginPage.loginAsAdmin();
        AdminDashboardPage adminDashboard = new AdminDashboardPage(driver);
        Assert.assertTrue(adminDashboard.isLoaded(), "Admin dashboard was not displayed after login!");
        adminDashboard.openStudents();
        AdminStudentPage adminStudents = new AdminStudentPage(driver);
        adminStudents.openShowStudentsTab();
        adminStudents.findStudents(TestData.CLASS_VALUE, TestData.SECTION);
        adminStudents.waitForStudent("kumar");
        String adminTable = adminStudents.getTableText();
        Assert.assertTrue(adminTable.contains(TestData.STUDENT_ID), "The admin's list does not show the same student ID!");
    }
}
