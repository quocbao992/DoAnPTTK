package vn.doan.dto.request;

public class ChangePasswordRequest {
    private String presentPassword;
    private String newPassword;
    private String confirmPassword;

    public ChangePasswordRequest(){}
    
    public ChangePasswordRequest(String presentPassword, String newPassword, String confirmPassword) {
        this.presentPassword = presentPassword;
        this.newPassword = newPassword;
        this.confirmPassword = confirmPassword;
    }
    public String getPresentPassword() {
        return presentPassword;
    }
    public void setPresentPassword(String presentPassword) {
        this.presentPassword = presentPassword;
    }
    public String getNewPassword() {
        return newPassword;
    }
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
    public String getConfirmPassword() {
        return confirmPassword;
    }
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    
}
