package com.assignment1;
import com.google.gson.Gson;

public class TheSentiment {
    public String reviewId;
    public int sentiment;
    public String entity;
    public String input;

    public TheSentiment(){

    }

    public TheSentiment(String reviewId, int sentiment, String entity, String input){
        this.reviewId = reviewId;
        this.sentiment = sentiment;
        this.entity = entity;
        this.input = input;
    }

    public String toString(){
        return new Gson().toJson(this);
    }
}
