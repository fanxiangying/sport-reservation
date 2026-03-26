package com.fxy.controller;

import com.fxy.dto.AiChatRequestDTO;
import com.fxy.dto.ResponseDTO;
import com.fxy.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AiChatController {
    @Autowired
    private AiChatService aiChatService;
    @RequestMapping("/chat")
    public ResponseDTO chat(@RequestBody AiChatRequestDTO dto) {
        String text = dto == null ? null : dto.getText();
        String reply = aiChatService.reply(text);
        return ResponseDTO.success(reply);
    }
}
