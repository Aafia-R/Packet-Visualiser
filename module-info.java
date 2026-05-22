module com.example.packetvisualiser {
    // 1. Requirements (The libraries we are using)
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web; // For the Map WebView
    requires org.pcap4j.core;
    requires org.slf4j;
    requires org.slf4j.simple;
    requires org.controlsfx.controls;
    requires org.kordamp.ikonli.javafx;
    requires eu.hansolo.tilesfx;

    // 2. Permissions for the MAIN package (The room where HelloApplication is)
    // This gives JavaFX permission to launch your app
    exports com.example.packetvisualiser;
    opens com.example.packetvisualiser to javafx.graphics, javafx.fxml;

    // 3. Permissions for the UI package (Where your Controllers live)
    // This allows the FXML files to talk to your Java Controller classes
    opens com.example.packetvisualiser.ui to javafx.fxml;
    exports com.example.packetvisualiser.ui;

    // 4. Permissions for the ENGINE package (So the UI can see the NetworkEvents)
    opens com.example.packetvisualiser.engine to javafx.base;
    exports com.example.packetvisualiser.engine;
}
