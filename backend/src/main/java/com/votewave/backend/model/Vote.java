package com.votewave.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.annotation.Id;
import lombok.Data;

@Data
@Document(collection = "votes")
public class Vote {

    @Id
    private String id;

    @Indexed(unique = true)
    private String userId;
    
    private String candidateId;
    private int suspicionScore;
    private long timestamp;
}