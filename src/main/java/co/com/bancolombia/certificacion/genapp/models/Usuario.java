package co.com.bancolombia.certificacion.genapp.models;

public final class Usuario {

    private final String username;
    private final String password;
    private final String rol;

    public Usuario(String username, String password, String rol) {
        this.username = username;
        this.password = password;
        this.rol      = rol;
    }

    public String username() { return username; }
    public String password() { return password; }
    public String rol()      { return rol;      }

    public static Usuario fromEnv() {
        String user = System.getenv("AUTOMATION_USERNAME");
        String pass = System.getenv("AUTOMATION_PASSWORD");
        if (user == null || user.isEmpty()) {
            user = System.getProperty("AUTOMATION_USERNAME", "");
        }
        if (pass == null || pass.isEmpty()) {
            pass = System.getProperty("AUTOMATION_PASSWORD", "");
        }
        return new Usuario(user, pass, "automatizacion");
    }
}
