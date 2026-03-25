package com.daher.web.service.restful_web_services.Controllers.User;

import com.daher.web.service.restful_web_services.model.User;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserResource {
    private UserDaoService userDaoService;
    public UserResource(UserDaoService userDaoService){
        this.userDaoService = userDaoService;
    }
    @GetMapping("/users")
    public List<User> retrieveAllUsers(){
        return userDaoService.findAll();
    }
    @GetMapping("/user/{id}")
    public User getUser(@PathVariable int id){
        User u =  userDaoService.findOne(id);
        if(u == null){
            throw new UnsupportedOperationException("id" + id);
        }
        return u;
    }
    @PostMapping("/user")
    public void addUser(@Valid @RequestBody User user){
        userDaoService.save(user);
    }
    @DeleteMapping ("/users/{id}")
    public void deleteUser(@PathVariable int id){
        userDaoService.deleteOne(id);
    }
}
