package com.percetakan.util;

import com.percetakan.model.Customer;
import com.percetakan.model.Admin;

public class SessionManager {
    private static SessionManager instance;
    private Customer currentCustomer;
    private Admin currentAdmin;
    private boolean isLoggedIn;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void loginCustomer(Customer customer) {
        this.currentCustomer = customer;
        this.currentAdmin = null;
        this.isLoggedIn = true;
    }
    
    public void loginAdmin(Admin admin) {
        this.currentAdmin = admin;
        this.currentCustomer = null;
        this.isLoggedIn = true;
    }
    
    public void logout() {
        this.currentCustomer = null;
        this.currentAdmin = null;
        this.isLoggedIn = false;
    }
    
    public boolean isLoggedIn() {
        return isLoggedIn;
    }
    
    public boolean isCustomer() {
        return currentCustomer != null;
    }
    
    public boolean isAdmin() {
        return currentAdmin != null;
    }
    
    public Customer getCurrentCustomer() {
        return currentCustomer;
    }
    
    public Admin getCurrentAdmin() {
        return currentAdmin;
    }
    
    public int getCurrentUserId() {
        if (isCustomer()) {
            return currentCustomer.getIdCustomer();
        } else if (isAdmin()) {
            return currentAdmin.getIdAdmin();
        }
        return -1;
    }
    
    public String getCurrentUserName() {
        if (isCustomer()) {
            return currentCustomer.getName();
        } else if (isAdmin()) {
            return currentAdmin.getUsername();
        }
        return "Guest";
    }
}