package com.yourname.customchat;

public class ChatMessage {
    private final String sender;
    private final String avatar;
    private final String message;
    private final int color;
    private final long timestamp;
    private final int duration;
    private final long creationTime;
    private float animationProgress; // Прогресс анимации появления (0.0 - 1.0)
    private float disappearProgress; // Прогресс анимации исчезновения (0.0 - 1.0)
    private boolean disappearing; // Флаг что сообщение исчезает
    private float typewriterProgress; // Прогресс анимации печатания (0.0 - 1.0)
    private boolean typewriterComplete; // Флаг завершения анимации печатания
    private long typewriterStartTime; // Время начала анимации печатания
    private final int typewriterDuration = 800; // Длительность анимации в ms

    public ChatMessage(String sender, String avatar, String message, int color, int duration) {
        this.sender = sender;
        this.avatar = avatar;
        this.message = message;
        this.color = color;
        this.duration = duration;
        this.timestamp = System.currentTimeMillis();
        this.creationTime = System.currentTimeMillis();
        this.animationProgress = 0.0f;
        this.disappearProgress = 0.0f;
        this.disappearing = false;
        this.typewriterProgress = 0.0f;
        this.typewriterComplete = false;
        this.typewriterStartTime = System.currentTimeMillis();
    }

    // Геттеры
    public String getSender() { return sender; }
    public String getAvatar() { return avatar; }
    public String getMessage() { return message; }
    public int getColor() { return color; }
    public long getTimestamp() { return timestamp; }
    public int getDuration() { return duration; }

    // Новые методы для разделения сообщения
    public String getPlayerName() {
        String fullText = getMessage();
        int colonIndex = fullText.indexOf(": ");
        if (colonIndex != -1) {
            return fullText.substring(0, colonIndex);
        }
        return getSender();
    }

    public String getMessageText() {
        String fullText = getMessage();
        int colonIndex = fullText.indexOf(": ");
        if (colonIndex != -1) {
            return fullText.substring(colonIndex + 2);
        }
        return fullText;
    }

    public String getHeaderText() {
        return getPlayerName(); // Без скобок!
    }

    // Методы для анимации появления
    public void updateAnimation() {
        if (disappearing) {
            // Если исчезает - обновляем анимацию исчезновения
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - (timestamp + duration * 50L);
            float disappearDuration = 300.0f; // 300ms для исчезновения
            this.disappearProgress = Math.min(1.0f, elapsed / disappearDuration);
        } else {
            // Иначе обновляем анимацию появления
            long currentTime = System.currentTimeMillis();
            long elapsed = currentTime - creationTime;
            float animationDuration = 500.0f;
            this.animationProgress = Math.min(1.0f, elapsed / animationDuration);

            // Проверяем, не пора ли начать исчезать
            if (isExpired() && animationProgress >= 1.0f) {
                disappearing = true;
            }
        }

        // Обновляем анимацию печатания
        updateTypewriterAnimation();
    }

    // Методы для анимации печатания
    public void updateTypewriterAnimation() {
        if (typewriterComplete) return;

        long currentTime = System.currentTimeMillis();
        long elapsed = currentTime - typewriterStartTime;

        this.typewriterProgress = Math.min(1.0f, elapsed / (float)typewriterDuration);

        if (typewriterProgress >= 1.0f) {
            this.typewriterComplete = true;
        }
    }

    public float getTypewriterProgress() {
        return typewriterProgress;
    }

    public boolean isTypewriterComplete() {
        return typewriterComplete;
    }

    public String getAnimatedMessage() {
        if (typewriterComplete) return message;

        int colonIndex = message.indexOf(": ");
        if (colonIndex == -1) return getSmoothAnimatedMessage(message);

        String prefix = message.substring(0, colonIndex + 2); // "player: "
        String messagePart = message.substring(colonIndex + 2);

        return prefix + getSmoothAnimatedText(messagePart);
    }

    public String getAnimatedMessageText() {
        if (typewriterComplete) {
            return getMessageText();
        }

        String messageText = getMessageText();
        // Плавное вычисление видимых символов с easing
        float easedProgress = easeOutCubic(typewriterProgress);
        int visibleChars = (int)(messageText.length() * easedProgress);

        return messageText.substring(0, visibleChars);
    }

    private String getSmoothAnimatedMessage(String fullMessage) {
        if (typewriterComplete) return fullMessage;

        int colonIndex = fullMessage.indexOf(": ");
        if (colonIndex == -1) return getSmoothAnimatedText(fullMessage);

        String prefix = fullMessage.substring(0, colonIndex + 3);
        String messagePart = fullMessage.substring(colonIndex + 3);

        return prefix + getSmoothAnimatedText(messagePart);
    }

    private String getSmoothAnimatedText(String text) {
        if (typewriterComplete) return text;

        // Плавное вычисление видимых символов с easing
        float easedProgress = easeOutCubic(typewriterProgress);
        int visibleChars = (int)(text.length() * easedProgress);

        return text.substring(0, visibleChars);
    }

    private float easeOutCubic(float x) {
        return (float) (1 - Math.pow(1 - x, 3));
    }

    public float getAnimationProgress() {
        return animationProgress;
    }

    public float getDisappearProgress() {
        return disappearProgress;
    }

    public boolean isDisappearing() {
        return disappearing;
    }

    public boolean isAnimationComplete() {
        return animationProgress >= 1.0f;
    }

    public boolean isFullyDisappeared() {
        return disappearing && disappearProgress >= 1.0f;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - timestamp > (duration * 50L);
    }

    @Override
    public String toString() {
        return sender + " (" + avatar + "): " + message;
    }
}