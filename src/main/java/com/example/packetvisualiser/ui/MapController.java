package com.example.packetvisualiser.ui;

import com.example.packetvisualiser.engine.MyLocation;
import com.example.packetvisualiser.engine.StatsAggregator;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.util.Duration;

import java.util.List;
import java.util.stream.Collectors;

public class MapController {

    @FXML private WebView mapWebView;
    private WebEngine engine;

    @FXML
    public void initialize() {
        engine = mapWebView.getEngine();

        mapWebView.widthProperty().addListener((obs, old, nw) -> fitMap());
        mapWebView.heightProperty().addListener((obs, old, nw) -> fitMap());

        MyLocation.resolve();

        String url = getClass().getResource("/html/map.html").toExternalForm();
        engine.load(url);

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                fitMap();
                startLiveRefresh();
            }
        });
    }

    private void startLiveRefresh() {
        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(15), e -> refreshLines()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void refreshLines() {
        List<StatsAggregator.DestPoint> points = StatsAggregator.getDestPoints();
        double ourLat = MyLocation.getLat();
        double ourLon = MyLocation.getLon();

        String json = points.stream()
                .map(p -> String.format("{\"lat\":%f,\"lon\":%f,\"riskType\":\"%s\",\"activity\":\"%s\",\"ip\":\"%s\",\"count\":%d}",
                        p.lat, p.lon, p.riskType, jsStr(p.activity), p.ip, p.count))
                .collect(Collectors.joining(",", "[", "]"));

        engine.executeScript(String.format("updateLines(%f, %f, %s)", ourLat, ourLon, json));
    }

    private String jsStr(String s) {
        return s.replace("'", "\\'").replace("\"", "\\\"");
    }

    private void fitMap() {
        if (engine.getLoadWorker().getState() == javafx.concurrent.Worker.State.SUCCEEDED) {
            engine.executeScript("if(map){var el=document.getElementById('map');el.style.width=window.innerWidth+'px';el.style.height=window.innerHeight+'px';map.invalidateSize();}");
        }
    }
}
