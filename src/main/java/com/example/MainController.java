package com.example;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.input.DragEvent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

public class MainController {

    @FXML private Label dropZone;
    @FXML private ListView<String> resultList;

    private final ObservableList<String> results = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        resultList.setItems(results);
    }

    @FXML
    private void onDragOver(DragEvent event) {
        if (event.getGestureSource() != dropZone && event.getDragboard().hasFiles()) {
            event.acceptTransferModes(TransferMode.COPY);
        }
        event.consume();
    }

    @FXML
    private void onDragDropped(DragEvent event) {
        Dragboard db = event.getDragboard();
        boolean success = false;
        if (db.hasFiles()) {
            renameBatch(db.getFiles());
            success = true;
        }
        event.setDropCompleted(success);
        event.consume();
    }

    private void renameBatch(List<File> dropped) {
        List<File> files = new ArrayList<>();
        for (File f : dropped) {
            if (f.isFile()) {
                files.add(f);
            }
        }
        if (files.isEmpty()) return;

        files.sort((a, b) -> String.CASE_INSENSITIVE_ORDER.compare(a.getName(), b.getName()));

        String uuid8 = UUID.randomUUID().toString().substring(0, 8);
        int width = Math.max(3, String.valueOf(files.size()).length());
        String seqFormat = "%0" + width + "d";

        for (int i = 0; i < files.size(); i++) {
            File src = files.get(i);
            String ext = extensionOf(src.getName());
            String seq = String.format(seqFormat, i + 1);
            String newName = ext.isEmpty()
                    ? uuid8 + "_" + seq
                    : uuid8 + "_" + seq + "." + ext;
            Path srcPath = src.toPath();
            Path dstPath = srcPath.resolveSibling(newName);
            try {
                Files.move(srcPath, dstPath);
                results.add(src.getName() + " → " + newName);
            } catch (FileAlreadyExistsException e) {
                results.add(src.getName() + " ✗ 既に同名ファイルが存在します: " + newName);
            } catch (IOException e) {
                results.add(src.getName() + " ✗ " + e.getMessage());
            }
        }
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot <= 0 || dot == name.length() - 1) return "";
        return name.substring(dot + 1);
    }
}
