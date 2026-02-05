module com.example.sokoban2test {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.xml;


    opens com.example.sokoban2test to javafx.fxml;
    exports com.example.sokoban2test;
}