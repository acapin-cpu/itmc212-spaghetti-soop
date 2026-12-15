package university.interfaces;

public interface Enrollable {
    void enrollCourse(String courseCode, int units);
    void dropCourse(String courseCode);
}
