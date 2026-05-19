package com.lab16.module.ai.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Data transfer object for create ai conversation requests.
 */
@Data
public class CreateAiConversationDTO {

    @Size(max = 100)
    private String title;
    private String mbtiUsed;
}
