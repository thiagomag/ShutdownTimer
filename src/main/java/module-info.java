module br.com.thiagomagdalena.shutdowntimer {
    requires javafx.controls;
    requires javafx.fxml;


    opens br.com.thiagomagdalena.shutdowntimer to javafx.fxml;
    exports br.com.thiagomagdalena.shutdowntimer;
}