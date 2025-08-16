package com.urutare.emailservice.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class EmailRequest {
    private String fromName;
    private List<String> to;
    private String subject;
    private String template;
}
