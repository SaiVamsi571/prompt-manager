package org.prompt.service.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "prompts")
public class Prompt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    
    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_favorite")
    private boolean favorite = false;

    @Column(name = "user_id")
    private Long createdBy;

    private long copies;
    private long views;

    @Column(name = "ai_tool")
    private String aiTool;
}
