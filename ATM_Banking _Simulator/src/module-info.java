module ATM_Banking_Simulator {

    requires javafx.controls;
    requires javafx.graphics;
    requires java.sql;
    requires mysql.connector.j;

	opens application to javafx.graphics, javafx.fxml;
}
