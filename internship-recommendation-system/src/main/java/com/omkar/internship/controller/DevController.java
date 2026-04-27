package com.omkar.internship.controller;

import com.omkar.internship.service.JSearchFetchService;
import com.omkar.internship.service.SampleDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dev")
public class DevController {

    @Autowired
    private SampleDataService sampleDataService;

    @Autowired
    private JSearchFetchService jSearchFetchService;

    /** Generate synthetic sample internships (does NOT require RapidAPI key) */
    @PostMapping("/create-sample-internships")
    @PreAuthorize("hasRole('ADMIN')")
    public String createSampleInternships(
            @RequestParam(value = "count", required = false) Integer count) {
        sampleDataService.createSampleInternships(count == null ? 1000 : count);
        return "Generated " + (count == null ? 1000 : count) + " sample internships successfully!";
    }

    /** Trigger a live JSearch fetch from RapidAPI (requires rapidapi.key configured) */
    @PostMapping("/fetch-real-internships")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Integer> fetchRealInternships() {
        return jSearchFetchService.fetchAndStore();
    }
}
