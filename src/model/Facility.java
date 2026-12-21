package model;

public class Facility {

    private String facilityId;
    private String name;
    private String type;        // GP Surgery or Hospital
    private String address;
    private String postcode;
    private String phone;
    private String email;

    public Facility(
            String facilityId,
            String name,
            String type,
            String address,
            String postcode,
            String phone,
            String email
    ) {
        this.facilityId = facilityId;
        this.name = name;
        this.type = type;
        this.address = address;
        this.postcode = postcode;
        this.phone = phone;
        this.email = email;
    }

    public String getFacilityId() { return facilityId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getAddress() { return address; }
    public String getPostcode() { return postcode; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
}