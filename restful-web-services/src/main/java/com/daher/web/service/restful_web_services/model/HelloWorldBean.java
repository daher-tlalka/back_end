package com.daher.web.service.restful_web_services.model;

public class HelloWorldBean {
    String message;
    public HelloWorldBean(String helloWorld) {
        this.message = helloWorld;
    }
    public String getMessage(){
        return message;
    }
    public void SetMessage(String m){
        this.message = m;
    }
    @Override
    public String toString(){
        return "HelloWorldBean[mesasge=" + message + "]";
    }
}
