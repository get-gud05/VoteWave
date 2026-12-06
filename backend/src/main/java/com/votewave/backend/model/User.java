package com.votewave.backend.model;

import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Id;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
@Document(collection = "users")
public class User {
    @JsonIgnore
    private String password;

    @Id
    private String id;

    private String name;
    private String email;
    private String role;
    private boolean hasVoted;
    private double suspicionPercentage;
}