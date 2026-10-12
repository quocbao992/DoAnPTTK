package vn.doan.dto.response;

import vn.doan.domain.Package;

public class PackageResponse {

    private String id;
    private String name;
    private String description;
    private long durationInDays;
    private long price;
    private boolean status;

    public PackageResponse(String id,String name,String description,long durationInDays,long price,boolean status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.durationInDays = durationInDays;
        this.price = price;
        this.status = status;
    }

    public PackageResponse(Package pac) {
        this.id = pac.getId();
        this.name = pac.getName();
        this.description = pac.getDescription();
        this.durationInDays = pac.getDurationInDays();
        this.price = pac.getPrice();
        this.status = pac.isActive();
    }


    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public long getDurationInDays() {
        return durationInDays;
    }

    public long getPrice() {
        return price;
    }

    public boolean isStatus() {
        return status;
    }
}