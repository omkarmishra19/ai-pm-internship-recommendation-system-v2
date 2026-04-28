package com.omkar.internship.service;

import com.omkar.internship.dto.StudentProfileRequest;
import com.omkar.internship.dto.StudentProfileResponse;
import com.omkar.internship.entity.StudentProfile;
import com.omkar.internship.entity.User;
import com.omkar.internship.repository.StudentProfileRepository;
import com.omkar.internship.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StudentProfileService {

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    @Autowired
    private CareerSignalService careerSignalService;

    private static final String UPLOAD_DIR = "uploads/resumes/";

    @Transactional
    public StudentProfileResponse createProfile(StudentProfileRequest request, MultipartFile resume) {
        User user = userRepository.findByEmail(request.getUserEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        StudentProfile profile = new StudentProfile();
        profile.setCgpa(request.getCgpa());
        profile.setInterests(request.getInterests());
        profile.setName(request.getName());
        profile.setUniversityName(request.getUniversityName());
        profile.setUser(user);
        profile.setSkills(skillResolverService.resolveSkills(request.getSkillNames()));
        applyCareerInsights(profile, request, null);

        List<StudentProfile> existingProfiles = studentProfileRepository.findAllByUserEmail(request.getUserEmail());
        profile.setProfileIndex(existingProfiles.size() + 1);

        if (resume != null && !resume.isEmpty()) {
            String fileName = user.getId() + "_" + resume.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            try {
                Files.createDirectories(filePath.getParent());
                Files.copy(resume.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                profile.setResumeFilePath(filePath.toString());
                applyCareerInsights(profile, request, resume);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save resume file", e);
            }
        }

        StudentProfile savedProfile = studentProfileRepository.save(profile);
        return StudentProfileResponse.from(savedProfile);
    }

    @Transactional
    public StudentProfileResponse updateProfile(Long id, String email, StudentProfileRequest request, MultipartFile resume) {
        StudentProfile profile = studentProfileRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (!profile.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Access denied: You can only edit your own profile");
        }

        profile.setCgpa(request.getCgpa());
        profile.setInterests(request.getInterests());
        profile.setName(request.getName());
        profile.setUniversityName(request.getUniversityName());
        profile.setSkills(skillResolverService.resolveSkills(request.getSkillNames()));
        applyCareerInsights(profile, request, null);

        if (resume != null && !resume.isEmpty()) {
            String fileName = profile.getUser().getId() + "_" + resume.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR + fileName);
            try {
                Files.createDirectories(filePath.getParent());
                Files.copy(resume.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                profile.setResumeFilePath(filePath.toString());
                applyCareerInsights(profile, request, resume);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save resume file", e);
            }
        }

        StudentProfile savedProfile = studentProfileRepository.save(profile);
        return StudentProfileResponse.from(savedProfile);
    }

    @Transactional
    public void deleteProfile(Long id, String email) {
        StudentProfile profile = studentProfileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        if (!profile.getUser().getEmail().equals(email)) {
            throw new RuntimeException("Access denied: You can only delete your own profile");
        }

        studentProfileRepository.delete(profile);
        studentProfileRepository.flush();
        getValidUserProfiles(email);
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getProfile(Long id) {
        StudentProfile profile = getProfileEntity(id);
        return StudentProfileResponse.from(profile);
    }

    @Transactional
    public StudentProfileResponse getCurrentProfile(String email) {
        List<StudentProfile> profiles = getValidUserProfiles(email);
        if (profiles.isEmpty()) {
            throw new RuntimeException("Profile not found");
        }
        return StudentProfileResponse.from(profiles.get(profiles.size() - 1));
    }

    @Transactional(readOnly = true)
    public StudentProfile getProfileEntity(Long id) {
        return studentProfileRepository.findByIdWithSkills(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
    }

    @Transactional
    public StudentProfile getProfileEntityByEmail(String email) {
        List<StudentProfile> profiles = getValidUserProfiles(email);
        if (profiles.isEmpty()) {
            throw new RuntimeException("Profile not found");
        }
        return profiles.get(profiles.size() - 1);
    }

    @Transactional
    public StudentProfileResponse getProfileByIndex(String email, Integer index) {
        getValidUserProfiles(email);
        StudentProfile profile = studentProfileRepository.findByUserEmailAndProfileIndex(email, index)
                .orElseThrow(() -> new RuntimeException("Profile index " + index + " not found for user"));
        return StudentProfileResponse.from(profile);
    }

    @Transactional
    public List<StudentProfileResponse> getMyProfiles(String email) {
        return getValidUserProfiles(email).stream().map(StudentProfileResponse::from).toList();
    }

    private List<StudentProfile> getValidUserProfiles(String email) {
        List<StudentProfile> profiles = studentProfileRepository.findAllByUserEmail(email);
        boolean changed = false;
        for (int i = 0; i < profiles.size(); i++) {
            if (profiles.get(i).getProfileIndex() == null) {
                profiles.get(i).setProfileIndex(i + 1);
                changed = true;
            }
        }
        if (changed) {
            studentProfileRepository.saveAll(profiles);
        }
        return profiles;
    }

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllProfiles() {
        return studentProfileRepository.findAll().stream().map(StudentProfileResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long countProfiles() {
        return studentProfileRepository.count();
    }

    private void applyCareerInsights(StudentProfile profile, StudentProfileRequest request, MultipartFile resume) {
        Set<String> profileSignals = new LinkedHashSet<>();
        if (resume == null || resume.isEmpty()) {
            profileSignals.addAll(careerSignalService.parseStoredSkills(profile.getExtractedResumeSkills()));
        }

        if (request.getSkillNames() != null) {
            profileSignals.addAll(careerSignalService.canonicalizeSkills(request.getSkillNames()));
        }

        if (resume != null && !resume.isEmpty()) {
            profileSignals.addAll(extractSkillsFromResume(resume));
        }

        profile.setExtractedResumeSkills(String.join(", ", profileSignals));
        ReadinessAssessment assessment = assessReadiness(profileSignals, request.getInterests(), request.getCgpa());
        profile.setPmReadinessScore(assessment.overallScore());
        profile.setPmReadinessBreakdown(assessment.breakdown());
        profile.setPmReadinessSummary(buildPmReadinessSummary(
                assessment.overallScore(),
                assessment.categoryScores(),
                profileSignals
        ));
    }

    private Set<String> extractSkillsFromResume(MultipartFile resume) {
        String fileName = resume.getOriginalFilename() == null ? "" : resume.getOriginalFilename();
        String content = fileName;
        try {
            byte[] bytes = resume.getBytes();
            int limit = Math.min(bytes.length, 80_000);
            content += " " + new String(bytes, 0, limit);
        } catch (IOException ignored) {
            content = fileName;
        }

        return careerSignalService.extractKnownSkillsFromText(content);
    }

    private ReadinessAssessment assessReadiness(Set<String> baseSkills, String interests, Double cgpa) {
        Set<String> detectedSignals = careerSignalService.buildProfileSignals(baseSkills, interests, String.join(", ", baseSkills));

        Map<String, Integer> categoryScores = new LinkedHashMap<>();
        categoryScores.put("Coding languages", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.codingSignals(), 5));
        categoryScores.put("Communication", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.communicationSignals(), 5));
        categoryScores.put("Analytical skills", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.analyticsSignals(), 5));
        categoryScores.put("Project development and scaling", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.developmentSignals(), 7));
        categoryScores.put("Testing", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.testingSignals(), 4));
        categoryScores.put("Management skills", careerSignalService.scoreCategory(
                detectedSignals, careerSignalService.managementSignals(), 6));
        categoryScores.put("CGPA", scoreCgpaForReadiness(cgpa));

        double weighted = categoryScores.get("Coding languages") * 0.14
                + categoryScores.get("Communication") * 0.14
                + categoryScores.get("Analytical skills") * 0.18
                + categoryScores.get("Project development and scaling") * 0.20
                + categoryScores.get("Testing") * 0.08
                + categoryScores.get("Management skills") * 0.14
                + categoryScores.get("CGPA") * 0.12;

        long strongCategories = categoryScores.entrySet().stream()
                .filter(entry -> !"CGPA".equals(entry.getKey()) && entry.getValue() >= 60)
                .count();
        int balanceBonus = strongCategories >= 4 ? 4 : strongCategories >= 3 ? 2 : 0;
        int overall = Math.min(100, Math.max(0, (int) Math.round(weighted + balanceBonus)));

        String breakdown = categoryScores.entrySet().stream()
                .map(entry -> entry.getKey() + ":" + entry.getValue())
                .collect(Collectors.joining("|"));

        return new ReadinessAssessment(overall, breakdown, categoryScores);
    }

    private String buildPmReadinessSummary(int overallScore, Map<String, Integer> categoryScores, Set<String> detectedSignals) {
        String level = overallScore >= 85 ? "Industry-ready PM internship profile"
                : overallScore >= 70 ? "Strong PM internship readiness profile"
                : overallScore >= 55 ? "Developing PM internship readiness profile"
                : "Early PM internship readiness profile";

        List<Map.Entry<String, Integer>> ranked = categoryScores.entrySet().stream()
                .filter(entry -> !"CGPA".equals(entry.getKey()))
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .toList();

        String strengths = ranked.stream()
                .limit(2)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + "%)")
                .collect(Collectors.joining(", "));
        String improvements = ranked.stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(2)
                .map(entry -> entry.getKey() + " (" + entry.getValue() + "%)")
                .collect(Collectors.joining(", "));
        String evidence = detectedSignals.stream()
                .limit(10)
                .collect(Collectors.joining(", "));

        return level
                + ". Strongest sections: " + (strengths.isBlank() ? "not enough evidence yet" : strengths)
                + ". Improve next: " + (improvements.isBlank() ? "add stronger profile evidence" : improvements)
                + ". Signals detected from your profile/resume: "
                + (evidence.isBlank() ? "none yet." : evidence + ".");
    }

    private int scoreCgpaForReadiness(Double cgpa) {
        if (cgpa == null) return 45;
        if (cgpa >= 9.0) return 95;
        if (cgpa >= 8.5) return 88;
        if (cgpa >= 8.0) return 82;
        if (cgpa >= 7.5) return 74;
        if (cgpa >= 7.0) return 66;
        if (cgpa >= 6.0) return 56;
        return 42;
    }

    private record ReadinessAssessment(
            int overallScore,
            String breakdown,
            Map<String, Integer> categoryScores
    ) {
    }
}
