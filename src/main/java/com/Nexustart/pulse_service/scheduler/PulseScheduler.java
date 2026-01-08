package com.Nexustart.pulse_service.scheduler;

import com.Nexustart.pulse_service.entities.User;
import com.Nexustart.pulse_service.enums.UserStatus;
import com.Nexustart.pulse_service.repository.UserRepository;
import com.Nexustart.pulse_service.response.PulseQuestionResponseBody;
import com.Nexustart.pulse_service.services.PulseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@EnableScheduling
public class PulseScheduler {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PulseService pulseService;

    // Runs at 4:00 PM every Friday
    @Scheduled(cron = "${pulse.schedule.cron}")
    @Transactional // This keeps the session alive so Lazy loading works
    public void sendWeeklyPulseNotification() {
        List<User> activeUsers = userRepository.findByStatusNot(UserStatus.DEACTIVATED);

        for (User user : activeUsers) {
           List<PulseQuestionResponseBody> questionsForUser = pulseService.getQuestionsForUser(user.getId());

            if (questionsForUser!=null && !questionsForUser.isEmpty()) {
                sendNotificationToUser(user, questionsForUser);
            }
        }
    }

    private void sendNotificationToUser(User user, List<PulseQuestionResponseBody> questionsForUser) {
        // Logic to push to your Chatbot or Email
        questionsForUser.stream().forEach(question->{
            System.out.println("Sending to " + user.getDisplayName() + ": " + question.getText());
            System.out.println(question.getOptions());
        });

    }
}