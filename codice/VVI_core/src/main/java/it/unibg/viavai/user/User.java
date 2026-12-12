package it.unibg.viavai.user;

import java.util.*;

/**
 * 
 */
public class User {

    /**
     * Default constructor
     */
    public User() {
    }

    /**
     * 
     */
    private Long id;

    /**
     * 
     */
    private String firstName;

    /**
     * 
     */
    private String lastName;

    /**
     * 
     */
    private String email;

    /**
     * 
     */
    private String password;

    /**
     * @param role
     */
    public void setRole(Role role) {
        // TODO implement here
    }

    /**
     * @return
     */
    public boolean isDriver() {
        // TODO implement here
        return false;
    }

    /**
     * @return
     */
    public boolean isPassenger() {
        // TODO implement here
        return false;
    }

}