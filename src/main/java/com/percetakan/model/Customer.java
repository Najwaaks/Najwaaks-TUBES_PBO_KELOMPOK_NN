package com.percetakan.model;

// class
public class Customer {
    // visibility
    private int idCustomer;
    private String name;
    private String email;
    private String password;
    
    public Customer() {}
    
    // constructor
    public Customer(int idCustomer, String name, String email, String password) { 
        // this
        this.idCustomer = idCustomer;
        this.name = name;
        this.email = email;
        this.password = password;
    }
    
    // Getters and Setters
    public int getIdCustomer() { return idCustomer; }
    public void setIdCustomer(int idCustomer) { this.idCustomer = idCustomer; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    @Override
    public String toString() {
        return name + " (" + email + ")";
    }
}