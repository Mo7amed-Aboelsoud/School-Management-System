package tests;

// Shared test data. Written by: Mohamed Aboelsoud (team lead)
// Everything that is "known data" on the site is here, so if it changes we fix it in one place.
public class TestData {
    public static final String CLASS_VALUE = "12c";        // 12 (Commerce)
    public static final String SECTION = "A";
    public static final String STUDENT_NAME = "Student kumar";
    public static final String STUDENT_ID = "S1718791292";
    public static final String TEACHER_NAME = "Teacher Kumar";

    // Names of everything the tests create start with AutoTest_, so it is easy to spot (and delete by hand if needed)
    public static String unique(String prefix){
        return "AutoTest_" + prefix + "_" + System.currentTimeMillis();
    }
}
