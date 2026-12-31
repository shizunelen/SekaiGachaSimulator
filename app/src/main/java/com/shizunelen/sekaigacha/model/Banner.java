package com.shizunelen.sekaigacha.model;

import java.util.List;

public class Banner {

    private String bannerId;
    private String bannerName;

    private int singleCost;
    private int tenPullCost;

    private int twoStarRate;
    private int threeStarRate;
    private int birthdayRate;

    private List<Card> twoStarCards;
    private List<Card> threeStarCards;
    private List<Card> birthdayCards;

    private boolean guaranteedThreeStar;

    public Banner(String bannerId, String bannerName,
                  int singleCost, int tenPullCost,
                  int twoStarRate, int threeStarRate,
                  int birthdayRate,
                  List<Card> twoStarCards,
                  List<Card> threeStarCards,
                  List<Card> birthdayCards,
                  boolean guaranteedThreeStar) {

        this.bannerId = bannerId;
        this.bannerName = bannerName;

        this.singleCost = singleCost;
        this.tenPullCost = tenPullCost;

        this.twoStarRate = twoStarRate;
        this.threeStarRate = threeStarRate;
        this.birthdayRate = birthdayRate;

        this.twoStarCards = twoStarCards;
        this.threeStarCards = threeStarCards;
        this.birthdayCards = birthdayCards;

        this.guaranteedThreeStar = guaranteedThreeStar;
    }

    public String getBannerId() {
        return bannerId;
    }

    public String getBannerName() {
        return bannerName;
    }

    public int getSingleCost() {
        return singleCost;
    }

    public int getTenPullCost() {
        return tenPullCost;
    }

    public int getTwoStarRate() {
        return twoStarRate;
    }

    public int getThreeStarRate() {
        return threeStarRate;
    }

    public int getBirthdayRate() {
        return birthdayRate;
    }

    public List<Card> getTwoStarCards() {
        return twoStarCards;
    }

    public List<Card> getThreeStarCards() {
        return threeStarCards;
    }

    public List<Card> getBirthdayCards() {
        return birthdayCards;
    }

    public boolean hasGuaranteedThreeStar() {
        return guaranteedThreeStar;
    }
}