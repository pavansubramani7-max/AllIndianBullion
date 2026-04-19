package com.aib.allindianbullion.data.model;

import java.util.Arrays;
import java.util.List;

public class Dealer {
    public String id, name, address, phone, area, city;
    public double lat, lng, rating;
    public boolean isOpen;
    public List<String> services;

    public Dealer(String id, String name, String address, String phone,
                  String area, String city, double lat, double lng,
                  double rating, boolean isOpen, String... services) {
        this.id = id; this.name = name; this.address = address;
        this.phone = phone; this.area = area; this.city = city;
        this.lat = lat; this.lng = lng; this.rating = rating;
        this.isOpen = isOpen;
        this.services = Arrays.asList(services);
    }

    public static List<Dealer> getSampleDealers() {
        return Arrays.asList(
            new Dealer("d1","Zaveri Bazaar Bullion","Zaveri Bazaar, Mumbai – 400002","+912223420000","Zaveri Bazaar","Mumbai",18.9388,72.8354,4.7,true,"Gold Trading","Silver","Hallmarking","Loans"),
            new Dealer("d2","Chandni Chowk Gold House","Chandni Chowk, Delhi – 110006","+911123950000","Chandni Chowk","Delhi",28.6544,77.2167,4.5,true,"Gold Trading","Silver","Jewellery Valuation"),
            new Dealer("d3","Manek Chowk Bullion","Manek Chowk, Ahmedabad – 380001","+917925500000","Manek Chowk","Ahmedabad",23.0225,72.5714,4.6,true,"Gold Trading","Silver","Hallmarking"),
            new Dealer("d4","T. Nagar Gold Centre","T. Nagar, Chennai – 600017","+914424340000","T. Nagar","Chennai",13.0827,80.2707,4.8,true,"Gold Trading","Silver","Hallmarking","Loans"),
            new Dealer("d5","Bowbazar Bullion House","Bowbazar, Kolkata – 700012","+913322360000","Bowbazar","Kolkata",22.5726,88.3639,4.4,false,"Gold Trading","Silver"),
            new Dealer("d6","Johari Bazaar Gems","Johari Bazaar, Jaipur – 302003","+911412560000","Johari Bazaar","Jaipur",26.9124,75.7873,4.6,true,"Gold Trading","Silver","Jewellery Valuation","Hallmarking"),
            new Dealer("d7","S.V. Road Bullion","S.V. Road, Bangalore – 560001","+918022220000","S.V. Road","Bangalore",12.9716,77.5946,4.3,true,"Gold Trading","Silver","Loans"),
            new Dealer("d8","Sultan Bazaar Gold Mart","Sultan Bazaar, Hyderabad – 500095","+914024450000","Sultan Bazaar","Hyderabad",17.3850,78.4867,4.5,true,"Gold Trading","Silver","Hallmarking")
        );
    }
}
