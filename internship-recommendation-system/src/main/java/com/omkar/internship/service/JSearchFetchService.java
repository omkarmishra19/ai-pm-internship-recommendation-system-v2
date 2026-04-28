package com.omkar.internship.service;

import com.omkar.internship.entity.Company;
import com.omkar.internship.entity.Internship;
import com.omkar.internship.repository.CompanyRepository;
import com.omkar.internship.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fetches real internship listings from RapidAPI's JSearch endpoint
 * and persists them to MySQL, deduplicating on jobId.
 *
 * Runs on startup (once) and then every 6 hours via @Scheduled.
 *
 * To enable: set your RapidAPI key in application.properties:
 *   rapidapi.key=YOUR_KEY_HERE
 * or via environment variable:
 *   RAPIDAPI_KEY=your_key
 */
@Service
public class JSearchFetchService {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    @Value("${rapidapi.key:}")
    private String rapidApiKey;

    @Value("${rapidapi.jsearch.url:https://jsearch.p.rapidapi.com/search}")
    private String jsearchUrl;

    @Value("${rapidapi.jsearch.host:jsearch.p.rapidapi.com}")
    private String jsearchHost;

    private static final List<String> SEARCH_QUERIES = List.of(
        "software developer internship India",
        "AI internship India",
        "web development internship India",
        "data science internship India",
        "frontend internship India",
        "backend internship India",
        "product manager internship India",
        "machine learning internship India",
        "devops internship India",
        "android developer internship India"
    );

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Cron: every 6 hours — 0:00, 6:00, 12:00, 18:00
     */
    @Scheduled(cron = "0 0 0/6 * * *")
    public void scheduledFetch() {
        fetchAndStore();
    }

    @Transactional
    public Map<String, Integer> fetchAndStore() {
        if (rapidApiKey == null || rapidApiKey.isBlank() || rapidApiKey.equals("YOUR_RAPIDAPI_KEY_HERE")) {
            System.out.println("[JSearch] RapidAPI key not configured — skipping fetch. " +
                "Set rapidapi.key in application.properties to enable real-world internship data.");
            return Map.of("fetched", 0, "saved", 0, "skipped", 0);
        }

        AtomicInteger totalFetched = new AtomicInteger(0);
        AtomicInteger totalSaved = new AtomicInteger(0);
        AtomicInteger totalSkipped = new AtomicInteger(0);

        for (String query : SEARCH_QUERIES) {
            for (int page = 1; page <= 10; page++) {
                try {
                    List<Map<String, Object>> jobs = fetchPage(query, page);
                    if (jobs == null || jobs.isEmpty()) break;

                    totalFetched.addAndGet(jobs.size());

                    for (Map<String, Object> job : jobs) {
                        String jobId = getString(job, "job_id");
                        String title = getString(job, "job_title");

                        if (jobId == null || title == null) { totalSkipped.incrementAndGet(); continue; }
                        // Filter only internships
                        if (!title.toLowerCase().contains("intern")) { totalSkipped.incrementAndGet(); continue; }
                        // Skip if already exists (dedup by jobId stored in sourceUrl)
                        if (internshipRepository.findBySourceUrl(jobId).isPresent()) {
                            totalSkipped.incrementAndGet(); continue;
                        }

                        Internship internship = mapJobToInternship(job, jobId);
                        internshipRepository.save(internship);
                        totalSaved.incrementAndGet();
                    }

                    Thread.sleep(200); // rate-limit courtesy
                } catch (Exception e) {
                    System.err.println("[JSearch] Error fetching query='" + query + "' page=" + page + ": " + e.getMessage());
                    break;
                }
            }
        }

        System.out.printf("[JSearch] Fetch complete: %d fetched, %d saved, %d skipped%n",
            totalFetched.get(), totalSaved.get(), totalSkipped.get());

        return Map.of(
            "fetched", totalFetched.get(),
            "saved", totalSaved.get(),
            "skipped", totalSkipped.get()
        );
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> fetchPage(String query, int page) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-RapidAPI-Key", rapidApiKey);
        headers.set("X-RapidAPI-Host", jsearchHost);

        String url = UriComponentsBuilder.fromUriString(jsearchUrl)
            .queryParam("query", query)
            .queryParam("page", page)
            .queryParam("num_pages", 1)
            .queryParam("country", "in")
            .build().toUriString();

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
            url, HttpMethod.GET, new HttpEntity<>(headers), (Class<Map<String, Object>>) (Class<?>) Map.class);

        if (response.getStatusCode() != HttpStatus.OK || response.getBody() == null) return null;

        Object data = response.getBody().get("data");
        if (data instanceof List) return (List<Map<String, Object>>) data;
        return null;
    }

    private Internship mapJobToInternship(Map<String, Object> job, String jobId) {
        String title = getString(job, "job_title");
        String employer = getString(job, "employer_name");
        String city = getString(job, "job_city");
        String state = getString(job, "job_state");
        String country = getString(job, "job_country");
        String description = getString(job, "job_description");
        String applyLink = getString(job, "job_apply_link");
        String sourceUrl = (applyLink != null && !applyLink.isBlank()) ? applyLink : jobId;
        Boolean isRemote = getBoolean(job, "job_is_remote");

        // Employer / company
        Company company = null;
        if (employer != null && !employer.isBlank()) {
            company = companyRepository.findByCompanyNameIgnoreCase(employer.trim())
                .orElseGet(() -> {
                    Company c = new Company();
                    c.setCompanyName(employer.trim());
                    return companyRepository.save(c);
                });
        }

        // Build location string
        String location = city != null ? city : (state != null ? state : (country != null ? country : "India"));

        // Extract skills from description (best-effort keyword match)
        List<String> skillNames = extractSkillsFromDescription(description);

        // Parse stipend from description (best-effort)
        int stipend = parseStipendFromDescription(description);

        // Deadline = 60 days from now (JSearch doesn't always have deadline)
        Object deadlineObj = job.get("job_offer_expiration_timestamp");
        LocalDate deadline;
        try {
            deadline = deadlineObj != null
                ? LocalDate.ofEpochDay(((Number) deadlineObj).longValue() / 86400)
                : LocalDate.now().plusDays(60);
            if (deadline.isBefore(LocalDate.now())) deadline = LocalDate.now().plusDays(60);
        } catch (Exception e) {
            deadline = LocalDate.now().plusDays(60);
        }

        Internship internship = new Internship();
        internship.setTitle(title);
        internship.setDescription(description != null ? description.substring(0, Math.min(description.length(), 1000)) : "");
        internship.setStipend(stipend);
        internship.setLocation(location);
        internship.setState(state != null ? state : "India");
        internship.setCity(city != null ? city : location);
        internship.setOrganizationName(employer != null ? employer : "Unknown");
        internship.setSourceName("JSearch (RapidAPI)");
        internship.setSourceUrl(sourceUrl);
        internship.setGovernmentApproved(false);
        internship.setDeadline(deadline);
        internship.setMode(Boolean.TRUE.equals(isRemote) ? "Remote" : "Onsite");
        internship.setMinCgpa(null);
        internship.setEligibleBranches(List.of("CSE", "IT", "ECE", "MBA", "Any"));
        internship.setRequiredSkills(skillResolverService.resolveSkills(skillNames));
        internship.setCompany(company);

        return internship;
    }

    private static final List<String> KNOWN_SKILLS = List.of(
        "Java", "Python", "React", "JavaScript", "TypeScript", "Node.js", "Spring Boot",
        "SQL", "MySQL", "PostgreSQL", "MongoDB", "AWS", "Docker", "Kubernetes", "Git",
        "Machine Learning", "TensorFlow", "PyTorch", "Data Analysis", "Excel", "Pandas",
        "NumPy", "Figma", "CSS", "HTML", "REST API", "Agile", "Scrum", "Product Management",
        "SEO", "Digital Marketing", "C++", "C#", "Kotlin", "Swift", "Android", "iOS",
        "Flutter", "React Native", "Linux", "CI/CD", "Jenkins", "Terraform"
    );

    private List<String> extractSkillsFromDescription(String description) {
        if (description == null) return List.of();
        String lower = description.toLowerCase();
        List<String> found = new ArrayList<>();
        for (String skill : KNOWN_SKILLS) {
            if (lower.contains(skill.toLowerCase()) && found.size() < 6) {
                found.add(skill);
            }
        }
        return found;
    }

    private int parseStipendFromDescription(String description) {
        if (description == null) return 15000;
        // Look for patterns like ₹15,000 or Rs. 20000 or $500
        try {
            java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("(?:₹|rs\\.?|inr|\\$)\\s?([0-9,]+)", java.util.regex.Pattern.CASE_INSENSITIVE)
                .matcher(description);
            if (m.find()) {
                String raw = m.group(1).replaceAll(",", "");
                int val = Integer.parseInt(raw);
                // If USD, convert roughly
                if (description.contains("$") && val < 5000) val = val * 83;
                return Math.max(5000, Math.min(val, 100000));
            }
        } catch (Exception ignored) {}
        return 15000; // default
    }

    private String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val instanceof String s ? (s.isBlank() ? null : s.trim()) : null;
    }

    private Boolean getBoolean(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val instanceof Boolean b) return b;
        if (val instanceof String s) return Boolean.parseBoolean(s);
        return null;
    }
}
