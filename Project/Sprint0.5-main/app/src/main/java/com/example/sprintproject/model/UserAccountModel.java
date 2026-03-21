package com.example.sprintproject.model;

public class UserAccountModel {
    private static UserAccountModel userAccountModelInstance;

    private String email;
    private String userName;
    private String password;
    private String userId;
    private boolean isAdmin;

    public UserAccountModel() { }

    public UserAccountModel(String email, String password, String userId,
                            String userName, boolean isAdmin) {
        this.email = email;
        this.password = password;
        this.userId = userId;
        this.userName = userName;
        this.isAdmin = isAdmin;
    }

    public static synchronized UserAccountModel getInstance() {
        if (userAccountModelInstance == null) {
            synchronized (UserAccountModel.class) {
                if (userAccountModelInstance == null) {
                    userAccountModelInstance = new UserAccountModel();
                }
            }
        }
        return userAccountModelInstance;
    }

    public static void setCurrentUser(String email, String password,
                                      String userId, String userName,
                                      boolean isAdmin) {
        UserAccountModel user = getInstance();
        user.email = email;
        user.password = password;
        user.userId = userId;
        user.userName = userName;
        user.isAdmin = isAdmin;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return userName;
    }

    public String getPassword() {
        return password;
    }

    public String getUserId() {
        return userId;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUsername(String userName) {
        this.userName = userName;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
    }
}
