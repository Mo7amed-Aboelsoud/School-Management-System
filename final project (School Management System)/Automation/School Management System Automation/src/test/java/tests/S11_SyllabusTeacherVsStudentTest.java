package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.util.List;

// ===== Owner: Rowaida | Scenario S11 =====
// The syllabus subjects the Teacher sees for 12 Commerce are the same ones listed on the Student's home page.
// Screens: LoginPage > TeacherSyllabusPage > StudentHomePage   (read only: nothing is uploaded)
public class S11_SyllabusTeacherVsStudentTest extends BaseTest {

    @Test
    public void testSyllabusTeacherVsStudent(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsTeacher();

        TeacherDashboardPage dashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(dashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        dashboard.openSyllabus();
        TeacherSyllabusPage syllabusPage = new TeacherSyllabusPage(driver);
        syllabusPage.findSyllabus(TestData.CLASS_VALUE);
        List<String> teacherSubjects = syllabusPage.getSubjects();
        Assert.assertFalse(teacherSubjects.isEmpty(), "The teacher's syllabus list is empty!");

        loginPage.open();
        loginPage.loginAsStudent();
        StudentHomePage studentHome = new StudentHomePage(driver);
        Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");

        for (String subject : teacherSubjects) {
            Assert.assertTrue(studentHome.isTextShown(subject),
                    "The syllabus subject '" + subject + "' is not shown on the student's home page!");
        }
        // every syllabus subject on the student's page has one "Download or View" line
        Assert.assertEquals(studentHome.countOccurrences("Download or View"), teacherSubjects.size(),
                "The number of syllabus subjects is different for the teacher and the student!");
    }
}
