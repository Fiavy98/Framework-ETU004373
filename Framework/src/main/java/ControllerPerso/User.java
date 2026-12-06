package ControllerPerso;

import java.util.List;

public class User {
    private final String nom;
    private final List<String> roles;
    private final int id;
    private final String email;

    public User(String nom, List<String> roles) { this(nom, roles, 0, ""); }
    public User(String nom, List<String> roles, int id, String email) {
        this.nom = nom; this.roles = roles; this.id = id; this.email = email;
    }
    public String getNom() { return nom; }
    public List<String> getRoles() { return roles; }
    public int getId() { return id; }
    public String getEmail() { return email; }
    public boolean hasRole(String role) { return roles != null && roles.contains(role); }
}
