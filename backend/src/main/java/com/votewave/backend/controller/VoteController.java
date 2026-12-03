package com.votewave.backend.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.servlet.http.HttpServletRequest;

import com.votewave.backend.repository.*;
import com.votewave.backend.model.*;
import com.votewave.backend.dto.VoteRequest;
import com.votewave.backend.service.VoteService;


import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

@RestController
@RequestMapping("/vote")
@CrossOrigin
public class VoteController {

    @Autowired
    private VoteRepository voteRepo;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private CandidateRepository candidateRepo;

    @Autowired
    private VoteService voteService;

    @Autowired
    private MongoTemplate mongoTemplate;

    @PostMapping
    public String vote(@RequestBody VoteRequest req, HttpServletRequest request) {
        String userId = (String) request.getAttribute("userId");

        // Atomically check hasVoted == false and set it to true in one DB operation
        Query userQuery = new Query(Criteria.where("_id").is(userId).and("hasVoted").is(false));
        Update userUpdate = new Update().set("hasVoted", true);
        User claimedUser = mongoTemplate.findAndModify(userQuery, userUpdate, User.class);

        if (claimedUser == null) {
            throw new RuntimeException("User already voted");
        }

        int suspicionScore = voteService.calculateSuspicionScore(userId);

        Vote vote = new Vote();
        vote.setUserId(userId);
        vote.setCandidateId(req.candidateId);
        vote.setSuspicionScore(suspicionScore);
        vote.setTimestamp(System.currentTimeMillis());
        voteRepo.save(vote);

        voteService.processVote(userId, suspicionScore);

        Query query = new Query(Criteria.where("_id").is(req.candidateId));
        Update update = new Update().inc("votes", 1);
        mongoTemplate.updateFirst(query, update, Candidate.class);

        return "Vote cast successfully";
    }
}
