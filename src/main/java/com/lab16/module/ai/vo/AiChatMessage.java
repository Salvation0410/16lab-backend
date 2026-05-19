package com.lab16.module.ai.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * View object for ai chat message responses.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChatMessage {

    private String role;
    private String content;
}
