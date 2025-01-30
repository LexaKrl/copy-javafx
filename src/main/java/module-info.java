module com.kirilin.tomatostrike {
    requires javafx.controls;
    requires javafx.fxml;
    requires static lombok;
    requires java.desktop;


    opens com.kirilin.tomatostrike to javafx.fxml;
    exports com.kirilin.tomatostrike;
    exports com.kirilin.tomatostrike.controller.menu;
    exports com.kirilin.tomatostrike.controller.map;
    opens com.kirilin.tomatostrike.controller.menu to javafx.fxml;
    opens com.kirilin.tomatostrike.controller.map to javafx.fxml;
}