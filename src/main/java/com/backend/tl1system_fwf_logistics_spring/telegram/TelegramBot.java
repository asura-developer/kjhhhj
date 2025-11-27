package com.backend.tl1system_fwf_logistics_spring.telegram;
import com.vdurmont.emoji.EmojiParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;
import java.util.*;

@Component
@Slf4j
public class TelegramBot extends TelegramLongPollingBot {
    private final BotConfig botConfig;
    private Map<Long, Integer> messageCountMap = new LinkedHashMap<>();
    public TelegramBot(BotConfig botConfig){

        this.botConfig=botConfig;
        List<BotCommand> listOfCommands = new ArrayList<>();
        listOfCommands.add(new BotCommand("/start", "get a welcome message"));
        listOfCommands.add(new BotCommand("/help", "info how to use this bot"));
        listOfCommands.add(new BotCommand("/settings", "set your preferences"));
        try {

            this.execute(new SetMyCommands(listOfCommands, new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {

            log.error("Error setting bot's command list: " + e.getMessage());
        }
    }


    static final String HELP_TEXT = "This bot is created to demonstrate Spring capabilities.\n\n" +
            "You can execute commands from the main menu on the left or by typing a command:\n\n" +
            "Type /start to see a welcome message\n\n" +
            "Type /mydata to see data stored about yourself\n\n" +
            "Type /help to see this message again";

    static final String YES_BUTTON = "YES_BUTTON";
    static final String NO_BUTTON = "NO_BUTTON";

    static final String ERROR_TEXT = "Error occurred: ";
    @Override
    public String getBotToken() {
        return this.botConfig.getBotToken();
    }

    @Override
    public String getBotUsername() {
        return this.botConfig.getBotUsername();
    }

    @Override
    public void onUpdateReceived(Update update) {
        Message message = update.getMessage();
        // Handle incoming messages, if needed
        log.info("Received update information:");

        // Retrieve and log messageId if available
        if (update.getMessage() != null) {
            log.info("Message ID: {}", update.getMessage().getMessageId());
            log.info("Message Thread ID: {}", update.getMessage().getMessageThreadId());
            log.info("Message TEXT: {}", update.getMessage().getText());

            String messageText = update.getMessage().getText();

            log.info("messageText:: {}",messageText);
            long chatId = message.getChatId();
            int messageCount = messageCountMap.getOrDefault(chatId, 0) + 1; // Increment message count for the group
            messageCountMap.put(chatId, messageCount);
            User user = update.getMessage().getFrom();
            if (user != null) {
                log.info("User ID: {}", user.getId());
                log.info("User First Name: {}", user.getFirstName());
                log.info("User Last Name: {}", user.getLastName());
                log.info("User Username: {}", user.getUserName());
                log.info("User Language Code: {}", user.getLanguageCode());
            }
            if (messageText!=null && messageText.contains("@" + getBotUsername())) {
                log.info("Bot mentioned in group: {}", chatId);
                assert user != null;
                startCommandReceived(chatId, user.getFirstName());
                // Here, you can use the chatId to perform further actions if needed
            }
//
            // Check if the message has information about a user who left the chat
            if (message.getLeftChatMember() != null ) {
                User leftUser = message.getLeftChatMember();
                long getChatId = message.getChatId();

                // Process information about the user who left the chat
                log.info("User {} left the chat {}. Username: {}", leftUser, getChatId, leftUser.getUserName());
            }
            if (!message.getNewChatMembers().isEmpty()) {

                System.out.println("new members::: >> " + message);
                List<User> newUsers = message.getNewChatMembers();

                String newChatTitle =  message.getChat().getTitle();
                long getChatId = message.getChatId();

                // Process information about the user who left the chat
                log.info("User {} added the chat {}", newUsers, getChatId);

                // You can perform additional actions or send a message notifying others about the user who left
                String leftMessage = String.format("Welcome %s to the %s!", newUsers.get(0).getUserName(),newChatTitle);
                sendMessage(chatId, leftMessage);
            }

            if (messageText!=null) {

                switch (messageText) {

                    case "/start":

                        assert user != null;
                        startCommandReceived(chatId, user.getFirstName());
                        break;

                    case "/help":

                        startCommandReceived(chatId, HELP_TEXT);
                        break;

                    default:
                        prepareAndSendMessage(chatId, "Sorry, command was not recognized");
                }
            }

        }

    }

    private void sendResponse(Message message, String response) {
        SendMessage sendMessage = new SendMessage();

        sendMessage.setChatId(message.getChatId());
        sendMessage.setText(response);
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void prepareAndSendMessage(long chatId, String textToSend){
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(textToSend);
        executeMessage(message);
    }
    private void startCommandReceived(long chatId, String name) {


//        String answer = EmojiParser.parseToUnicode("Hi, " + name + ", nice to meet you!" + " :blush:");

        // Check if the user is interacting with the bot for the first time
        if (!messageCountMap.containsKey(chatId)) {
            // This is the first interaction with the bot
//            String welcomeMessage = "Hi, " + name + ", welcome to the bot!";
            String welcomeMessage = EmojiParser.parseToUnicode("Hi, " + name + ", nice to meet you!" + " :blush:");
            sendMessage(chatId, welcomeMessage);

            // You may want to store this information somewhere to identify returning users
            // For example, you can store the chatId in a database
            messageCountMap.put(chatId, 1);
        } else {
            // The user has interacted with the bot before
            String welcomeBackMessage = "Welcome back, " + name + "!";
            sendMessage(chatId, welcomeBackMessage);
        }
        log.info("Replied to user " + name);
//        sendMessage(chatId, answer);
    }

    public void sendMessage(long chatId, String textToSend) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId));
        message.setText(textToSend);
        executeMessage(message);
    }
    private void executeMessage(SendMessage message){
        try {
            execute(message);
        } catch (TelegramApiException e) {
            log.error(ERROR_TEXT + e.getMessage());
        }
    }
    /**
     * Sends a PDF document to the specified chat.
     * @param chatId The ID of the chat to send the PDF to.
     * @param pdfBytes The byte array representing the PDF content.
     * @param fileName The name of the PDF file.
     */
    public void sendPDFToChat(String chatId, byte[] pdfBytes, String fileName) {

        SendDocument sendDocument = new SendDocument();
        sendDocument.setChatId(chatId);

        InputFile inputFile = new InputFile(new ByteArrayInputStream(pdfBytes), fileName);

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText("Hello! Here is your message:\\n\\n%s");

        SendDocument document = new SendDocument();
        document.setChatId(chatId);
        document.setDocument(inputFile);

        try {

            execute(message); // Send the text message first
            execute(document); // Send the document
        } catch (TelegramApiException e) {

            log.error("Error sending message with document: {}", e.getMessage());
        }
    }

    public void sendMessageWithDocument(String chatId, String messageText, byte[] documentBytes, String fileName) {

        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(messageText);

        SendDocument document = new SendDocument();
        document.setChatId(chatId);
        document.setCaption("Caption");
        document.setDocument(new InputFile(new ByteArrayInputStream(documentBytes), fileName));
        document.enableNotification();
        try {
            execute(message); // Send the text message first
            execute(document); // Send the document
        } catch (TelegramApiException e) {
            log.error("Error sending message with document: {}", e.getMessage());
        }
    }

}




