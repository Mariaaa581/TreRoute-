package it.unibg.viavai.user;

import java.util.*;

/**
 * 
 */
public class PassengerRole extends Role {

    /**
     * Default constructor
     */
    public PassengerRole() {
    }

    /**
     * @return
     */
    public boolean canPublishRides() {
        // TODO implement here
        return false;
    }

    /**
     * @return
     */
    public boolean canBookRides() {
        // TODO implement here
        return false;
    }

    /**
     * @return
     */
    public abstract boolean canPublishRides();

    /**
     * @return
     */
    public abstract boolean canBookRides();

}