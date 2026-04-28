package com.omkar.internship.service;

import com.omkar.internship.dto.RecommendationChatResponse;
import com.omkar.internship.dto.RecommendationResponse;
import com.omkar.internship.entity.StudentProfile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.*;
import java.util.stream.Collectors;

@Service
public class RecommendationChatService {

    @Autowired
    private RecommendationService recommendationService;

    @Autowired
    private OpenAIService openAIService;

    // ── Public entry point ──────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public RecommendationChatResponse answer(StudentProfile studentProfile, String message) {
        List<RecommendationResponse> allRecs = recommendationService.recommendInternships(studentProfile);
        String normalized = normalize(message);

        ParsedFilters filters = parseFilters(normalized, allRecs);
        List<RecommendationResponse> filtered = applyFilters(allRecs, filters);

        // Track if location filter returned nothing or if filters returned nothing
        boolean locationNotFound = filters.city != null && filtered.isEmpty();
        boolean usedFallback = filters.hasAnyFilter() && filtered.isEmpty();

        if (usedFallback) {
            filtered = allRecs.stream()
                    .sorted(Comparator.comparingDouble(RecommendationResponse::getScore).reversed())
                    .collect(Collectors.toList());
        }

        // ── Keep ALL matches for the UI ──────────────────────────────────
        List<RecommendationResponse> allMatches = filtered.stream()
                .sorted(buildFilterAwareComparator(filters))
                .collect(Collectors.toList());

        // ── Limit to top 20 ONLY for the AI Context (to prevent token overflow) ──
        List<RecommendationResponse> aiContextMatches = allMatches.stream()
                .limit(20)
                .collect(Collectors.toList());

        String answer = buildAIAnswer(studentProfile, message, normalized, aiContextMatches,
                allMatches.size(), filters, usedFallback, locationNotFound);

        return new RecommendationChatResponse(
                studentProfile.getId(),
                message,
                answer,
                allMatches.size(),
                allMatches
        );
    }

    // ── NLP Filter Parsing ──────────────────────────────────────────────────

    private static class ParsedFilters {
        Integer stipendMin = null;
        Integer stipendMax = null;
        String city = null;
        String cityRaw = null; // original text the user typed
        String role = null;
        String mode = null;
        boolean govtApproved = false;

        boolean hasAnyFilter() {
            return stipendMin != null || stipendMax != null || city != null
                    || role != null || mode != null || govtApproved;
        }
    }

    private ParsedFilters parseFilters(String msg, List<RecommendationResponse> allRecs) {
        ParsedFilters f = new ParsedFilters();

        // ── Stipend range detection (handles ₹, commas, and varied formats) ──
        String cleanMsg = msg.replace(",", "").replace("₹", "").replace("rs.", "").replace("rs", "").replace("rupees", "");
        
        // Match "15k to 20k" or "15000 to 20000" or "15000-20000"
        Matcher between = Pattern.compile("(\\d+)\\s*(k|000)?\\s*(?:to|-|and)\\s*(\\d+)\\s*(k|000)?").matcher(cleanMsg);
        if (between.find()) {
            int v1 = Integer.parseInt(between.group(1));
            int v2 = Integer.parseInt(between.group(3));
            f.stipendMin = (v1 < 1000 || "k".equalsIgnoreCase(between.group(2))) ? v1 * 1000 : v1;
            f.stipendMax = (v2 < 1000 || "k".equalsIgnoreCase(between.group(4))) ? v2 * 1000 : v2;
        }

        if (f.stipendMin == null && f.stipendMax == null) {
            Matcher above = Pattern.compile("(?:above|more than|greater than|atleast|at least|minimum|min|from)\\s*(\\d+)\\s*(k|000)?").matcher(cleanMsg);
            if (above.find()) {
                int val = Integer.parseInt(above.group(1));
                f.stipendMin = (val < 1000 || "k".equalsIgnoreCase(above.group(2))) ? val * 1000 : val;
            }

            Matcher below = Pattern.compile("(?:below|less than|under|maximum|max|upto|up to|below)\\s*(\\d+)\\s*(k|000)?").matcher(cleanMsg);
            if (below.find()) {
                int val = Integer.parseInt(below.group(1));
                f.stipendMax = (val < 1000 || "k".equalsIgnoreCase(below.group(2))) ? val * 1000 : val;
            }
        }

        // Exact stipend detection if no range found
        if (f.stipendMin == null && f.stipendMax == null) {
            Matcher exact = Pattern.compile("(\\b\\d{1,3}k\\b|\\b\\d{4,6}\\b)").matcher(cleanMsg);
            if (exact.find()) {
                String valStr = exact.group(1).toLowerCase();
                int val = Integer.parseInt(valStr.replace("k", ""));
                val = (valStr.contains("k") || val < 1000) ? val * 1000 : val;
                
                // If user says "20000 stipend" or "exact 20000"
                if (val >= 1000) {
                    if (cleanMsg.contains("exact") || cleanMsg.contains("only") || cleanMsg.contains("fixed") || cleanMsg.contains("specific")) {
                        f.stipendMin = val;
                        f.stipendMax = val;
                    } else {
                        // Default to a narrow range or exact if it's a specific round number
                        f.stipendMin = val;
                        // To be "accurate" as user requested, if they give a round number like 20000, 
                        // we show roles around that amount or at least that amount.
                        // Let's stick to 'at least' unless 'exact' is said, BUT we will prioritize the exact amount in sorting.
                    }
                }
            }
        }

        // ── City/Location detection ─────────────────────────────────────────
        Map<String, String> cityAliases = new LinkedHashMap<>();
        cityAliases.put("bangalore", "bangalore");
        cityAliases.put("bengaluru", "bangalore");
        cityAliases.put("banglore", "bangalore");
        cityAliases.put("mumbai", "mumbai");
        cityAliases.put("delhi", "delhi");
        cityAliases.put("hyderabad", "hyderabad");
        cityAliases.put("hydrabad", "hyderabad");
        cityAliases.put("pune", "pune");
        cityAliases.put("chennai", "chennai");
        cityAliases.put("gurgaon", "gurgaon");
        cityAliases.put("gurugram", "gurgaon");
        cityAliases.put("noida", "noida");
        cityAliases.put("kolkata", "kolkata");
        cityAliases.put("ahmedabad", "ahmedabad");
        cityAliases.put("jaipur", "jaipur");
        cityAliases.put("chandigarh", "chandigarh");
        cityAliases.put("lucknow", "lucknow");
        cityAliases.put("bhopal", "bhopal");
        cityAliases.put("indore", "indore");
        cityAliases.put("nagpur", "nagpur");
        cityAliases.put("patna", "patna");
        cityAliases.put("ranchi", "ranchi");
        cityAliases.put("raipur", "raipur");
        cityAliases.put("bhubaneswar", "bhubaneswar");
        cityAliases.put("cuttack", "cuttack");
        cityAliases.put("thiruvananthapuram", "thiruvananthapuram");
        cityAliases.put("trivandrum", "thiruvananthapuram");
        cityAliases.put("alappuzha", "alappuzha");
        cityAliases.put("kozhikode", "kozhikode");
        cityAliases.put("calicut", "kozhikode");
        cityAliases.put("coimbatore", "coimbatore");
        cityAliases.put("visakhapatnam", "visakhapatnam");
        cityAliases.put("vizag", "visakhapatnam");
        cityAliases.put("surat", "surat");
        cityAliases.put("vadodara", "vadodara");
        cityAliases.put("rajkot", "rajkot");
        cityAliases.put("shimla", "shimla");
        cityAliases.put("dehradun", "dehradun");
        cityAliases.put("guwahati", "guwahati");
        cityAliases.put("imphal", "imphal");
        cityAliases.put("agartala", "agartala");
        cityAliases.put("mysuru", "mysuru");
        cityAliases.put("mysore", "mysuru");
        cityAliases.put("hubli", "hubli");
        cityAliases.put("nashik", "nashik");
        cityAliases.put("aurangabad", "aurangabad");
        cityAliases.put("varanasi", "varanasi");
        cityAliases.put("agra", "agra");
        cityAliases.put("jodhpur", "jodhpur");

        String[] words = msg.split("\\s+");
        for (String word : words) {
            String w = word.replaceAll("[^a-z]", "");
            if (cityAliases.containsKey(w)) {
                f.city = cityAliases.get(w);
                f.cityRaw = word;
                break;
            }
        }

        // Check dynamic locations from DB if still null
        if (f.city == null) {
            Set<String> knownCities = allRecs.stream()
                .map(RecommendationResponse::getLocation)
                .filter(Objects::nonNull)
                .map(String::toLowerCase)
                .flatMap(loc -> Arrays.stream(loc.split("[,/|\\s]+")))
                .map(c -> c.replaceAll("[^a-z]", ""))
                .filter(c -> c.length() > 3 && !List.of("remote", "hybrid", "onsite", "work", "from", "home", "india").contains(c))
                .collect(Collectors.toSet());
            
            for (String word : words) {
                String w = word.replaceAll("[^a-z]", "");
                if (w.length() > 3 && knownCities.contains(w)) {
                    f.city = w;
                    f.cityRaw = word;
                    break;
                }
            }
        }

        // ── Mode detection ──────────────────────────────────────────────────
        if (msg.contains("remote")) f.mode = "remote";
        else if (msg.contains("hybrid")) f.mode = "hybrid";
        else if (msg.contains("onsite") || msg.contains("on-site") || msg.contains("offline")) f.mode = "onsite";

        // ── Role detection ──────────────────────────────────────────────────
        Map<String, String> roleMappings = new LinkedHashMap<>();
        roleMappings.put("product manager", "product manager");
        roleMappings.put("pm intern", "product manager");
        roleMappings.put("apm", "product manager");
        roleMappings.put("associate product", "product manager");
        roleMappings.put("software engineer", "software engineer");
        roleMappings.put("swe", "software engineer");
        roleMappings.put("backend", "backend");
        roleMappings.put("frontend", "frontend");
        roleMappings.put("full stack", "full stack");
        roleMappings.put("fullstack", "full stack");
        roleMappings.put("data science", "data science");
        roleMappings.put("data scientist", "data science");
        roleMappings.put("machine learning", "machine learning");
        roleMappings.put("ml intern", "machine learning");
        roleMappings.put("data analyst", "data analyst");
        roleMappings.put("business analyst", "business analyst");
        roleMappings.put("ui ux", "design");
        roleMappings.put("design intern", "design");
        roleMappings.put("devops", "devops");
        roleMappings.put("cloud", "cloud");
        roleMappings.put("android", "android");
        roleMappings.put("ios", "ios");
        roleMappings.put("mobile", "mobile");
        roleMappings.put("marketing", "marketing");
        roleMappings.put("operations", "operations");
        roleMappings.put("qa", "qa");
        roleMappings.put("quality assurance", "qa");
        roleMappings.put("cybersecurity", "security");
        roleMappings.put("security intern", "security");

        for (Map.Entry<String, String> entry : roleMappings.entrySet()) {
            if (msg.contains(entry.getKey())) {
                f.role = entry.getValue();
                break;
            }
        }

        if (f.role == null) {
            Matcher rolePhrase = Pattern.compile("(?:show|find|need|want|looking for|search)\\s+([a-z ]{3,45}?)\\s+internships?").matcher(msg);
            if (rolePhrase.find()) {
                String candidate = rolePhrase.group(1)
                        .replaceAll("\\b(remote|hybrid|onsite|on site|government|approved|bangalore|bengaluru|banglore|mumbai|delhi|hyderabad|pune|chennai)\\b", "")
                        .replaceAll("\\s+", " ")
                        .trim();
                if (candidate.length() >= 3) {
                    f.role = candidate;
                }
            }
        }

        // ── Govt approved detection ─────────────────────────────────────────
        if (msg.contains("government") || msg.contains("govt") || msg.contains("approved")
                || msg.contains("aicte") || msg.contains("ugc") || msg.contains("nasscom")
                || msg.contains("tulip") || msg.contains("nulm") || msg.contains("amrut")
                || msg.contains("sbm") || msg.contains("swachh") || msg.contains("day-nulm")
                || msg.contains("mohua") || msg.contains("urban learning") || msg.contains("municipal")) {
            f.govtApproved = true;
        }

        return f;
    }

    // ── Filter Application ──────────────────────────────────────────────────

    private List<RecommendationResponse> applyFilters(List<RecommendationResponse> recs, ParsedFilters f) {
        if (f.city != null && f.city.startsWith("___unknown___")) {
            // Unknown city — return empty so caller shows fallback
            return Collections.emptyList();
        }
        return recs.stream().filter(r -> {
            if (f.stipendMin != null && r.getStipend() < f.stipendMin) return false;
            if (f.stipendMax != null && r.getStipend() > f.stipendMax) return false;
            if (f.city != null && !normalize(r.getLocation()).contains(f.city)) return false;
            if (f.mode != null && !normalize(r.getMode()).contains(f.mode)) return false;
            if (f.govtApproved && !r.isGovernmentApproved()) return false;
            if (f.role != null) {
                String combined = normalize(r.getTitle()) + " " + normalize(r.getDescription()) + " "
                        + normalize(r.getCompanyName()) + " " + normalize(r.getOrganizationName());
                boolean roleMatch = combined.contains(f.role)
                        || r.getMatchedSkills().stream().anyMatch(s -> normalize(s).contains(f.role));
                if (!roleMatch) return false;
            }
            return true;
        }).collect(Collectors.toList());
    }

    private Comparator<RecommendationResponse> buildFilterAwareComparator(ParsedFilters filters) {
        Comparator<RecommendationResponse> comparator = Comparator
                .comparingDouble(RecommendationResponse::getScore)
                .reversed();

        if (filters.stipendMin != null && filters.stipendMax != null && filters.stipendMin.equals(filters.stipendMax)) {
            int target = filters.stipendMin;
            comparator = Comparator
                    .comparingInt((RecommendationResponse rec) -> Math.abs(rec.getStipend() - target))
                    .thenComparing(comparator);
        } else if (filters.stipendMin != null) {
            comparator = Comparator
                    .comparingInt((RecommendationResponse rec) -> rec.getStipend() >= filters.stipendMin ? 0 : 1)
                    .thenComparing(comparator);
        }

        if (filters.city != null) {
            comparator = Comparator
                    .comparingInt((RecommendationResponse rec) -> normalize(rec.getLocation()).contains(filters.city) ? 0 : 1)
                    .thenComparing(comparator);
        }

        if (filters.role != null) {
            comparator = Comparator
                    .comparingInt((RecommendationResponse rec) -> {
                        String combined = normalize(rec.getTitle()) + " " + normalize(rec.getDescription());
                        return combined.contains(filters.role) ? 0 : 1;
                    })
                    .thenComparing(comparator);
        }

        if (filters.govtApproved) {
            comparator = Comparator
                    .comparingInt((RecommendationResponse rec) -> rec.isGovernmentApproved() ? 0 : 1)
                    .thenComparing(comparator);
        }

        return comparator;
    }

    // ── Answer Generation ───────────────────────────────────────────────────

    private String buildAIAnswer(
            StudentProfile studentProfile,
            String originalMessage,
            String normalizedMessage,
            List<RecommendationResponse> topMatches,
            int totalMatches,
            ParsedFilters filters,
            boolean usedFallback,
            boolean locationNotFound
    ) {
        try {
            String prompt = buildOpenAIPrompt(studentProfile, originalMessage, topMatches,
                    totalMatches, filters, usedFallback, locationNotFound);
            List<Map<String, Object>> messages = List.of(
                    Map.of("role", "system", "content",
                            "You are the 'SkillPilot Career Counselor', an advanced AI at Lovely Professional University. "
                            + "Your goal is to match students with the most relevant internships from the 5,400+ active roles in the database (including 933 verified TULIP and civic-tech internships). "
                            + "1. ALWAYS analyze the student's skills and interests before recommending. "
                            + "2. Mention WHY a specific internship is a good fit (e.g., 'Matches your Java skills'). "
                            + "3. Be encouraging, precise, and professional. "
                            + "4. STRICTLY follow any constraints the user mentioned (e.g., if they ask for EXACT 20,000 stipend, only show those). "
                            + "5. If no exact match is found for a specific filter, explain why and offer the next best alternatives. "
                            + "6. If the user asks a follow-up question about an internship you just listed, answer based on the provided details."),
                    Map.of("role", "user", "content", prompt)
            );
            return openAIService.createChatAnswer(messages);
        } catch (Exception e) {
            return buildFallbackAnswer(topMatches, totalMatches, filters, usedFallback, locationNotFound);
        }
    }

    private String buildOpenAIPrompt(
            StudentProfile studentProfile,
            String originalMessage,
            List<RecommendationResponse> topMatches,
            int totalMatches,
            ParsedFilters filters,
            boolean usedFallback,
            boolean locationNotFound
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("Student profile:\n");
        sb.append("- Name: ").append(val(studentProfile.getName())).append("\n");
        sb.append("- University: ").append(val(studentProfile.getUniversityName())).append("\n");
        sb.append("- CGPA: ").append(studentProfile.getCgpa()).append("\n");
        sb.append("- Interests: ").append(val(studentProfile.getInterests())).append("\n");
        sb.append("- Skills: ").append(summarizeSkills(studentProfile)).append("\n\n");

        sb.append("Total matched internships in database: ").append(totalMatches).append("\n");

        if (usedFallback) {
            sb.append("IMPORTANT: The student requested specific filters (");
            List<String> filterDesc = new ArrayList<>();
            if (filters.stipendMin != null) filterDesc.add("min stipend Rs." + filters.stipendMin);
            if (filters.stipendMax != null) filterDesc.add("max stipend Rs." + filters.stipendMax);
            if (filters.cityRaw != null) filterDesc.add("city: " + filters.cityRaw);
            if (filters.mode != null) filterDesc.add("mode: " + filters.mode);
            if (filters.role != null) filterDesc.add("role: " + filters.role);
            if (filters.govtApproved) filterDesc.add("government approved only");
            sb.append(String.join(", ", filterDesc));
            sb.append(") but NO INTERNSHIPS MATCHED these filters perfectly. ")
              .append("You MUST clearly apologize and state that no exact matches were found for their filters. ")
              .append("Tell them you are showing the best alternative matches from the general pool instead.\n\n");
        } else if (filters.hasAnyFilter()) {
            sb.append("Applied filters: ");
            List<String> filterDesc = new ArrayList<>();
            if (filters.stipendMin != null) filterDesc.add("min stipend Rs." + filters.stipendMin);
            if (filters.stipendMax != null) filterDesc.add("max stipend Rs." + filters.stipendMax);
            if (filters.cityRaw != null) filterDesc.add("city: " + filters.cityRaw);
            if (filters.mode != null) filterDesc.add("mode: " + filters.mode);
            if (filters.role != null) filterDesc.add("role: " + filters.role);
            if (filters.govtApproved) filterDesc.add("government approved only");
            sb.append(String.join(", ", filterDesc)).append("\n");
            sb.append("Filtered results: ").append(topMatches.size()).append("\n\n");
        }

        sb.append("Top matching internships:\n");
        for (int i = 0; i < topMatches.size(); i++) {
            RecommendationResponse r = topMatches.get(i);
            sb.append(i + 1).append(". ").append(r.getTitle()).append("\n");
            sb.append("   Company: ").append(val(r.getCompanyName(), r.getOrganizationName())).append("\n");
            sb.append("   Location: ").append(val(r.getLocation())).append(" | Mode: ").append(val(r.getMode())).append("\n");
            sb.append("   Stipend: Rs.").append(r.getStipend()).append("/month\n");
            sb.append("   Deadline: ").append(r.getDeadline() == null ? "Open" : r.getDeadline()).append("\n");
            sb.append("   Match Score: ").append(String.format("%.0f", r.getScore())).append("%\n");
            sb.append("   Approved: ").append(r.isGovernmentApproved() ? "Yes (" + r.getApprovalAuthority() + ")" : "No").append("\n");
            sb.append("   Skills needed: ").append(r.getMatchedSkills().isEmpty() ? "General" : String.join(", ", r.getMatchedSkills())).append("\n");
            sb.append("   Why it matches: ").append(val(r.getReason())).append("\n\n");
        }

        sb.append("Student question: \"").append(originalMessage).append("\"\n\n");
        sb.append("As the SkillPilot AI, summarize the results. I have found ").append(totalMatches).append(" matches in total. ");
        sb.append("Explain the overall quality of these matches and highlight the top 3-5. Mention that the student can scroll down to see the FULL list of ").append(totalMatches).append(" roles. ");
        sb.append("End with career advice.");

        return sb.toString();
    }

    private String buildFallbackAnswer(
            List<RecommendationResponse> topMatches,
            int totalMatches,
            ParsedFilters filters,
            boolean usedFallback,
            boolean locationNotFound
    ) {
        List<String> lines = new ArrayList<>();

        if (usedFallback) {
            if (filters.cityRaw != null && !filters.cityRaw.isEmpty() && filters.stipendMin == null && filters.role == null) {
                lines.add("SkillPilot Notice: We currently don't have active internship listings in **" + filters.cityRaw + "**. Here are the best available alternatives for your profile:");
            } else if (filters.stipendMin != null && filters.stipendMin.equals(filters.stipendMax)) {
                lines.add("SkillPilot Notice: No internships found with the **exact stipend of Rs." + filters.stipendMin + "**. Here are the closest matches for you:");
            } else {
                lines.add("SkillPilot Notice: No internships perfectly matched all your filters. Showing the best alternative matches from our 5,400+ database:");
            }
        } else {
            String filterSummary = filters.stipendMin != null && filters.stipendMin.equals(filters.stipendMax) 
                ? "with exact Rs." + filters.stipendMin + " stipend"
                : filters.hasAnyFilter() ? "matching your filters" : "matching your profile";
            
            lines.add("SkillPilot Found " + topMatches.size() + " internships " + filterSummary + ":\n");
        }

        for (int i = 0; i < topMatches.size(); i++) {
            RecommendationResponse r = topMatches.get(i);
            lines.add((i + 1) + ". **" + r.getTitle() + "** at " + val(r.getCompanyName(), r.getOrganizationName())
                    + " | " + val(r.getLocation()) + " | " + val(r.getMode())
                    + " | Rs." + r.getStipend() + "/mo"
                    + " | " + (r.getDeadline() == null ? "Open deadline" : "Due: " + r.getDeadline())
                    + " | " + String.format("%.0f", r.getScore()) + "% match"
                    + (r.isGovernmentApproved() ? " [Govt Approved]" : ""));
        }

        if (topMatches.isEmpty()) {
            lines.add("No internships matched. Try removing filters or broadening your search.");
        } else {
            lines.add("\nTip: Try asking \"show remote PM internships in Bangalore\" or \"show stipend above 20000\"!");
        }

        return String.join("\n", lines);
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private String summarizeSkills(StudentProfile sp) {
        if (sp.getSkills() == null || sp.getSkills().isEmpty()) return "No skills listed";
        return sp.getSkills().stream()
                .map(s -> s.getName() == null ? "" : s.getName().trim())
                .filter(n -> !n.isBlank())
                .limit(6)
                .collect(Collectors.joining(", "));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ENGLISH);
    }

    private String val(String v) {
        return v == null || v.isBlank() ? "N/A" : v;
    }

    private String val(String primary, String fallback) {
        return (primary != null && !primary.isBlank()) ? primary : val(fallback);
    }
}
