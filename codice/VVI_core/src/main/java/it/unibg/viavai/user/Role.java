package it.unibg.viavai.user;

import java.util.*;

/**
 * 
 */
public abstract class Role {

    /**
     * Default constructor
     */
    public Role() {
    }

    /**
     * 
     */
    private Long id;

    /**
     * @return
     */
    public abstract boolean canPublishRides();

    /**
     * @return
     */
    public abstract boolean canBookRides();

}