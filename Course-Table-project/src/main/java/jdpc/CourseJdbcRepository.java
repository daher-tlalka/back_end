package jdpc;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CourseJdbcRepository {
    private JdbcTemplate spring;
    private static String INSERT_QUERY =
            """
              insert into course(id, name, auther)
              values(1, 'AWS', 'daher');
              """  ;

    public void insert(){
        spring.update(INSERT_QUERY);
    }
}
