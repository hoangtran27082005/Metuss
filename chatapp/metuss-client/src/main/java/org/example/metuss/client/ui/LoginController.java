package org.example.metuss.client.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.metuss.client.ClientMain;
import org.example.metuss.client.ClientRMI;
import org.example.metuss.shared.models.User;
import org.example.metuss.utils.LoggerUtil;
import org.slf4j.Logger;

import java.io.IOException;

public class LoginController {
    private static final Logger logger = LoggerUtil.getLogger(LoginController.class);
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    @FXML
    private Button registerButton;
    
    private ClientRMI clientRMI;
    
    @FXML
    public void initialize() {
        clientRMI = ClientMain.getClientRMI();
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        logger.info("Login button clicked for user: {}", username);
        
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thông báo", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }

        // Khóa nút và hiện trạng thái trong lúc đăng nhập để tránh bấm liên tục
        loginButton.setDisable(true);
        registerButton.setDisable(true);
        String oldButtonText = loginButton.getText();
        loginButton.setText("Đang đăng nhập...");
        
        new Thread(() -> {
            try {
                User user = clientRMI.login(username, password);
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    registerButton.setDisable(false);
                    loginButton.setText(oldButtonText);
                    
                    if (user != null) {
                        logger.info("User logged in: {}", username);
                        openChatWindow(user);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Lỗi đăng nhập", "Tên đăng nhập hoặc mật khẩu không đúng!");
                    }
                });
            } catch (Exception e) {
                logger.error("Login failed", e);
                Platform.runLater(() -> {
                    loginButton.setDisable(false);
                    registerButton.setDisable(false);
                    loginButton.setText(oldButtonText);
                    showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kết nối đến server: " + e.getMessage());
                });
            }
        }).start();
    }
    
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thông báo", "Vui lòng nhập đầy đủ thông tin!");
            return;
        }
        
        if (password.length() < 6) {
            showAlert(Alert.AlertType.WARNING, "Thông báo", "Mật khẩu phải có ít nhất 6 ký tự!");
            return;
        }
        
        try {
            User newUser = new User(username, password, username + "@example.com", username);
            boolean success = clientRMI.register(newUser);
            if (success) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đăng ký thành công! Vui lòng đăng nhập.");
                passwordField.clear();
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi đăng ký", "Tên đăng nhập hoặc email đã tồn tại! Vui lòng chọn tên khác.");
            }
        } catch (Exception e) {
            logger.error("Registration failed", e);
            String errorMessage = e.getMessage();
            if (errorMessage != null && errorMessage.contains("Duplicate entry")) {
                showAlert(Alert.AlertType.ERROR, "Lỗi đăng ký", "Tên đăng nhập hoặc email đã tồn tại! Vui lòng chọn tên khác.");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể kết nối đến server: " + (errorMessage != null ? errorMessage : "Unknown error"));
            }
        }
    }
    
    private void openChatWindow(User user) {
        try {
            long start = System.currentTimeMillis();
            logger.info("Opening chat window for user {}...", user.getUsername());

            Stage currentStage = (Stage) loginButton.getScene().getWindow();
            
            long beforeLoad = System.currentTimeMillis();
            logger.debug("Loading chat.fxml FXML...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/metuss/client/ui/chat.fxml"));
            Parent root = loader.load();
            long afterLoad = System.currentTimeMillis();
            logger.info("chat.fxml loaded in {} ms", (afterLoad - beforeLoad));
            
            ChatController chatController = loader.getController();
            long beforeSetUser = System.currentTimeMillis();
            chatController.setCurrentUser(user);
            long afterSetUser = System.currentTimeMillis();
            logger.info("setCurrentUser completed in {} ms", (afterSetUser - beforeSetUser));
            
            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            
            Stage chatStage = new Stage();
            chatStage.setTitle("Metuss - " + user.getUsername());
            chatStage.setScene(scene);
            chatStage.setOnCloseRequest(e -> {
                try {
                    clientRMI.updateUserStatus(User.UserStatus.OFFLINE);
                    clientRMI.unregisterCallbacks();
                } catch (Exception ex) {
                    logger.error("Failed to update status on close", ex);
                }
            });
            
            long beforeShow = System.currentTimeMillis();
            chatStage.show();
            long afterShow = System.currentTimeMillis();
            logger.info("chatStage.show() completed in {} ms", (afterShow - beforeShow));
            logger.info("Total time to open chat window: {} ms", (afterShow - start));

            currentStage.close();
        } catch (IOException e) {
            logger.error("Failed to open chat window", e);
            showAlert(Alert.AlertType.ERROR, "Lỗi", "Không thể mở cửa sổ chat: " + e.getMessage());
        }
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
