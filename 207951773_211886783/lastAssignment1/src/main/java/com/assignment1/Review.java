package com.assignment1;
import com.google.gson.Gson;

public class Review {
    public String id;
    public String link;
    public String title;
    public String text;
    public int rating;
    public String author;
    public String date;

    public Review(){

    }

    public Review(String id, String link, String title, String text, int rating, String author, String date){
        this.id = id;
        this.link = link;
        this.title = title;
        this.text = text;
        this.rating =  rating;
        this.author = author;
        this.date = date;
    }

    public String toString()
    {
        return new Gson().toJson(this);
    }
}
