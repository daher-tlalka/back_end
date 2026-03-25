package com.daher.web.service.restful_web_services.Controllers.User;

import com.daher.web.service.restful_web_services.model.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class UserDaoService {
    private static List<User> users = new ArrayList<>();
    static {
        users.add(new User(1, "adam", LocalDate.now().minusYears(30)));
        users.add(new User(2, "ali", LocalDate.now().minusYears(25)));
        users.add(new User(3, "daher", LocalDate.now().minusYears(43)));
    }
    public List<User> findAll(){
        return users;
    }
    public User save(User user){
        users.add(user);
        return user;
    };
    public User findOne(int id){
        for(User u : users){
            if(u.getId() == id) return u;
        }
        return null;
    };

    public void deleteOne(int id) {
        for(int i = 0; i < users.size(); i++){
            User u = users.get(i);
            if(u.getId() == id) {
                users.remove(i);
            }
        }
    }
}
