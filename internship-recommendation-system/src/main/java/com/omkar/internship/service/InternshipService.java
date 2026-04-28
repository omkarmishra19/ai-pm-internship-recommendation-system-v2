package com.omkar.internship.service;

import com.omkar.internship.dto.InternshipImportResponse;
import com.omkar.internship.dto.InternshipRequest;
import com.omkar.internship.dto.InternshipResponse;
import com.omkar.internship.dto.InternshipSearchResponse;
import com.omkar.internship.entity.Company;
import com.omkar.internship.entity.Internship;
import com.omkar.internship.repository.CompanyRepository;
import com.omkar.internship.repository.InternshipRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InternshipService {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    @Transactional
    public InternshipResponse createInternship(InternshipRequest request) {
        Company company = resolveCompany(request.getCompanyId(), request.getOrganizationName());
        Internship internship = new Internship();
        applyInternshipFields(internship, request, company);

        Internship savedInternship = internshipRepository.save(internship);
        return InternshipResponse.from(savedInternship);
    }

    @Transactional(readOnly = true)
    public List<InternshipResponse> getAllInternships() {
        List<Internship> internships = internshipRepository.findAll();
        // Eagerly initialize collections within the transaction
        internships.forEach(i -> {
            Hibernate.initialize(i.getEligibleBranches());
            Hibernate.initialize(i.getRequiredSkills());
        });
        return internships.stream().map(InternshipResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long countInternships() {
        return internshipRepository.count();
    }

    @Transactional(readOnly = true)
    public InternshipSearchResponse searchInternships(
            String search,
            String location,
            Integer minStipend,
            String company,
            int page,
            int size
    ) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 48);

        Pageable pageable = PageRequest.of(
                safePage,
                safeSize,
                Sort.by(
                        Sort.Order.desc("governmentApproved"),
                        Sort.Order.desc("stipend"),
                        Sort.Order.desc("id")
                )
        );

        Specification<Internship> specification = Specification.where(null);

        if (search != null && !search.isBlank()) {
            String normalizedSearch = likeValue(search);
            specification = specification.and((root, query, cb) -> {
                query.distinct(true);
                var skillJoin = root.join("requiredSkills", jakarta.persistence.criteria.JoinType.LEFT);
                return cb.or(
                        cb.like(cb.lower(root.get("title")), normalizedSearch),
                        cb.like(cb.lower(root.get("description")), normalizedSearch),
                        cb.like(cb.lower(root.get("organizationName")), normalizedSearch),
                        cb.like(cb.lower(root.get("location")), normalizedSearch),
                        cb.like(cb.lower(skillJoin.get("name")), normalizedSearch)
                );
            });
        }

        if (location != null && !location.isBlank()) {
            List<String> locationAliases = locationAliases(location);
            specification = specification.and((root, query, cb) -> {
                List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
                for (String alias : locationAliases) {
                    String likeAlias = "%" + alias + "%";
                    predicates.add(cb.like(cb.lower(root.get("location")), likeAlias));
                    predicates.add(cb.like(cb.lower(root.get("city")), likeAlias));
                    predicates.add(cb.like(cb.lower(root.get("state")), likeAlias));
                }
                return cb.or(predicates.toArray(new jakarta.persistence.criteria.Predicate[0]));
            });
        }

        if (minStipend != null) {
            specification = specification.and((root, query, cb) -> cb.ge(root.get("stipend"), minStipend));
        }

        if (company != null && !company.isBlank()) {
            String normalizedCompany = likeValue(company);
            specification = specification.and((root, query, cb) -> cb.like(cb.lower(root.get("organizationName")), normalizedCompany));
        }

        Page<Internship> internshipPage = internshipRepository.findAll(specification, pageable);
        internshipPage.getContent().forEach(i -> {
            Hibernate.initialize(i.getEligibleBranches());
            Hibernate.initialize(i.getRequiredSkills());
        });

        return new InternshipSearchResponse(
                internshipPage.getContent().stream().map(InternshipResponse::from).toList(),
                internshipPage.getTotalElements(),
                internshipPage.getNumber(),
                internshipPage.getSize(),
                internshipPage.getTotalPages(),
                internshipPage.hasNext()
        );
    }

    @Transactional
    public InternshipImportResponse importInternshipsFromCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("CSV file is required");
        }

        int importedCount = 0;
        int skippedCount = 0;

        try (Reader reader = new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8);
             CSVParser csvParser = CSVFormat.DEFAULT
                     .builder()
                     .setHeader()
                     .setSkipHeaderRecord(true)
                     .setIgnoreEmptyLines(true)
                     .setTrim(true)
                     .build()
                     .parse(reader)) {

            for (CSVRecord record : csvParser) {
                InternshipRequest request = mapCsvRecord(record);
                if (request.getTitle() == null || request.getTitle().isBlank()) {
                    skippedCount++;
                    continue;
                }

                String organizationName = normalizeText(request.getOrganizationName());
                String location = normalizeText(request.getLocation());
                LocalDate deadline = request.getDeadline();
                String sourceUrl = normalizeText(request.getSourceUrl());

                Optional<Internship> existingInternship = internshipRepository
                        .findFirstByTitleIgnoreCaseAndOrganizationNameIgnoreCaseAndLocationIgnoreCaseAndDeadlineAndSourceUrl(
                                request.getTitle(),
                                organizationName == null ? "" : organizationName,
                                location == null ? "" : location,
                                deadline,
                                sourceUrl
                        );

                if (existingInternship.isPresent()) {
                    skippedCount++;
                    continue;
                }

                Company company = resolveCompany(request.getCompanyId(), request.getOrganizationName());
                Internship internship = new Internship();
                applyInternshipFields(internship, request, company);
                internshipRepository.save(internship);
                importedCount++;
            }
        } catch (IOException ex) {
            throw new RuntimeException("Failed to read CSV file", ex);
        }

        return new InternshipImportResponse(
                importedCount,
                skippedCount,
                "Internship import completed"
        );
    }

    private void applyInternshipFields(Internship internship, InternshipRequest request, Company company) {
        internship.setTitle(request.getTitle());
        internship.setDescription(request.getDescription());
        internship.setStipend(request.getStipend());
        internship.setLocation(request.getLocation());
        internship.setState(request.getState());
        internship.setCity(request.getCity());
        internship.setCompany(company);
        internship.setOrganizationName(
                company != null ? company.getCompanyName() : request.getOrganizationName()
        );
        internship.setSourceName(request.getSourceName());
        internship.setSourceUrl(request.getSourceUrl());
        internship.setGovernmentApproved(Boolean.TRUE.equals(request.getGovernmentApproved()));
        internship.setApprovalAuthority(request.getApprovalAuthority());
        internship.setDeadline(request.getDeadline());
        internship.setMode(request.getMode());
        internship.setMinCgpa(request.getMinCgpa());
        internship.setEligibleBranches(normalizeList(request.getEligibleBranches()));
        internship.setRequiredSkills(skillResolverService.resolveSkills(request.getRequiredSkillNames()));
    }

    private Company resolveCompany(Long companyId, String organizationName) {
        if (companyId != null) {
            return companyRepository.findById(companyId).orElse(null);
        }

        if (organizationName == null || organizationName.isBlank()) {
            return null;
        }

        return companyRepository.findByCompanyNameIgnoreCase(organizationName.trim()).orElse(null);
    }

    private InternshipRequest mapCsvRecord(CSVRecord record) {
        InternshipRequest request = new InternshipRequest();
        request.setTitle(getCsvValue(record, "title"));
        request.setDescription(getCsvValue(record, "description"));
        request.setStipend(parseInteger(getCsvValue(record, "stipend")));
        request.setLocation(getCsvValue(record, "location"));
        request.setState(getCsvValue(record, "state"));
        request.setCity(getCsvValue(record, "city"));
        request.setOrganizationName(getCsvValue(record, "organizationName"));
        request.setSourceName(getCsvValue(record, "sourceName"));
        request.setSourceUrl(getCsvValue(record, "sourceUrl"));
        request.setGovernmentApproved(parseBoolean(getCsvValue(record, "governmentApproved")));
        request.setApprovalAuthority(getCsvValue(record, "approvalAuthority"));
        request.setDeadline(parseDate(getCsvValue(record, "deadline")));
        request.setMode(getCsvValue(record, "mode"));
        request.setMinCgpa(parseDouble(getCsvValue(record, "minCgpa")));
        request.setEligibleBranches(parseList(getCsvValue(record, "eligibleBranches")));
        request.setRequiredSkillNames(parseList(getCsvValue(record, "requiredSkillNames")));
        return request;
    }

    private String getCsvValue(CSVRecord record, String header) {
        return record.isMapped(header) ? normalizeText(record.get(header)) : null;
    }

    private String normalizeText(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private int parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return 0;
        }

        return Integer.parseInt(value.trim());
    }

    private Double parseDouble(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return Double.parseDouble(value.trim());
    }

    private Boolean parseBoolean(String value) {
        if (value == null || value.isBlank()) {
            return Boolean.FALSE;
        }

        String normalized = value.trim().toLowerCase(Locale.ENGLISH);
        return normalized.equals("true") || normalized.equals("yes") || normalized.equals("1");
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return LocalDate.parse(value.trim());
    }

    private List<String> parseList(String value) {
        if (value == null || value.isBlank()) {
            return Collections.emptyList();
        }

        return Arrays.stream(value.split("[,|]"))
                .map(String::trim)
                .filter(entry -> !entry.isBlank())
                .distinct()
                .collect(Collectors.toList());
    }

    private List<String> normalizeList(List<String> values) {
        if (values == null) {
            return Collections.emptyList();
        }

        return values.stream()
                .map(this::normalizeText)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .toList();
    }

    private String likeValue(String value) {
        return "%" + value.trim().toLowerCase(Locale.ENGLISH) + "%";
    }

    private List<String> locationAliases(String value) {
        String normalized = value.trim().toLowerCase(Locale.ENGLISH);
        if (normalized.contains("banglore") || normalized.contains("bangalore") || normalized.contains("bengaluru")) {
            return List.of("bangalore", "banglore", "bengaluru");
        }
        if (normalized.contains("bombay") || normalized.contains("mumbai")) {
            return List.of("mumbai", "bombay");
        }
        if (normalized.contains("new delhi") || normalized.equals("delhi")) {
            return List.of("delhi", "new delhi");
        }
        return List.of(normalized);
    }
}
