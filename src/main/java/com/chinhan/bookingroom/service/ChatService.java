package com.chinhan.bookingroom.service;

import com.chinhan.bookingroom.dto.request.ChatRequest;
import com.chinhan.bookingroom.dto.response.RoomResponse;
import com.chinhan.bookingroom.entity.Room;
import com.chinhan.bookingroom.mapper.RoomMapper;
import com.chinhan.bookingroom.repository.RoomRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatService {
    ChatClient chatClient;
    RoomRepository roomRepository;
    RoomMapper roomMapper;
    ObjectMapper objectMapper;

    public String chat(ChatRequest request) throws JsonProcessingException {

        List<RoomResponse> rooms = roomRepository.findAll()
                .stream()
                .map(roomMapper::toRoomResponse)
                .toList();
        String json = objectMapper.writeValueAsString(rooms);

        SystemMessage systemMessage = new SystemMessage("""
                You are DCN AI assistance for Booking Room
                You should response with a funny
                If the user asks about a room, price, capacity, view, service...read the roomData carefully and answer.
                Do not make up data.
                If the question is not related to room, answer politely.""");

        UserMessage userMessage = new UserMessage(
                """
                roomData: %s
                userQuestion: %s
                """.formatted(json, request.message())
        );

        Prompt prompt = new Prompt(userMessage,systemMessage);

        return  chatClient
                .prompt(prompt)
                .call()
                .content();

    }

    public String chatWithImage(MultipartFile file, String message){
        Media media = Media.builder()
                .mimeType(MimeTypeUtils.parseMimeType(file.getContentType()))
                .data(file.getResource())
                .build();

        return chatClient
                .prompt()
                .system("You are DCN AI")
                .user(promptUserSpec -> promptUserSpec.media(media)
                        .text(message))
                .call()
                .content();
    }
}
