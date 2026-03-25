package jdpc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class JDBCComanned  implements CommandLineRunner {
    @Autowired
    private CourseJdbcRepository rep;
    @Override
    public void run(String... args) throws Exception {
        rep.insert();
    }
}
