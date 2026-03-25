package com.daher.web.service.restful_web_services.Controllers;

import com.daher.web.service.restful_web_services.model.HelloWorldBean;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
public class HelloWorldCOntroller {
    private MessageSource messageSource;
    public HelloWorldCOntroller(MessageSource messageSource){
        this.messageSource = messageSource;
    }
    @GetMapping( path= "/hello-world")
    public String helloWorld(){
        return "Hello World1";
    }

    @GetMapping("/hello-world-bean")
    public HelloWorldBean helloWorldBean(){
        return new HelloWorldBean("hello World");
    }
    @GetMapping( path= "/hello-world-international")
    public String helloWorldInternational(){
        Locale locale = LocaleContextHolder.getLocale();
        return  messageSource.getMessage("good.morning.message", null, "Defualt", locale);

    }

}
