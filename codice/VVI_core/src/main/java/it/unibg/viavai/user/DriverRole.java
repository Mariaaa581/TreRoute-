package it.unibg.viavai.user;

import java.util.*;

/**
 * 
 */
public class DriverRole extends Role {

    /**
     * Default constructor
     */
    public DriverRole() {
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
     * @param vehicle
     */
    public void addVehicle(Vehicle vehicle) {
        // TODO implement here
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