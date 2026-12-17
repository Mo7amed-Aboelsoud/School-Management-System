package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Base64;
import java.util.List;

// Scenarios S02 and S09. Written by: Mohamed Aboelsoud
// The "Upload Notes" modal has: Class, Subject (no value attributes), Title, Comment, file.
public class TeacherNotesPage extends BasePage {

    public TeacherNotesPage(WebDriver driver){
        super(driver);
    }

    @FindBy(id = "notes-class") WebElement classSelect;
    @FindBy(id = "find-notes-btn") WebElement findButton;
    @FindBy(id = "notes") WebElement notesContainer;

    private final By uploadNotesButton = By.xpath("//*[self::button or self::a][contains(normalize-space(),'Upload Notes')]");

    public void findNotes(String classValue){
        selectFlexible(classSelect, classValue);
        click(findButton);
    }

    public boolean isNoteListed(String title){
        return isTextShown(title, 8);
    }

    public boolean isNoteRemoved(String title){
        return isTextGone(title, 8);
    }

    public void openUploadModal(){
        clickVisible(uploadNotesButton);
        wait.until(ExpectedConditions.visibilityOfElementLocated(modalSelects()));
    }

    // Subjects offered in the Upload Notes modal
    public List<String> getModalSubjects(){
        openUploadModal();
        WebElement subject = visibleElements(modalSelects()).get(1);
        return getOptionTexts(subject);
    }

    public void uploadNote(String subjectText, String title, String comment){
        openUploadModal();
        // modal selects: 0 = Class (already 12 Commerce), 1 = Subject
        WebElement subject = visibleElements(modalSelects()).get(1);
        new Select(subject).selectByVisibleText(subjectText);
        type(firstVisible(modalInputs()), title);
        type(firstVisible(modalTextareas()), comment);
        driver.findElement(modalFiles()).sendKeys(createTempPng().getAbsolutePath());
        clickVisible(modalButton("Upload"));
        confirmIfAsked();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".modal.show")));
    }

    public void deleteNote(String title){
        deleteItemContaining(title);
    }

    // a tiny png created on the fly, so the test does not depend on any file on the machine
    private File createTempPng(){
        try {
            File f = File.createTempFile("autotest_note_", ".png");
            f.deleteOnExit();
            Files.write(f.toPath(), Base64.getDecoder().decode(
                    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNkYPhfDwAChwGA60e6kgAAAABJRU5ErkJggg=="));
            return f;
        } catch (IOException e) {
            throw new RuntimeException("Could not create the temp png", e);
        }
    }
}
