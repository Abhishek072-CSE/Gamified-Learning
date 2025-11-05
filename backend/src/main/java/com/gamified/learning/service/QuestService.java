// QuestService.java
package com.gamified.learning.service;

import com.gamified.learning.model.Quest;
import com.gamified.learning.model.User;
import com.gamified.learning.repository.QuestRepository;
import com.gamified.learning.repository.UserRepository;
import com.gamified.learning.repository.QuestProgressRepository;
import com.gamified.learning.model.QuestProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class QuestService {
    private final QuestRepository questRepository;
    private final UserRepository userRepository;
    private final QuestProgressRepository questProgressRepository;

    public List<Quest> getAllQuests() {
        return questRepository.findByIsActiveTrue();
    }

    public Quest getQuestById(String id) {
        return questRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quest not found"));
    }

    public Quest createQuest(Quest quest) {
        return questRepository.save(quest);
    }

    public Quest updateQuest(String id, Quest questDetails) {
        Quest quest = getQuestById(id);
        quest.setTitle(questDetails.getTitle());
        quest.setDescription(questDetails.getDescription());
        quest.setSteps(questDetails.getSteps());
        quest.setXpReward(questDetails.getXpReward());
        quest.setDifficulty(questDetails.getDifficulty());
        quest.setPrerequisites(questDetails.getPrerequisites());
        return questRepository.save(quest);
    }

    public void deleteQuest(String id) {
        Quest quest = getQuestById(id);
        quest.setIsActive(false);
        questRepository.save(quest);
    }

    public Map<String, Object> validateQuizAndCompleteQuest(String userId, String questId, List<Integer> answers) {
        Quest quest = getQuestById(questId);
        
        // Validate that the quest has questions
        if (quest.getQuestions() == null || quest.getQuestions().isEmpty()) {
            throw new RuntimeException("Quest has no quiz questions");
        }
        
        // Validate that all questions are answered
        if (answers == null || answers.size() != quest.getQuestions().size()) {
            throw new RuntimeException("All questions must be answered");
        }
        
        // Check if all answers are correct
        boolean allCorrect = true;
        for (int i = 0; i < quest.getQuestions().size(); i++) {
            if (!answers.get(i).equals(quest.getQuestions().get(i).getCorrectAnswerIndex())) {
                allCorrect = false;
                break;
            }
        }
        
        if (!allCorrect) {
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "Not all answers are correct. Please review and try again.");
            return result;
        }
        
        // If all answers correct, complete the quest
        return completeQuest(userId, questId);
    }
    
    public Map<String, Object> completeQuest(String userId, String questId) {
        Quest quest = getQuestById(questId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (questProgressRepository.existsByUserIdAndQuestId(userId, questId)) {
            throw new RuntimeException("Quest already completed");
        }

        int reward = quest.getXpReward() != null ? quest.getXpReward() : 0;

        // Record quest completion
        QuestProgress qp = new QuestProgress();
        qp.setUserId(userId);
        qp.setQuestId(questId);
        qp.setXpEarned(reward);
        questProgressRepository.save(qp);

        // Update user XP and daily XP
        if (user.getLastXpReset() == null ||
                user.getLastXpReset().toLocalDate().isBefore(LocalDate.now())) {
            user.setXpEarnedToday(0);
            user.setLastXpReset(LocalDateTime.now());
        }
        user.setTotalXP(user.getTotalXP() + reward);
        user.setXpEarnedToday(user.getXpEarnedToday() + reward);
        user.setLastActivity(LocalDateTime.now());
        if (user.getCurrentStreak() == null || user.getCurrentStreak() == 0) {
            user.setCurrentStreak(1);
        }
        if (user.getCurrentStreak() > user.getLongestStreak()) {
            user.setLongestStreak(user.getCurrentStreak());
        }
        userRepository.save(user);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("questId", questId);
        result.put("xpAwarded", reward);
        result.put("totalXP", user.getTotalXP());
        return result;
    }
}
