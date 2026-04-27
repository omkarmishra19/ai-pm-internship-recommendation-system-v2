package com.omkar.internship;

import com.omkar.internship.repository.InternshipRepository;
import com.omkar.internship.service.SampleDataService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InternshipRecommendationSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(InternshipRecommendationSystemApplication.class, args);
	}

	@Bean
	public CommandLineRunner seedSampleInternshipsIfEmpty(SampleDataService sampleDataService,
			InternshipRepository internshipRepository) {
		return args -> {
			long count = internshipRepository.count();
			if (count < 4500) {
				System.out.println("[Seed] Only " + count + " internships found — generating 4500 realistic internships...");
				sampleDataService.createSampleInternships(4500);
				System.out.println("[Seed] Done! 4500 internships loaded.");
			} else {
				System.out.println("[Seed] " + count + " internships already in DB — skipping seed.");
			}
		};
	}
}
