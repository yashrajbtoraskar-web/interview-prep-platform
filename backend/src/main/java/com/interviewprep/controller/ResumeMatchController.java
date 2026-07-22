package com.interviewprep.controller;

import com.interviewprep.service.ResumeMatcherService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/resume-match")
public class ResumeMatchController {

    private final ResumeMatcherService matcherService;

    public ResumeMatchController(ResumeMatcherService matcherService) {
        this.matcherService = matcherService;
    }

    public static class MatchRequest {
        public String resumeText;
        public String jobDescription;
    }

    @PostMapping
    public ResumeMatcherService.MatchResult matchResume(@RequestBody MatchRequest request) {
        return matcherService.match(request.resumeText, request.jobDescription);
    }
}
