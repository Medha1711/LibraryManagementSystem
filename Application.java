package com.library;

import com.library.model.*;
import com.library.service.LibraryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Bean
    CommandLineRunner initializeDatabase(LibraryService service) {
        return args -> {
            // Seed base textbooks
            Book b1 = new Book(); b1.setTitle("Database System Concepts"); b1.setAuthor("Silberschatz"); b1.setTotalStock(5); b1.setAvailableCopies(5);
            Book b2 = new Book(); b2.setTitle("Software Engineering"); b2.setAuthor("Sommerville"); b2.setTotalStock(2); b2.setAvailableCopies(2);
            service.saveBook(b1); service.saveBook(b2);

            // Seed sample active members
            Member m1 = new Member(); m1.setName("Alice Smith"); m1.setEmail("alice@university.edu");
            Member m2 = new Member(); m2.setName("Bob Jones"); m2.setEmail("bob@university.edu");
            service.saveMember(m1); service.saveMember(m2);
        };
    }
}