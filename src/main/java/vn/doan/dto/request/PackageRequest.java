package vn.doan.dto.request;

public class PackageRequest {
    private String name;
    private String descrioption;
    private Long price;
    private Long durationInDays;
    public PackageRequest(String name, String descrioption, Long price, Long durationInDays) {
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
    public String getDescription() {
        return descrioption;
    }
    public void setDescription(String description) {
        this.descrioption = description;
    }
    public Long getPrice() {
        return price;
    }
    public void setPrice(Long price) {
        this.price = price;
    }
    public Long getDurationInDays() {
        return durationInDays;
    }
    public void setDurationInDays(Long durationInDays) {
        this.durationInDays = durationInDays;
    }

    
}
