package top.year21.computerstore;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("top.year21.computerstore.mapper")
public class ComputerstoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(ComputerstoreApplication.class, args);
    }
}
