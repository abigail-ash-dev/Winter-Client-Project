package com.cardiff.comm.model;

public class SubCategory {
    //Attributes
    private String id;
    private String name;

    //for the coordinates
    private int x;
    private int y;

    //Constructor
    public SubCategory(String id, String name, int x, int y) {
        this.id = id;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    //Getters
    public String getId() {return id;}
    public String getName() {return name;}
    public int getX() {return x;}
    public int getY() {return y;}
}
