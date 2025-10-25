package com.ebg.ui;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import java.net.URL;
import java.util.*;

public class UserManagementController implements Initializable {
    
    @FXML private TextField searchField;
    @FXML private ComboBox<String> roleFilterComboBox;
    @FXML private TableView<UserData> usersTable;
    @FXML private Label statusLabel;
    
    // Table columns
    @FXML private TableColumn<UserData, String> userIdColumn;
    @FXML private TableColumn<UserData, String> usernameColumn;
    @FXML private TableColumn<UserData, String> emailColumn;
    @FXML private TableColumn<UserData, String> roleColumn;
    @FXML private TableColumn<UserData, String> statusColumn;
    @FXML private TableColumn<UserData, String> lastLoginColumn;
    @FXML private TableColumn<UserData, String> actionsColumn;
    
    // Service will be initialized when needed
    // private AuthService authService;
    private ObservableList<UserData> allUsers;
    private ObservableList<UserData> filteredUsers;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("👤 User Management Controller initialized");
        
        // Initialize service (service will be used when needed)
        // authService = new AuthService();
        
        // Set default values
        roleFilterComboBox.setValue("All Roles");
        
        // Initialize table columns
        initializeTableColumns();
        
        // Load initial data
        loadUsers();
        
        statusLabel.setText("User management loaded successfully");
    }
    
    private void initializeTableColumns() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(new PropertyValueFactory<>("role"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        lastLoginColumn.setCellValueFactory(new PropertyValueFactory<>("lastLogin"));
        actionsColumn.setCellValueFactory(new PropertyValueFactory<>("actions"));
        
        // Set up action buttons in the actions column
        actionsColumn.setCellFactory(column -> new TableCell<UserData, String>() {
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("🗑️");
            private final Button viewBtn = new Button("👁️");
            
            {
                editBtn.setStyle("-fx-background-color: #ff9800; -fx-text-fill: white; -fx-padding: 2 8;");
                deleteBtn.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-padding: 2 8;");
                viewBtn.setStyle("-fx-background-color: #2196f3; -fx-text-fill: white; -fx-padding: 2 8;");
                
                editBtn.setOnAction(e -> editUser(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> deleteUser(getTableView().getItems().get(getIndex())));
                viewBtn.setOnAction(e -> viewUser(getTableView().getItems().get(getIndex())));
            }
            
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(5);
                    hbox.getChildren().addAll(editBtn, deleteBtn, viewBtn);
                    setGraphic(hbox);
                }
            }
        });
    }
    
    @FXML
    private void onAddUser(ActionEvent event) {
        System.out.println("➕ Add User button clicked");
        showAddUserDialog();
    }
    
    @FXML
    private void onEditUser(ActionEvent event) {
        UserData selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("No Selection", "Please select a user to edit");
            return;
        }
        System.out.println("✏️ Edit User: " + selectedUser.getUsername());
        showEditUserDialog(selectedUser);
    }
    
    @FXML
    private void onDeleteUser(ActionEvent event) {
        UserData selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("No Selection", "Please select a user to delete");
            return;
        }
        System.out.println("🗑️ Delete User: " + selectedUser.getUsername());
        confirmDeleteUser(selectedUser);
    }
    
    @FXML
    private void onResetPassword(ActionEvent event) {
        UserData selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("No Selection", "Please select a user to reset password");
            return;
        }
        System.out.println("🔒 Reset Password for: " + selectedUser.getUsername());
        resetUserPassword(selectedUser);
    }
    
    @FXML
    private void onViewDetails(ActionEvent event) {
        UserData selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert("No Selection", "Please select a user to view details");
            return;
        }
        System.out.println("👁️ View Details: " + selectedUser.getUsername());
        viewUser(selectedUser);
    }
    
    @FXML
    private void onSearch(ActionEvent event) {
        String searchTerm = searchField.getText().trim().toLowerCase();
        String roleFilter = roleFilterComboBox.getValue();
        
        System.out.println("🔍 Searching for: " + searchTerm + " in role: " + roleFilter);
        filterUsers(searchTerm, roleFilter);
    }
    
    @FXML
    private void onClearSearch(ActionEvent event) {
        searchField.clear();
        roleFilterComboBox.setValue("All Roles");
        usersTable.setItems(allUsers);
        statusLabel.setText("Search cleared - showing all users");
    }
    
    @FXML
    private void onRefresh(ActionEvent event) {
        System.out.println("🔄 Refreshing user list");
        loadUsers();
        statusLabel.setText("User list refreshed");
    }
    
    @FXML
    private void onClose(ActionEvent event) {
        System.out.println("❌ Closing user management window");
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
    
    private void loadUsers() {
        try {
            allUsers = FXCollections.observableArrayList();
            
            // Add sample user data
            allUsers.add(new UserData("U001", "admin", "admin@ebg.com", "Admin", "Active", "2024-01-15 10:30"));
            allUsers.add(new UserData("U002", "john_smith", "john@email.com", "Consumer", "Active", "2024-01-14 15:45"));
            allUsers.add(new UserData("U003", "jane_doe", "jane@email.com", "Consumer", "Active", "2024-01-13 09:20"));
            allUsers.add(new UserData("U004", "bob_johnson", "bob@email.com", "Consumer", "Inactive", "2024-01-10 14:15"));
            allUsers.add(new UserData("U005", "operator1", "op1@ebg.com", "Operator", "Active", "2024-01-15 08:00"));
            allUsers.add(new UserData("U006", "alice_brown", "alice@email.com", "Consumer", "Active", "2024-01-12 16:30"));
            allUsers.add(new UserData("U007", "charlie_wilson", "charlie@email.com", "Consumer", "Active", "2024-01-11 11:45"));
            
            usersTable.setItems(allUsers);
            statusLabel.setText("Loaded " + allUsers.size() + " users");
            
        } catch (Exception e) {
            System.err.println("❌ Error loading users: " + e.getMessage());
            showAlert("Error", "Failed to load users: " + e.getMessage());
        }
    }
    
    private void filterUsers(String searchTerm, String roleFilter) {
        filteredUsers = FXCollections.observableArrayList();
        
        for (UserData user : allUsers) {
            boolean matchesSearch = searchTerm.isEmpty() || 
                user.getUsername().toLowerCase().contains(searchTerm) ||
                user.getEmail().toLowerCase().contains(searchTerm) ||
                user.getUserId().toLowerCase().contains(searchTerm);
            
            boolean matchesRole = roleFilter.equals("All Roles") || 
                user.getRole().equals(roleFilter);
            
            if (matchesSearch && matchesRole) {
                filteredUsers.add(user);
            }
        }
        
        usersTable.setItems(filteredUsers);
        statusLabel.setText("Found " + filteredUsers.size() + " users matching criteria");
    }
    
    private void showAddUserDialog() {
        // Create a simple dialog for adding users
        Dialog<UserData> dialog = new Dialog<>();
        dialog.setTitle("Add New User");
        dialog.setHeaderText("Enter user details");
        
        // Create form fields
        TextField usernameField = new TextField();
        TextField emailField = new TextField();
        ComboBox<String> roleComboBox = new ComboBox<>(FXCollections.observableArrayList("Admin", "Consumer", "Operator"));
        ComboBox<String> statusComboBox = new ComboBox<>(FXCollections.observableArrayList("Active", "Inactive"));
        
        // Set default values
        roleComboBox.setValue("Consumer");
        statusComboBox.setValue("Active");
        
        // Create form layout
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Username:"), 0, 0);
        grid.add(usernameField, 1, 0);
        grid.add(new Label("Email:"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Role:"), 0, 2);
        grid.add(roleComboBox, 1, 2);
        grid.add(new Label("Status:"), 0, 3);
        grid.add(statusComboBox, 1, 3);
        
        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        
        // Convert result to UserData
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                String userId = "U" + String.format("%03d", allUsers.size() + 1);
                return new UserData(userId, usernameField.getText(), emailField.getText(), 
                    roleComboBox.getValue(), statusComboBox.getValue(), "Never");
            }
            return null;
        });
        
        Optional<UserData> result = dialog.showAndWait();
        result.ifPresent(user -> {
            allUsers.add(user);
            usersTable.setItems(allUsers);
            statusLabel.setText("User added successfully: " + user.getUsername());
        });
    }
    
    private void showEditUserDialog(UserData user) {
        showAlert("Edit User", "Edit functionality for user: " + user.getUsername() + "\n\nThis feature will be implemented in the next update.");
    }
    
    private void confirmDeleteUser(UserData user) {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete User");
        confirmAlert.setHeaderText("Are you sure you want to delete this user?");
        confirmAlert.setContentText("User: " + user.getUsername() + " (" + user.getEmail() + ")");
        
        if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
            allUsers.remove(user);
            usersTable.setItems(allUsers);
            statusLabel.setText("User deleted: " + user.getUsername());
        }
    }
    
    private void resetUserPassword(UserData user) {
        showAlert("Reset Password", "Password reset for user: " + user.getUsername() + "\n\nA temporary password will be sent to: " + user.getEmail());
    }
    
    private void viewUser(UserData user) {
        showAlert("User Details", 
            "User ID: " + user.getUserId() + "\n" +
            "Username: " + user.getUsername() + "\n" +
            "Email: " + user.getEmail() + "\n" +
            "Role: " + user.getRole() + "\n" +
            "Status: " + user.getStatus() + "\n" +
            "Last Login: " + user.getLastLogin());
    }
    
    private void editUser(UserData user) {
        showEditUserDialog(user);
    }
    
    private void deleteUser(UserData user) {
        confirmDeleteUser(user);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Data class for table display
    public static class UserData {
        private String userId;
        private String username;
        private String email;
        private String role;
        private String status;
        private String lastLogin;
        private String actions;
        
        public UserData(String userId, String username, String email, String role, String status, String lastLogin) {
            this.userId = userId;
            this.username = username;
            this.email = email;
            this.role = role;
            this.status = status;
            this.lastLogin = lastLogin;
            this.actions = "Actions";
        }
        
        // Getters
        public String getUserId() { return userId; }
        public String getUsername() { return username; }
        public String getEmail() { return email; }
        public String getRole() { return role; }
        public String getStatus() { return status; }
        public String getLastLogin() { return lastLogin; }
        public String getActions() { return actions; }
    }
}
