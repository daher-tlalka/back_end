package com.assignment1;
import com.google.gson.Gson;

public class TheSQSMassages {

    public boolean terminate;
    public int NMassges;
    public String bucket;
    public String queueUrl;
    public int numberInputs;

    public TheSQSMassages(){
        
    }

    public TheSQSMassages(String queueUrl, String bucket, int numberInputs, int NMassges, Boolean terminate)
    {
        this.queueUrl = queueUrl;
        this.terminate = terminate;
        this.bucket = bucket;
        this.NMassges = NMassges;
        this.numberInputs = numberInputs;
    }

    public String toString()
    {
        return new Gson().toJson(this);
    }
}
