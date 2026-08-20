package com.pygc.manage.domain;

public class RouteStep {

    private String name;
    private String tip;

    public RouteStep() {
    }

    public RouteStep(String name, String tip) {
        this.name = name;
        this.tip = tip;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTip() {
        return tip;
    }

    public void setTip(String tip) {
        this.tip = tip;
    }
}
