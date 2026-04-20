package com.sib.managers;
import com.sib.config.ConfigManager;
import com.sib.models.ConfiguredWord;
import java.util.Optional;

public class LanguageManager {
    private final ConfigManager configManager;

    public LanguageManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public Optional<ConfiguredWord> checkMessage(String message) {
        if(!configManager.isLanguageDetectionEnabled()) return Optional.empty();
        return findProhibitedWord(message);
    }

    public Optional<ConfiguredWord> checkCommand(String command) {
        if(!configManager.isLanguageDetectionEnabled()) return Optional.empty();
        return findProhibitedWord(command);
    }

    private Optional<ConfiguredWord> findProhibitedWord(String text) {
        String lower = text.toLowerCase();
        boolean partialMatch = configManager.isPartialWordMatchingEnabled();

        for(ConfiguredWord w : configManager.getProhibitedWords().values()) {
            String wordLower = w.word().toLowerCase();
            if (partialMatch) {
                if(lower.contains(wordLower)) return Optional.of(w);
            } else {
                String regex = "\\b" + java.util.regex.Pattern.quote(wordLower) + "\\b";
                if(java.util.regex.Pattern.compile(regex).matcher(lower).find()) return Optional.of(w);
            }
        }
        return Optional.empty();
    }
}
