module Wk10_Lab_AudreyAnulegeh {
	requires javafx.controls;
    requires javafx.graphics;
    requires javafx.fxml;
    requires java.sql;
	
	opens application to javafx.graphics, javafx.fxml;
}
