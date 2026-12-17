
module final_fall2026_TamanaTokhi {

    requires javafx.controls;
    requires javafx.graphics;
    requires java.sql;

    exports application;
    opens application to javafx.base, javafx.graphics;

}
