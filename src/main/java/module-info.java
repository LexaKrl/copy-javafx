module com.kirilin.tomatostrike {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;


    opens com.kirilin.tomatostrike to javafx.fxml;
    exports com.kirilin.tomatostrike;
    exports com.kirilin.tomatostrike.controller.menu;
    opens com.kirilin.tomatostrike.controller.menu to javafx.fxml;
}