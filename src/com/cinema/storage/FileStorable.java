package com.cinema.storage;

import java.io.IOException;
import java.util.ArrayList;

public interface FileStorable<Entity> {
    // loads all objects from file
    ArrayList<Entity> loadAll() throws IOException;

    // saves one object to file
    void save(Entity item) throws IOException;

    // save a list of objects to file
    void saveAll(ArrayList<Entity> items) throws IOException;

    // overwrites the existing file with a list of objects
    void updateAll(ArrayList<Entity> items) throws IOException;
    // Important note: use updateAll for updating some value in file
    // making sure that only the ArrayList of objects in the service class
    // can be passed to updateAll, as it contains all the objects loaded on
    // starting the program and the objects added / modified during the run time
    // call the function whenever you modify / update any object value
}
