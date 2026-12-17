module Final_Fall2026_AudreyAnulegeh {

    requires javafx.controls;
    requires javafx.graphics;
    requires java.sql;
    requires mysql.connector.j;

opens application to javafx.graphics, javafx.fxml;
}
