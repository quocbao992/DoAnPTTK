package vn.doan.dto.request;

public class PackageRequest {
    private String name;
    private String descrioption;
    private long price;
    private long durationInDays;
    public PackageRequest(String name, String descrioption, long price, long durationInDays) {
        this.name = name;
        this.descrioption = descrioption;
        this.price = price;
        this.durationInDays = durationInDays;
    }
    public PackageRequest() {
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDescrioption() {
        return descrioption;
    }
    public void setDescrioption(String descrioption) {
        this.descrioption = descrioption;
    }
    public long getPrice() {
        return price;
    }
    public void setPrice(long price) {
        this.price = price;
    }
    public long getDurationInDays() {
        return durationInDays;
    }
    public void setDurationInDays(long durationInDays) {
        this.durationInDays = durationInDays;
    }

    
}
