package clinic;

public class Session {
    private String userEmail;
    private boolean loggedIn;

    public boolean login(String email, String password) {
        if (email != null) {
            String trimmed = email.trim();
            boolean validEmail = !trimmed.isEmpty() && trimmed.contains("@") && trimmed.contains(".");
            boolean validPassword = password != null && password.length() >= 8;
            if (validEmail && validPassword) {
                this.userEmail = trimmed;
                this.loggedIn = true;
                return true;
            }
        }
        return false;
    }

    public void logout() {
        this.userEmail = null;
        this.loggedIn = false;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    public String getUserEmail() {
        return userEmail;
    }
}
