package com.omkar.internship.controller;

import com.omkar.internship.service.JSearchFetchService;
import com.omkar.internship.service.SampleDataService;
import com.omkar.internship.service.VerifiedPmDatasetService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/dev")
public class DevController {

    @Autowired
    private SampleDataService sampleDataService;

    @Autowired
    private JSearchFetchService jSearchFetchService;

    @Autowired
    private VerifiedPmDatasetService verifiedPmDatasetService;

    @PostMapping("/create-sample-internships")
    @PreAuthorize("hasRole('ADMIN')")
    public String createSampleInternships(
            @RequestParam(value = "count", required = false) Integer count) {
        sampleDataService.createSampleInternships(count == null ? 1000 : count);
        return "Generated " + (count == null ? 1000 : count) + " sample internships successfully!";
    }

    @PostMapping("/seed-tulip-internships")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> seedTulipInternships() {
        int saved = verifiedPmDatasetService.seedVerifiedPmInternships();
        String message = saved > 0
                ? "Seeded " + saved + " verified internships from the imported full dataset."
                : "Verified dataset internships already exist - no new entries added.";
        return Map.of("saved", saved, "message", message);
    }

    @PostMapping("/fetch-real-internships")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Integer> fetchRealInternships() {
        return jSearchFetchService.fetchAndStore();
    }
}
