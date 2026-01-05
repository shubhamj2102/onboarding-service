package com.Nexustart.onboarding_service.scheduler;

import com.Nexustart.onboarding_service.entities.PulseQuestion;
import com.Nexustart.onboarding_service.entities.User;
import com.Nexustart.onboarding_service.enums.UserStatus;
import com.Nexustart.onboarding_service.repository.UserRepository;
import com.Nexustart.onboarding_service.services.PulseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@EnableScheduling
public class PulseScheduler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PulseService pulseService;

    // Runs at 4:00 PM every Friday
    @Scheduled(cron = "0 0 16 * * FRI")
    public void sendWeeklyPulseNotification() {
        List<User> activeUsers = userRepository.findByStatusNot(UserStatus.DEACTIVATED);

        for (User user : activeUsers) {
           List<PulseQuestion> questionsForUser = pulseService.getQuestionsForUser(user.getId());

            if (questionsForUser!=null && !questionsForUser.isEmpty()) {
                sendNotificationToUser(user, questionsForUser);
            }
        }
    }

    private void sendNotificationToUser(User user, List<PulseQuestion> questionsForUser) {
        // Logic to push to your Chatbot or Email
        questionsForUser.stream().forEach(question->{
            System.out.println("Sending to " + user.getDisplayName() + ": " + question.getText());
            System.out.println(question.getOptionEmotionMap()!=null?question.getOptionEmotionMap().toString():"");
        });
    }
}