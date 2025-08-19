package com.ticketing.model;

public enum Application {


    ERP ("ERP"),
    WebApplication ("WebApplication"),
    Infrastructure ("Infrastructure"),
    DB ("DB");

    private final String name;

    Application(String name) {this.name = name;}

    public String getName() {return name;}
	
}
