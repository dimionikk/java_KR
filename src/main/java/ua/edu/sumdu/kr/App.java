package ua.edu.sumdu.kr;

import javafx.application.Application;
import javafx.stage.Stage;
import ua.edu.sumdu.kr.dao.Database;
import ua.edu.sumdu.kr.ui.LoginWindow;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        new LoginWindow().show(stage);
    }

    @Override
    public void stop() throws Exception {
        Database.close();
    }
}