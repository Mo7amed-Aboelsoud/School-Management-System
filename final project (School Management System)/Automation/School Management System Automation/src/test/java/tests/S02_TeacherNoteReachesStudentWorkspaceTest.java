package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Mohamed Aboelsoud | Scenario S02 =====
// Teacher uploads a note to 12 (Commerce), the Student finds it in his Workspace, then the Teacher deletes it.
// Screens: LoginPage > TeacherNotesPage > StudentWorkspacePage
// (replaces the old S10, which depended on a note that was not on the site)
public class S02_TeacherNoteReachesStudentWorkspaceTest extends BaseTest {

    @Test
    public void testTeacherNoteReachesStudentWorkspace(){
        String title = TestData.unique("Note");
        LoginPage loginPage = new LoginPage(driver);
        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver);
        TeacherNotesPage notesPage = new TeacherNotesPage(driver);
        boolean uploaded = false;

        try {
            // Teacher uploads the note
            loginPage.open();
            loginPage.loginAsTeacher();
            Assert.assertTrue(teacherDashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
            teacherDashboard.openNotes();
            notesPage.uploadNote("Hindi", title, "Created by the automation suite");
            uploaded = true;
            notesPage.findNotes(TestData.CLASS_VALUE);
            Assert.assertTrue(notesPage.isNoteListed(title), "The new note was not listed after the upload!");

            // Student finds it in the Workspace
            loginPage.open();
            loginPage.loginAsStudent();
            StudentHomePage studentHome = new StudentHomePage(driver);
            Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");
            studentHome.openWorkspace();
            StudentWorkspacePage workspace = new StudentWorkspacePage(driver);
            Assert.assertTrue(workspace.isRowListed(title), "The student did not see the teacher's note in the Workspace!");

            // A subject that does not exist shows no rows
            workspace.searchBySubject("zzz-no-subject");
            workspace.waitForNoVisibleRows();
            Assert.assertTrue(workspace.getVisibleRows().isEmpty(), "Rows were still displayed for a subject that does not exist!");
        } finally {
            if (uploaded) {
                loginPage.open();
                loginPage.loginAsTeacher();
                teacherDashboard.openNotes();
                notesPage.findNotes(TestData.CLASS_VALUE);
                notesPage.deleteNote(title);
            }
        }
        Assert.assertTrue(notesPage.isNoteRemoved(title), "The note was still listed after the teacher deleted it!");
    }
}
