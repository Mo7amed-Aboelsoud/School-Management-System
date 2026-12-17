package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Mohamed Aboelsoud | Scenario S01 =====
// Teacher posts a notice, the Student sees it on his home page, then the Teacher deletes it.
// Screens: LoginPage > TeacherNoticeBoardPage > StudentHomePage   (3 logins: Teacher, Student, Teacher again to clean up)
public class S01_TeacherNoticeReachesStudentTest extends BaseTest {

    @Test
    public void testTeacherNoticeReachesStudent(){
        String title = TestData.unique("Notice");
        LoginPage loginPage = new LoginPage(driver);
        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver);
        TeacherNoticeBoardPage noticeBoard = new TeacherNoticeBoardPage(driver);
        boolean created = false;

        try {
            // Teacher posts the notice
            loginPage.open();
            loginPage.loginAsTeacher();
            Assert.assertTrue(teacherDashboard.isLoaded(), "Teacher dashboard was not displayed after login!");
            teacherDashboard.openNoticeBoard();
            noticeBoard.createNotice(title, "Created by the automation suite");
            created = true;
            noticeBoard.openNoticeBoardTab();
            Assert.assertTrue(noticeBoard.isNoticeListed(title), "The new notice was not listed on the teacher's Notice Board!");

            // Student sees it
            loginPage.open();
            loginPage.loginAsStudent();
            StudentHomePage studentHome = new StudentHomePage(driver);
            Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");
            Assert.assertTrue(studentHome.isTextShown(title), "The student did not receive the teacher's notice!");
        } finally {
            if (created) {
                // Teacher deletes it (always, even if a check above failed)
                loginPage.open();
                loginPage.loginAsTeacher();
                teacherDashboard.openNoticeBoard();
                noticeBoard.openNoticeBoardTab();
                noticeBoard.deleteNotice(title);
            }
        }
        Assert.assertTrue(noticeBoard.isNoticeRemoved(title), "The notice was still listed after the teacher deleted it!");
    }
}
