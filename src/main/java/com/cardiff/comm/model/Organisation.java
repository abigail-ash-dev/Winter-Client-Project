package com.cardiff.comm.model;

import java.util.List;

public class Organisation {
    //Attributes
    private String id;
    private String name;

    //for the coordinates
    private int x;
    private int y;

    //List of Sub categories
    private List<String> subCategories;

    //Constructor
    public Organisation(String id, String name, int x, int y, List<String> subCategories) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
        this.subCategories = subCategories;
    }

    //Getters
    public String getId() {return id;}
    public String getName() {return name;}
    public int getX() {return x;}
    public int getY() {return y;}
    public List<String> getSubCategories() {return subCategories;}
}
