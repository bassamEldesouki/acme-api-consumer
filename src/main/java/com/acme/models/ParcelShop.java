package com.acme.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "parcelShops")
public class ParcelShop {

    @Id private String id;
    private String name;
    private String type;
    private Double latitude;
    private Double longitude;
    private String carrier;
    private String addressLine1;
    private String postCode;
    private String city;
    private String country;
    private List<OpeningTime> openingTimes;
    private String carrierData;
}