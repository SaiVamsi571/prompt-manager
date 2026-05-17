package org.prompt.service.model;

import lombok.Data;

@Data
public class CleanedResponse {
    private String cleaned_content;
    private boolean is_duplicate;
    private String duplicate_warning;
}
