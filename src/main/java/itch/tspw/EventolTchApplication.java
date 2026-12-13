package itch.tspw;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
@SpringBootApplication
@EnableScheduling
public class EventolTchApplication {

	public static void main(String[] args) {
		SpringApplication.run(EventolTchApplication.class, args);
	}

}
