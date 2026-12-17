package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.*;

// ===== Owner: Mohamed Ali | Scenario S04 =====
// Owner sends a notice to everybody, the Student sees it on his home page, then the Owner deletes it.
// Screens: LoginPage > OwnerNoticePage > StudentHomePage
public class S04_OwnerNoticeReachesStudentTest extends BaseTest {

    @Test
    public void testOwnerNoticeReachesStudent(){
        String title = TestData.unique("OwnerNotice");
        LoginPage loginPage = new LoginPage(driver);
        OwnerHomePage ownerHome = new OwnerHomePage(driver);
        OwnerNoticePage noticePage = new OwnerNoticePage(driver);
        boolean sent = false;

        try {
            loginPage.open();
            loginPage.loginAsOwner();
            Assert.assertTrue(ownerHome.isLoaded(), "Owner home page was not displayed after login!");
            ownerHome.openNotices();
            noticePage.sendNotice(title, "Sent by the automation suite");
            sent = true;
            Assert.assertTrue(noticePage.isNoticeListed(title), "The notice was not listed on the owner's Notice page!");

            loginPage.open();
            loginPage.loginAsStudent();
            StudentHomePage studentHome = new StudentHomePage(driver);
            Assert.assertTrue(studentHome.isLoaded(), "Student home page was not displayed after login!");
            Assert.assertTrue(studentHome.isTextShown(title), "The student did not receive the owner's notice!");
        } finally {
            if (sent) {
                loginPage.open();
                loginPage.loginAsOwner();
                ownerHome.openNotices();
                noticePage.deleteNotice(title);
            }
        }
        Assert.assertTrue(noticePage.isNoticeRemoved(title), "The notice was still listed after the owner deleted it!");
    }
}
