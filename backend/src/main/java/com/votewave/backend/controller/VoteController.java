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

        if (voteRepo.existsByUserId(userId)) {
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

        User user = userRepo.findById(userId).orElseThrow();
        user.setHasVoted(true);
        userRepo.save(user);

        Query query = new Query(Criteria.where("_id").is(req.candidateId));
        Update update = new Update().inc("votes", 1);
        mongoTemplate.updateFirst(query, update, Candidate.class);

        return "Vote cast successfully";
    }
}
