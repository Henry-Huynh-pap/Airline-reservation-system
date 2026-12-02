package model;

public class User {
    private int userId;
    private String email;
    private String passwordHash;
    private Role userRoleType;

    public User(int userId, String email, String passwordHash, Role userRoleType){
        this.userId = userId;
        this.email = email;
        this.passwordHash = passwordHash;
        this.userRoleType = userRoleType;
    }

    public User(){

    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getUserRoleType() {
        return userRoleType;
    }

    public void setUserRoleType(Role userRoleType) {
        this.userRoleType = userRoleType;
    }
}
