package com.assignment1;
import com.google.gson.Gson;

public class WorkerReview {
    public String id; // Review id
    public String bucket; // bucket that contains the file
    public String filePath; // the file
    public int place;
    public String queueurl;

    public WorkerReview(){

    }

    public WorkerReview(String id, String bucket, String filePath, int place, String queue){
        this.id = id;
        this.bucket = bucket;
        this.filePath = filePath;
        this.place = place;
        this.queueurl = queue;
    }

    public String toString()
    {
        return new Gson().toJson(this);
    }
}
