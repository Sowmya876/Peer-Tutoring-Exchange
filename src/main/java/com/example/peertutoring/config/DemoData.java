package com.example.peertutoring.config;

import com.example.peertutoring.model.AppUser;
import com.example.peertutoring.model.Role;
import com.example.peertutoring.model.TimeSlot;
import com.example.peertutoring.model.TutorProfile;
import com.example.peertutoring.repository.TimeSlotRepository;
import com.example.peertutoring.repository.TutorProfileRepository;
import com.example.peertutoring.repository.UserRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DemoData {
    @Bean
    CommandLineRunner addDemoData(
            UserRepository users,
            TutorProfileRepository profiles,
            TimeSlotRepository slots,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (users.count() > 0) {
                return;
            }
            AppUser tutor = users.save(new AppUser(
                    "Alex Morgan",
                    "tutor@peerexchange.test",
                    passwordEncoder.encode("tutor123"),
                    Role.TUTOR));
            AppUser learner = users.save(new AppUser(
                    "Jamie Lee",
                    "learner@peerexchange.test",
                    passwordEncoder.encode("learner123"),
                    Role.LEARNER));
            profiles.save(new TutorProfile(
                    tutor,
                    "Patient peer tutor who enjoys turning difficult topics into clear, practical steps.",
                    "Mathematics, Physics, Chemistry"));
            LocalDate tomorrow = LocalDate.now().plusDays(2);
            slots.save(new TimeSlot(tutor,
                    LocalDateTime.of(tomorrow, java.time.LocalTime.of(10, 0)),
                    LocalDateTime.of(tomorrow, java.time.LocalTime.of(11, 0))));
            slots.save(new TimeSlot(tutor,
                    LocalDateTime.of(tomorrow, java.time.LocalTime.of(14, 0)),
                    LocalDateTime.of(tomorrow, java.time.LocalTime.of(15, 0))));
        };
    }
}
