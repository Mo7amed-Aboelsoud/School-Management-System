package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

import java.util.List;

// ===== Owner: Menna | Scenario S09 =====
// Every subject the Teacher can choose when uploading a note for 12 Commerce is a subject the Admin sees in Subjects.
// Screens: LoginPage > AdminSubjectsPage > TeacherNotesPage   (read only: the upload window is opened but nothing is sent)
public class S09_SubjectsMatchNotesDropdownTest extends BaseTest {

    @Test
    public void testSubjectsMatchNotesDropdown(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open();
        loginPage.loginAsAdmin();

        AdminDashboardPage adminDashboard = new AdminDashboardPage(driver);
        Assert.assertTrue(adminDashboard.isLoaded(), "Admin dashboard was not displayed after login!");
        adminDashboard.openSubjects();
        AdminSubjectsPage subjectsPage = new AdminSubjectsPage(driver);
        subjectsPage.findSubjects(TestData.CLASS_VALUE);
        String adminSubjects = subjectsPage.getSubjectsText();

        loginPage.open();
        loginPage.loginAsTeacher();
        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver);
        Assert.assertTrue(teacherDashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
        teacherDashboard.openNotes();
        TeacherNotesPage notesPage = new TeacherNotesPage(driver);
        List<String> noteSubjects = notesPage.getModalSubjects();

        Assert.assertFalse(noteSubjects.isEmpty(), "The Upload Notes window offers no subjects!");
        for (String subject : noteSubjects) {
            Assert.assertTrue(adminSubjects.contains(subject),
                    "The subject '" + subject + "' is offered to the teacher but is not in the Admin's Subjects for 12 Commerce!");
        }
    }
}
