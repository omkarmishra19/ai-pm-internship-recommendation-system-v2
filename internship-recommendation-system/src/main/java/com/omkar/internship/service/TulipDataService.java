package com.omkar.internship.service;

import com.omkar.internship.entity.Internship;
import com.omkar.internship.repository.InternshipRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class TulipDataService {

    @Autowired
    private InternshipRepository internshipRepository;

    @Autowired
    private SkillResolverService skillResolverService;

    private static final String SOURCE_NAME = "TULIP - The Urban Learning Internship Programme";
    private static final String SOURCE_URL = "https://tulip.urbanlearning.gov.in";
    private static final String APPROVAL_AUTHORITY = "Ministry of Housing and Urban Affairs (MoHUA)";

    private static final Map<String, List<String>> GOV_SKILL_BUCKETS = new LinkedHashMap<>();

    static {
        GOV_SKILL_BUCKETS.put("EGovernance",       List.of("E-Governance", "Digital India", "MIS", "ICT", "Government Portals", "Data Entry"));
        GOV_SKILL_BUCKETS.put("WaterMgmt",          List.of("Water Supply", "Sewerage", "Sanitation", "AMRUT", "Urban Infrastructure", "Civil Engineering"));
        GOV_SKILL_BUCKETS.put("GovtFinance",        List.of("Municipal Finance", "Budgeting", "Financial Planning", "Public Finance", "Excel", "Tally"));
        GOV_SKILL_BUCKETS.put("CapacityBuilding",   List.of("Training", "Capacity Building", "Community Mobilization", "Communication", "Documentation"));
        GOV_SKILL_BUCKETS.put("UrbanPlanning",      List.of("Urban Planning", "GIS", "AutoCAD", "Remote Sensing", "Land Use", "Town Planning"));
        GOV_SKILL_BUCKETS.put("CivilEngineering",   List.of("Civil Engineering", "Construction Management", "Structural Design", "AutoCAD", "Project Management"));
        GOV_SKILL_BUCKETS.put("SocialWork",         List.of("Social Work", "Community Development", "NGO", "Field Work", "Communication", "Stakeholder Management"));
        GOV_SKILL_BUCKETS.put("Marketing",          List.of("Marketing", "Brand Management", "Market Research", "Communication", "Presentation"));
        GOV_SKILL_BUCKETS.put("SocialMedia",        List.of("Social Media", "Digital Marketing", "Content Writing", "Canva", "SEO"));
        GOV_SKILL_BUCKETS.put("BusinessDev",        List.of("Business Development", "Stakeholder Management", "Partnership", "Communication", "Excel"));
        GOV_SKILL_BUCKETS.put("WasteMgmt",          List.of("Solid Waste Management", "Swachh Bharat", "Waste Segregation", "Environment", "Community Mobilization"));
        GOV_SKILL_BUCKETS.put("DataEntry",          List.of("Data Entry", "MS Office", "Excel", "MIS Reporting", "Documentation"));
        GOV_SKILL_BUCKETS.put("GovtPM",             List.of("Product Management", "Project Management", "Strategy", "Policy Analysis", "Urban Governance", "Stakeholder Management"));
        GOV_SKILL_BUCKETS.put("Environmental",      List.of("Environmental Science", "Climate Change", "Sustainability", "Green Infrastructure", "GIS"));
        GOV_SKILL_BUCKETS.put("WebDev",             List.of("Web Development", "JavaScript", "HTML", "CSS", "React", "Android", "Mobile App Development", "Git"));
        GOV_SKILL_BUCKETS.put("Livelihood",         List.of("Livelihood Development", "Community Development", "NULM", "Microfinance", "SHG", "Field Work", "Social Work"));
        GOV_SKILL_BUCKETS.put("LegalAdmin",         List.of("Legal", "Policy Drafting", "Government Law", "RTI", "Compliance", "Documentation", "MS Office"));
    }

    // Each entry: { title, skillBucket, orgName, city, state, mode, stipend, minCgpa }
    private static final Object[][] TULIP_ENTRIES = {

        // ── Delhi ULBs ─────────────────────────────────────────────────────────
        {"Urban PM Intern – Smart City Mission",            "GovtPM",        "South Delhi Municipal Corporation",              "Delhi",           "Delhi",              "Onsite",  12000, 6.5},
        {"E-Governance Intern – Digitisation Drive",        "EGovernance",   "North Delhi Municipal Corporation",              "Delhi",           "Delhi",              "Hybrid",  10000, 6.0},
        {"GIS & Urban Mapping Intern",                      "UrbanPlanning", "Delhi Development Authority",                    "Delhi",           "Delhi",              "Onsite",  11000, 6.5},
        {"Social Media & Communication Intern",             "SocialMedia",   "East Delhi Municipal Corporation",               "Delhi",           "Delhi",              "Hybrid",   8000, 6.0},
        {"Solid Waste Management Intern",                   "WasteMgmt",     "North Delhi Municipal Corporation",              "Delhi",           "Delhi",              "Onsite",   9000, 6.0},
        {"Municipal Finance Intern",                        "GovtFinance",   "Delhi Cantonment Board",                         "Delhi",           "Delhi",              "Onsite",  10000, 6.5},
        {"Water Supply & Sanitation Intern",                "WaterMgmt",     "Delhi Jal Board",                                "Delhi",           "Delhi",              "Onsite",  11000, 6.5},
        {"Community Development Intern – NULM",             "SocialWork",    "South Delhi Municipal Corporation",              "Delhi",           "Delhi",              "Hybrid",   8000, 6.0},
        {"Urban Planning Intern – Master Plan 2041",        "UrbanPlanning", "Delhi Development Authority",                    "Delhi",           "Delhi",              "Onsite",  12000, 7.0},
        {"Digital India Content Intern",                    "EGovernance",   "Municipal Corporation of Delhi",                 "Delhi",           "Delhi",              "Remote",   9000, 6.0},
        {"Website Development Intern – DAY-NULM",          "WebDev",        "Directorate of Urban Local Bodies Delhi",        "Delhi",           "Delhi",              "Hybrid",  10000, 6.0},
        {"Mobile App Dev Intern – Civic Tech",              "WebDev",        "Delhi Smart City Project Office",               "Delhi",           "Delhi",              "Hybrid",  11000, 6.5},
        {"Legal & Compliance Intern – MCD",                 "LegalAdmin",    "Municipal Corporation of Delhi",                 "Delhi",           "Delhi",              "Onsite",   9500, 6.5},
        {"Livelihood Mapping Intern – DAY-NULM",            "Livelihood",    "DAY-NULM Delhi State Mission",                  "Delhi",           "Delhi",              "Onsite",   8000, 6.0},
        {"PM SVANidhi Scheme Intern",                       "GovtPM",        "Municipal Corporation of Delhi",                 "Delhi",           "Delhi",              "Onsite",   9000, 6.0},
        {"Urban Health & WASH Intern",                      "WaterMgmt",     "Delhi Urban Shelter Improvement Board",          "Delhi",           "Delhi",              "Onsite",   9500, 6.5},
        {"Social Welfare Intern – DUSIB",                   "SocialWork",    "Delhi Urban Shelter Improvement Board",          "Delhi",           "Delhi",              "Onsite",   9000, 6.0},
        {"Environmental Monitoring Intern – DDA",           "Environmental", "Delhi Development Authority",                    "Delhi",           "Delhi",              "Onsite",  10000, 6.5},
        {"E-Procurement Intern – Smart City",               "EGovernance",   "Delhi Smart City Project Office",               "Delhi",           "Delhi",              "Hybrid",   9500, 6.5},
        {"Capacity Building Trainer Intern – ULBs",         "CapacityBuilding","National Urban Livelihoods Mission",          "Delhi",           "Delhi",              "Remote",  10000, 6.5},
        {"Urban Data Analytics Intern – TULIP",             "GovtPM",        "National Institute of Urban Affairs",            "Delhi",           "Delhi",              "Remote",  12000, 7.0},
        {"Climate Change & Urban Resilience Intern",        "Environmental", "National Institute of Urban Affairs",            "Delhi",           "Delhi",              "Remote",  11000, 6.5},
        {"Urban Finance Intern – Smart City Mission",       "GovtFinance",   "Smart Cities Mission – MoHUA",                  "Delhi",           "Delhi",              "Hybrid",  13000, 7.0},
        {"Digital Governance Intern – AMRUT 2.0",          "EGovernance",   "AMRUT Mission Directorate – MoHUA",             "Delhi",           "Delhi",              "Hybrid",  12000, 7.0},
        {"Swachh Bharat Mission PM Intern",                 "GovtPM",        "Swachh Bharat Mission – MoHUA",                 "Delhi",           "Delhi",              "Hybrid",  13000, 7.0},
        {"Urban Transport Policy Intern",                   "GovtPM",        "Ministry of Housing and Urban Affairs",          "Delhi",           "Delhi",              "Hybrid",  13000, 7.5},

        // ── Mumbai / Maharashtra ───────────────────────────────────────────────
        {"Smart City PM Intern",                            "GovtPM",        "Brihanmumbai Municipal Corporation",             "Mumbai",          "Maharashtra",        "Onsite",  15000, 7.0},
        {"Urban Infrastructure Intern – AMRUT 2.0",        "WaterMgmt",     "Brihanmumbai Municipal Corporation",             "Mumbai",          "Maharashtra",        "Hybrid",  13000, 6.5},
        {"E-Governance Intern – myCitizen Portal",          "EGovernance",   "Thane Municipal Corporation",                    "Thane",           "Maharashtra",        "Hybrid",  10000, 6.0},
        {"GIS Mapping Intern – Ward Planning",              "UrbanPlanning", "Pune Municipal Corporation",                     "Pune",            "Maharashtra",        "Onsite",  11000, 6.5},
        {"Swachh Bharat Intern – SWM Operations",          "WasteMgmt",     "Nagpur Municipal Corporation",                   "Nagpur",          "Maharashtra",        "Onsite",   9000, 6.0},
        {"Municipal Finance Analyst Intern",                "GovtFinance",   "Nashik Municipal Corporation",                   "Nashik",          "Maharashtra",        "Onsite",  10000, 6.5},
        {"Social Work Intern – DAY-NULM",                  "SocialWork",    "Pune Municipal Corporation",                     "Pune",            "Maharashtra",        "Onsite",   8500, 6.0},
        {"Urban Policy Research Intern",                    "GovtPM",        "Maharashtra Urban Development Authority",         "Mumbai",          "Maharashtra",        "Hybrid",  14000, 7.5},
        {"Climate Resilience Intern – MCGM",               "Environmental", "Brihanmumbai Municipal Corporation",             "Mumbai",          "Maharashtra",        "Hybrid",  13000, 7.0},
        {"Capacity Building Intern – Urban Poor",           "CapacityBuilding","Aurangabad Municipal Corporation",            "Aurangabad",      "Maharashtra",        "Onsite",   8000, 6.0},
        {"Website Dev Intern – DAY-NULM Maharashtra",      "WebDev",        "DAY-NULM Maharashtra State Mission",            "Mumbai",          "Maharashtra",        "Hybrid",  10000, 6.0},
        {"Livelihood Intern – SHG Development",             "Livelihood",    "Nashik Municipal Corporation",                   "Nashik",          "Maharashtra",        "Onsite",   8000, 6.0},
        {"Data Entry & MIS Intern – ULB",                  "DataEntry",     "Nashik Municipal Corporation",                   "Nashik",          "Maharashtra",        "Onsite",   7500, 5.5},
        {"Solid Waste Data Analytics Intern",               "WasteMgmt",     "Pune Smart City Development Corporation",        "Pune",            "Maharashtra",        "Hybrid",  10000, 6.5},
        {"Community Development Intern – PMAY Urban",      "SocialWork",    "Pradhan Mantri Awas Yojana – Urban",            "Mumbai",          "Maharashtra",        "Hybrid",  10000, 6.5},
        {"Housing Policy Intern – PMAY Urban",             "GovtPM",        "National Urban Housing Fund",                    "Mumbai",          "Maharashtra",        "Hybrid",  12000, 7.0},
        {"Business Dev Intern – PPP Projects",             "BusinessDev",   "Chennai Smart City Limited",                     "Chennai",         "Tamil Nadu",         "Hybrid",  10500, 6.5},
        {"Social Media Intern – Swachh Bharat Campaign",   "SocialMedia",   "Malegaon Municipal Corporation",                 "Malegaon",        "Maharashtra",        "Remote",   8000, 6.0},
        {"SWM Field Operations Intern",                     "WasteMgmt",     "Kolhapur Municipal Corporation",                 "Kolhapur",        "Maharashtra",        "Onsite",   8500, 6.0},
        {"Urban Finance & Revenue Intern",                  "GovtFinance",   "Solapur Municipal Corporation",                  "Solapur",         "Maharashtra",        "Onsite",   9000, 6.5},
        {"E-Governance Intern – Amravati Smart City",      "EGovernance",   "Amravati Municipal Corporation",                 "Amravati",        "Maharashtra",        "Hybrid",   8500, 6.0},
        {"GIS Planning Intern – CIDCO",                    "UrbanPlanning", "City and Industrial Development Corporation",     "Navi Mumbai",     "Maharashtra",        "Onsite",  11000, 6.5},
        {"Livelihood Entrepreneurship Intern – NULM",      "Livelihood",    "Akola Municipal Corporation",                    "Akola",           "Maharashtra",        "Onsite",   8000, 6.0},
        {"Water Treatment Intern – AMRUT",                 "WaterMgmt",     "Latur Municipal Corporation",                    "Latur",           "Maharashtra",        "Onsite",   9000, 6.5},

        // ── Bengaluru / Karnataka ─────────────────────────────────────────────
        {"Smart City Strategy Intern",                      "GovtPM",        "Bruhat Bengaluru Mahanagara Palike",             "Bengaluru",       "Karnataka",          "Hybrid",  15000, 7.0},
        {"Solid Waste Management Intern – BBMP",           "WasteMgmt",     "Bruhat Bengaluru Mahanagara Palike",             "Bengaluru",       "Karnataka",          "Onsite",  10000, 6.0},
        {"Urban Mobility Intern – Metro Connectivity",     "UrbanPlanning", "Bengaluru Metropolitan Region Development Authority","Bengaluru",    "Karnataka",          "Hybrid",  12000, 6.5},
        {"E-Governance Intern – Sahaaya Portal",           "EGovernance",   "Bruhat Bengaluru Mahanagara Palike",             "Bengaluru",       "Karnataka",          "Hybrid",  10000, 6.0},
        {"Water Supply Intern – BWSSB",                    "WaterMgmt",     "Bengaluru Water Supply and Sewerage Board",      "Bengaluru",       "Karnataka",          "Onsite",  11000, 6.5},
        {"Community Development Intern",                   "SocialWork",    "Mysuru City Corporation",                        "Mysuru",          "Karnataka",          "Onsite",   8000, 6.0},
        {"GIS Urban Analytics Intern",                     "UrbanPlanning", "Hubli-Dharwad Municipal Corporation",            "Hubli",           "Karnataka",          "Onsite",   9000, 6.5},
        {"Urban Planning Intern – Belagavi",               "UrbanPlanning", "Belagavi City Corporation",                      "Belagavi",        "Karnataka",          "Onsite",   9500, 6.5},
        {"NULM Social Mobilization Intern",                "SocialWork",    "Mangaluru City Corporation",                     "Mangaluru",       "Karnataka",          "Onsite",   8500, 6.0},
        {"PM SVANidhi Intern – Street Vendors",            "GovtPM",        "Davangere City Corporation",                     "Davangere",       "Karnataka",          "Onsite",   8500, 6.0},
        {"SWM Field Operations Intern – Karnataka",        "WasteMgmt",     "Shivamogga City Municipal Council",              "Shivamogga",      "Karnataka",          "Onsite",   8000, 6.0},
        {"Livelihood Intern – SHG Karnataka",              "Livelihood",    "Karnataka State Livelihoods Mission",           "Bengaluru",       "Karnataka",          "Onsite",   8500, 6.0},
        {"Environmental Sustainability Intern",            "Environmental", "Centre for Urban Studies",                       "Bengaluru",       "Karnataka",          "Hybrid",  10000, 6.5},
        {"E-Governance Content Intern – Kalaburagi",       "EGovernance",   "Kalaburagi Urban Development Authority",         "Kalaburagi",      "Karnataka",          "Hybrid",   8000, 6.0},
        {"Smart City IT Intern – Tumakuru",                "WebDev",        "Tumakuru City Municipal Council",                "Tumakuru",        "Karnataka",          "Hybrid",   9000, 6.0},

        // ── Chennai / Tamil Nadu ──────────────────────────────────────────────
        {"Smart City PM Intern – Chennai",                 "GovtPM",        "Greater Chennai Corporation",                    "Chennai",         "Tamil Nadu",         "Hybrid",  14000, 7.0},
        {"Swachh Bharat – SWM Intern",                    "WasteMgmt",     "Greater Chennai Corporation",                    "Chennai",         "Tamil Nadu",         "Onsite",   9500, 6.0},
        {"Urban Water Management Intern",                  "WaterMgmt",     "Chennai Metropolitan Water Supply and Sewerage Board","Chennai",   "Tamil Nadu",         "Onsite",  11000, 6.5},
        {"E-Governance Intern – e-Sevai",                 "EGovernance",   "Coimbatore City Municipal Corporation",           "Coimbatore",      "Tamil Nadu",         "Hybrid",   9000, 6.0},
        {"Social Media & Communications Intern",          "SocialMedia",   "Greater Chennai Corporation",                    "Chennai",         "Tamil Nadu",         "Hybrid",   8000, 6.0},
        {"Municipal Finance Intern",                       "GovtFinance",   "Madurai Municipal Corporation",                  "Madurai",         "Tamil Nadu",         "Onsite",   9500, 6.5},
        {"Urban Planning Intern – CMDA",                  "UrbanPlanning", "Chennai Metropolitan Development Authority",      "Chennai",         "Tamil Nadu",         "Onsite",  11000, 7.0},
        {"Civil Works Monitoring Intern",                  "CivilEngineering","Chennai Smart City Limited",                  "Chennai",         "Tamil Nadu",         "Onsite",  11000, 6.5},
        {"Sustainability & Green City Intern",             "Environmental", "Coimbatore Smart City Limited",                  "Coimbatore",      "Tamil Nadu",         "Hybrid",   9500, 6.5},
        {"Community Mobilization Intern – NULM TN",       "SocialWork",    "Salem Corporation",                              "Salem",           "Tamil Nadu",         "Onsite",   8000, 6.0},
        {"Smart City Intern – Tirupur",                   "GovtPM",        "Tirupur City Municipal Corporation",             "Tirupur",         "Tamil Nadu",         "Hybrid",  10000, 6.5},
        {"Urban Infrastructure Intern – AMRUT",           "WaterMgmt",     "Tiruchirappalli City Municipal Corporation",      "Tiruchirappalli", "Tamil Nadu",         "Onsite",   9500, 6.5},
        {"SWM Intern – Clean City Drive",                 "WasteMgmt",     "Tirunelveli Corporation",                        "Tirunelveli",     "Tamil Nadu",         "Onsite",   8500, 6.0},
        {"E-Service Intern – TNUIFSL",                    "EGovernance",   "Tamil Nadu Urban Infrastructure Financial Services Ltd","Chennai",  "Tamil Nadu",         "Hybrid",  10000, 6.5},
        {"GIS Mapping Intern – CMDA",                     "UrbanPlanning", "Chennai Metropolitan Development Authority",      "Chennai",         "Tamil Nadu",         "Onsite",  10000, 6.5},
        {"Livelihood Intern – TNULM",                     "Livelihood",    "Tamil Nadu Urban Livelihoods Mission",           "Vellore",         "Tamil Nadu",         "Onsite",   8000, 6.0},

        // ── Hyderabad / Telangana & AP ─────────────────────────────────────────
        {"Smart City Intern – Hyderabad",                 "GovtPM",        "Greater Hyderabad Municipal Corporation",         "Hyderabad",       "Telangana",          "Hybrid",  14000, 7.0},
        {"E-Governance Intern – T-App Folio",             "EGovernance",   "Greater Hyderabad Municipal Corporation",         "Hyderabad",       "Telangana",          "Hybrid",  11000, 6.5},
        {"Solid Waste Management Intern",                  "WasteMgmt",     "Hyderabad Metropolitan Development Authority",    "Hyderabad",       "Telangana",          "Onsite",   9500, 6.0},
        {"Urban Planning Intern – HMDA",                  "UrbanPlanning", "Hyderabad Metropolitan Development Authority",    "Hyderabad",       "Telangana",          "Onsite",  11000, 6.5},
        {"Community Mobilization Intern – NULM",          "SocialWork",    "Visakhapatnam Municipal Corporation",             "Visakhapatnam",   "Andhra Pradesh",     "Onsite",   8500, 6.0},
        {"Water Supply Intern – VUDA",                    "WaterMgmt",     "Visakhapatnam Urban Development Authority",       "Visakhapatnam",   "Andhra Pradesh",     "Onsite",  10000, 6.5},
        {"GIS & Remote Sensing Intern – TULIP",           "UrbanPlanning", "National Remote Sensing Centre",                 "Hyderabad",       "Telangana",          "Onsite",  12000, 7.0},
        {"Project Management Intern – Infrastructure",    "GovtPM",        "Visakhapatnam Smart City Corporation",            "Visakhapatnam",   "Andhra Pradesh",     "Hybrid",  11000, 7.0},
        {"Smart City PM Intern – Warangal",               "GovtPM",        "Warangal Municipal Corporation",                 "Warangal",        "Telangana",          "Hybrid",  10000, 6.5},
        {"SWM Intern – Karimnagar",                       "WasteMgmt",     "Karimnagar Municipal Corporation",               "Karimnagar",      "Telangana",          "Onsite",   8500, 6.0},
        {"NULM Social Work Intern – Nizamabad",           "SocialWork",    "Nizamabad Municipal Corporation",                "Nizamabad",       "Telangana",          "Onsite",   8000, 6.0},
        {"Urban Finance Intern – GHMC",                   "GovtFinance",   "Greater Hyderabad Municipal Corporation",         "Hyderabad",       "Telangana",          "Onsite",  10500, 6.5},
        {"E-Governance Intern – AP Smart Governance",     "EGovernance",   "Andhra Pradesh Smart Cities",                    "Vijayawada",      "Andhra Pradesh",     "Hybrid",   9500, 6.0},
        {"Urban Planning Intern – VGTM",                  "UrbanPlanning", "VGTM Urban Development Authority",               "Vijayawada",      "Andhra Pradesh",     "Onsite",  10000, 6.5},
        {"Livelihood Intern – AP NULM",                   "Livelihood",    "AP State Urban Development Authority",           "Tirupati",        "Andhra Pradesh",     "Onsite",   8000, 6.0},

        // ── Kolkata / West Bengal ─────────────────────────────────────────────
        {"Smart City Strategy Intern",                    "GovtPM",        "Kolkata Municipal Corporation",                   "Kolkata",         "West Bengal",        "Hybrid",  12000, 7.0},
        {"E-Governance Intern – KMC Services",            "EGovernance",   "Kolkata Municipal Corporation",                   "Kolkata",         "West Bengal",        "Hybrid",   9500, 6.0},
        {"Urban Infrastructure Intern – KMDA",            "WaterMgmt",     "Kolkata Metropolitan Development Authority",      "Kolkata",         "West Bengal",        "Onsite",  10000, 6.5},
        {"Swachh Bharat Intern",                          "WasteMgmt",     "Kolkata Municipal Corporation",                   "Kolkata",         "West Bengal",        "Onsite",   8500, 6.0},
        {"Social Work Intern – DAY-NULM",                 "SocialWork",    "Howrah Municipal Corporation",                   "Howrah",          "West Bengal",        "Onsite",   8000, 6.0},
        {"Climate Risk & Urban Adaptation Intern",        "Environmental", "Kolkata Metropolitan Development Authority",      "Kolkata",         "West Bengal",        "Hybrid",  10000, 6.5},
        {"Urban Planning Intern – KMDA",                  "UrbanPlanning", "Kolkata Metropolitan Development Authority",      "Kolkata",         "West Bengal",        "Onsite",  10000, 6.5},
        {"SWM Intern – Durgapur",                         "WasteMgmt",     "Durgapur Municipal Corporation",                 "Durgapur",        "West Bengal",        "Onsite",   8000, 6.0},
        {"Community Development Intern – Siliguri",       "SocialWork",    "Siliguri Municipal Corporation",                 "Siliguri",        "West Bengal",        "Onsite",   8000, 6.0},
        {"E-Governance Intern – Asansol",                 "EGovernance",   "Asansol Municipal Corporation",                  "Asansol",         "West Bengal",        "Hybrid",   8000, 6.0},

        // ── Jaipur / Rajasthan ────────────────────────────────────────────────
        {"Smart City PM Intern – Jaipur",                 "GovtPM",        "Jaipur Smart City Limited",                      "Jaipur",          "Rajasthan",          "Hybrid",  12000, 7.0},
        {"E-Governance Intern – Rajasthan IT",            "EGovernance",   "Jaipur Municipal Corporation",                   "Jaipur",          "Rajasthan",          "Hybrid",   9000, 6.0},
        {"Solid Waste Management Intern",                  "WasteMgmt",     "Jodhpur Municipal Corporation",                  "Jodhpur",         "Rajasthan",          "Onsite",   8500, 6.0},
        {"Water Supply Intern – PHED",                    "WaterMgmt",     "Jaipur Development Authority",                   "Jaipur",          "Rajasthan",          "Onsite",  10000, 6.5},
        {"Urban Planning Intern – JDA",                   "UrbanPlanning", "Jaipur Development Authority",                   "Jaipur",          "Rajasthan",          "Onsite",  10500, 6.5},
        {"Urban Finance & Revenue Intern",                "GovtFinance",   "Jaipur Smart City Limited",                      "Jaipur",          "Rajasthan",          "Onsite",  10000, 6.5},
        {"Smart City PM Intern – Kota",                   "GovtPM",        "Kota Municipal Corporation",                     "Kota",            "Rajasthan",          "Hybrid",  10000, 6.5},
        {"Urban Planning Intern – Ajmer",                 "UrbanPlanning", "Ajmer Municipal Corporation",                    "Ajmer",           "Rajasthan",          "Onsite",   9000, 6.5},
        {"NULM Social Mobilization Intern – Bikaner",     "SocialWork",    "Bikaner Municipal Corporation",                  "Bikaner",         "Rajasthan",          "Onsite",   8000, 6.0},
        {"SWM Data Entry Intern – Udaipur",               "DataEntry",     "Udaipur Municipal Corporation",                  "Udaipur",         "Rajasthan",          "Onsite",   7500, 5.5},
        {"E-Governance Intern – Bharatpur",               "EGovernance",   "Bharatpur Municipal Council",                    "Bharatpur",       "Rajasthan",          "Hybrid",   8000, 6.0},
        {"Livelihood Intern – Rajasthan NULM",            "Livelihood",    "Rajasthan Urban Livelihoods Mission",            "Jaipur",          "Rajasthan",          "Onsite",   8000, 6.0},

        // ── Lucknow / Uttar Pradesh ───────────────────────────────────────────
        {"Smart City PM Intern – Lucknow",                "GovtPM",        "Lucknow Smart City Limited",                     "Lucknow",         "Uttar Pradesh",      "Hybrid",  11000, 6.5},
        {"E-Governance Intern – LMC",                     "EGovernance",   "Lucknow Municipal Corporation",                  "Lucknow",         "Uttar Pradesh",      "Hybrid",   9000, 6.0},
        {"Capacity Building Intern – NULM",               "CapacityBuilding","Lucknow Municipal Corporation",               "Lucknow",         "Uttar Pradesh",      "Onsite",   8000, 6.0},
        {"GIS Urban Mapping Intern",                      "UrbanPlanning", "Varanasi Smart City Limited",                    "Varanasi",        "Uttar Pradesh",      "Onsite",   9500, 6.5},
        {"Solid Waste Intern – SBM",                      "WasteMgmt",     "Agra Municipal Corporation",                    "Agra",            "Uttar Pradesh",      "Onsite",   8500, 6.0},
        {"GIS Infrastructure Mapping Intern",             "UrbanPlanning", "Lucknow Development Authority",                  "Lucknow",         "Uttar Pradesh",      "Onsite",  10000, 6.5},
        {"Community Sanitation Intern – SBM",             "WasteMgmt",     "Agra Smart City Limited",                       "Agra",            "Uttar Pradesh",      "Onsite",   8500, 6.0},
        {"Smart City PM Intern – Kanpur",                 "GovtPM",        "Kanpur Smart City Limited",                      "Kanpur",          "Uttar Pradesh",      "Hybrid",  10500, 6.5},
        {"E-Governance Intern – KNN",                     "EGovernance",   "Kanpur Nagar Nigam",                             "Kanpur",          "Uttar Pradesh",      "Hybrid",   8500, 6.0},
        {"Urban Planning Intern – Prayagraj",             "UrbanPlanning", "Prayagraj Development Authority",               "Prayagraj",       "Uttar Pradesh",      "Onsite",   9000, 6.5},
        {"SWM Intern – Meerut",                           "WasteMgmt",     "Meerut Municipal Corporation",                   "Meerut",          "Uttar Pradesh",      "Onsite",   8000, 6.0},
        {"NULM Livelihood Intern – Ghaziabad",            "Livelihood",    "Ghaziabad Municipal Corporation",                "Ghaziabad",       "Uttar Pradesh",      "Onsite",   8000, 6.0},
        {"E-Governance Intern – Noida",                   "EGovernance",   "Noida Authority",                                "Noida",           "Uttar Pradesh",      "Hybrid",   9500, 6.5},
        {"Urban Planning Intern – Ayodhya",               "UrbanPlanning", "Ayodhya Development Authority",                 "Ayodhya",         "Uttar Pradesh",      "Onsite",  10000, 6.5},
        {"Social Media Intern – Aligarh Smart City",      "SocialMedia",   "Aligarh Smart City Limited",                    "Aligarh",         "Uttar Pradesh",      "Remote",   8000, 6.0},
        {"SWM Intern – Bareilly",                         "WasteMgmt",     "Bareilly Municipal Corporation",                 "Bareilly",        "Uttar Pradesh",      "Onsite",   8000, 6.0},

        // ── Ahmedabad / Gujarat ───────────────────────────────────────────────
        {"Smart City PM Intern",                          "GovtPM",        "Ahmedabad Smart City Development Limited",        "Ahmedabad",       "Gujarat",            "Hybrid",  13000, 7.0},
        {"E-Governance Intern – AMC",                     "EGovernance",   "Ahmedabad Municipal Corporation",                "Ahmedabad",       "Gujarat",            "Hybrid",  10000, 6.0},
        {"Urban Planning Intern – AUDA",                  "UrbanPlanning", "Ahmedabad Urban Development Authority",           "Ahmedabad",       "Gujarat",            "Onsite",  11000, 6.5},
        {"Water Supply & Sewerage Intern",                "WaterMgmt",     "Surat Municipal Corporation",                    "Surat",           "Gujarat",            "Onsite",  11000, 6.5},
        {"Solid Waste Management Intern",                 "WasteMgmt",     "Vadodara Municipal Corporation",                 "Vadodara",        "Gujarat",            "Onsite",   9000, 6.0},
        {"Municipal Finance Intern",                      "GovtFinance",   "Rajkot Municipal Corporation",                   "Rajkot",          "Gujarat",            "Onsite",   9500, 6.5},
        {"Social Media Intern – Civic Awareness",         "SocialMedia",   "Surat Municipal Corporation",                    "Surat",           "Gujarat",            "Remote",   8500, 6.0},
        {"E-Governance & Helpdesk Intern",                "EGovernance",   "Rajkot Municipal Corporation",                   "Rajkot",          "Gujarat",            "Onsite",   9000, 6.0},
        {"Urban Analytics & Dashboard Intern",            "GovtPM",        "Vadodara Smart City Development Limited",        "Vadodara",        "Gujarat",            "Hybrid",  10500, 7.0},
        {"Urban Planning Intern – GTUDA",                 "UrbanPlanning", "Gandhinagar Urban Development Authority",        "Gandhinagar",     "Gujarat",            "Onsite",   9500, 6.5},
        {"NULM Community Intern – Junagadh",              "SocialWork",    "Junagadh Municipal Corporation",                 "Junagadh",        "Gujarat",            "Onsite",   8000, 6.0},
        {"SWM Intern – Bhavnagar",                        "WasteMgmt",     "Bhavnagar Municipal Corporation",                "Bhavnagar",       "Gujarat",            "Onsite",   8000, 6.0},
        {"E-Governance Intern – Anand",                   "EGovernance",   "Anand Municipal Borough",                        "Anand",           "Gujarat",            "Hybrid",   8000, 6.0},

        // ── Bhopal / Madhya Pradesh ───────────────────────────────────────────
        {"Smart City Intern – Bhopal",                    "GovtPM",        "Bhopal Smart City Development Corporation",      "Bhopal",          "Madhya Pradesh",     "Hybrid",  11000, 6.5},
        {"E-Governance Intern – MPUDC",                   "EGovernance",   "Bhopal Municipal Corporation",                   "Bhopal",          "Madhya Pradesh",     "Hybrid",   9000, 6.0},
        {"Swachh Bharat SWM Intern",                      "WasteMgmt",     "Indore Municipal Corporation",                   "Indore",          "Madhya Pradesh",     "Onsite",   9000, 6.0},
        {"Urban Planning Intern",                         "UrbanPlanning", "Jabalpur Municipal Corporation",                 "Jabalpur",        "Madhya Pradesh",     "Onsite",   9500, 6.5},
        {"Social Work Intern – NULM",                     "SocialWork",    "Bhopal Municipal Corporation",                   "Bhopal",          "Madhya Pradesh",     "Onsite",   8000, 6.0},
        {"Marketing & Outreach Intern – Smart City",      "Marketing",     "Indore Smart City Development Limited",          "Indore",          "Madhya Pradesh",     "Hybrid",   9500, 6.0},
        {"E-Procurement Intern – Smart City",             "EGovernance",   "Bhopal Smart City Development Corporation",      "Bhopal",          "Madhya Pradesh",     "Hybrid",   9500, 6.5},
        {"Smart City Intern – Ujjain",                    "GovtPM",        "Ujjain Smart City Limited",                      "Ujjain",          "Madhya Pradesh",     "Hybrid",   9500, 6.5},
        {"Urban Planning Intern – Gwalior",               "UrbanPlanning", "Gwalior Smart City Development Limited",         "Gwalior",         "Madhya Pradesh",     "Onsite",   9000, 6.5},
        {"SWM Intern – Rewa",                             "WasteMgmt",     "Rewa Municipal Corporation",                     "Rewa",            "Madhya Pradesh",     "Onsite",   7500, 6.0},
        {"NULM Livelihood Intern – Sagar",                "Livelihood",    "Sagar Municipal Corporation",                    "Sagar",           "Madhya Pradesh",     "Onsite",   8000, 6.0},
        {"E-Governance Intern – Satna",                   "EGovernance",   "Satna Municipal Corporation",                    "Satna",           "Madhya Pradesh",     "Hybrid",   7500, 6.0},

        // ── Chandigarh & Punjab ───────────────────────────────────────────────
        {"Smart City PM Intern – Chandigarh",             "GovtPM",        "Chandigarh Smart City Limited",                  "Chandigarh",      "Chandigarh",         "Hybrid",  12000, 7.0},
        {"E-Governance Intern – MC Chandigarh",           "EGovernance",   "Municipal Corporation Chandigarh",               "Chandigarh",      "Chandigarh",         "Hybrid",  10000, 6.0},
        {"Urban Mobility Intern",                         "UrbanPlanning", "Chandigarh Administration",                      "Chandigarh",      "Chandigarh",         "Onsite",  11000, 6.5},
        {"Smart City PM Intern – Amritsar",               "GovtPM",        "Amritsar Smart City Limited",                    "Amritsar",        "Punjab",             "Hybrid",  11000, 6.5},
        {"SWM Intern – Ludhiana",                         "WasteMgmt",     "Ludhiana Municipal Corporation",                 "Ludhiana",        "Punjab",             "Onsite",   9000, 6.0},
        {"E-Governance Intern – Jalandhar",               "EGovernance",   "Jalandhar Municipal Corporation",                "Jalandhar",       "Punjab",             "Hybrid",   8500, 6.0},
        {"Urban Planning Intern – Patiala",               "UrbanPlanning", "Patiala Municipal Corporation",                  "Patiala",         "Punjab",             "Onsite",   9000, 6.5},
        {"NULM Social Mobilization Intern – Bathinda",    "SocialWork",    "Bathinda Municipal Council",                     "Bathinda",        "Punjab",             "Onsite",   8000, 6.0},
        {"E-Governance Intern – Mohali",                  "EGovernance",   "Municipal Corporation SAS Nagar Mohali",         "Mohali",          "Punjab",             "Hybrid",   9000, 6.0},

        // ── Haryana ───────────────────────────────────────────────────────────
        {"Smart City PM Intern – Gurugram",               "GovtPM",        "Gurugram Metropolitan Development Authority",    "Gurugram",        "Haryana",            "Hybrid",  13000, 7.0},
        {"Urban Planning Intern – Faridabad",             "UrbanPlanning", "Faridabad Municipal Corporation",                "Faridabad",       "Haryana",            "Onsite",   9500, 6.5},
        {"SWM Intern – Panipat",                          "WasteMgmt",     "Panipat Municipal Corporation",                  "Panipat",         "Haryana",            "Onsite",   8000, 6.0},
        {"E-Governance Intern – Karnal",                  "EGovernance",   "Karnal Municipal Corporation",                   "Karnal",          "Haryana",            "Hybrid",   8500, 6.0},
        {"NULM Livelihood Intern – Ambala",               "Livelihood",    "Ambala Municipal Council",                       "Ambala",          "Haryana",            "Onsite",   8000, 6.0},

        // ── Patna / Bihar ─────────────────────────────────────────────────────
        {"Smart City PM Intern – Patna",                  "GovtPM",        "Patna Smart City Limited",                       "Patna",           "Bihar",              "Hybrid",  10000, 6.5},
        {"E-Governance Intern – BSUDC",                   "EGovernance",   "Patna Municipal Corporation",                    "Patna",           "Bihar",              "Hybrid",   8500, 6.0},
        {"Solid Waste Management Intern",                 "WasteMgmt",     "Muzaffarpur Municipal Corporation",              "Muzaffarpur",     "Bihar",              "Onsite",   8000, 6.0},
        {"Urban Planning Intern – Gaya",                  "UrbanPlanning", "Gaya Municipal Corporation",                     "Gaya",            "Bihar",              "Onsite",   8500, 6.5},
        {"NULM Social Work Intern – Bhagalpur",           "SocialWork",    "Bhagalpur Municipal Corporation",                "Bhagalpur",       "Bihar",              "Onsite",   7500, 6.0},
        {"E-Governance Intern – Darbhanga",               "EGovernance",   "Darbhanga Municipal Corporation",                "Darbhanga",       "Bihar",              "Hybrid",   7500, 6.0},

        // ── Ranchi / Jharkhand ────────────────────────────────────────────────
        {"Smart City Intern – Ranchi",                    "GovtPM",        "Ranchi Smart City Corporation",                  "Ranchi",          "Jharkhand",          "Hybrid",  10000, 6.5},
        {"Social Work Intern – NULM",                     "SocialWork",    "Ranchi Municipal Corporation",                   "Ranchi",          "Jharkhand",          "Onsite",   8000, 6.0},
        {"Water Supply Intern – JUSNL",                   "WaterMgmt",     "Jharkhand Urban Infrastructure Development Corporation","Ranchi",  "Jharkhand",          "Onsite",   9500, 6.5},
        {"SWM Intern – Dhanbad",                          "WasteMgmt",     "Dhanbad Municipal Corporation",                  "Dhanbad",         "Jharkhand",          "Onsite",   8000, 6.0},
        {"E-Governance Intern – Jamshedpur",              "EGovernance",   "Jamshedpur Notified Area Committee",             "Jamshedpur",      "Jharkhand",          "Hybrid",   8500, 6.0},
        {"NULM Livelihood Intern – Bokaro",               "Livelihood",    "Bokaro Municipal Corporation",                   "Bokaro",          "Jharkhand",          "Onsite",   7500, 6.0},

        // ── Raipur / Chhattisgarh ─────────────────────────────────────────────
        {"Smart City PM Intern – Raipur",                 "GovtPM",        "Raipur Smart City Limited",                      "Raipur",          "Chhattisgarh",       "Hybrid",  10000, 6.5},
        {"E-Governance Intern",                           "EGovernance",   "Raipur Municipal Corporation",                   "Raipur",          "Chhattisgarh",       "Hybrid",   8500, 6.0},
        {"SWM Intern – Bilaspur",                         "WasteMgmt",     "Bilaspur Municipal Corporation",                 "Bilaspur",        "Chhattisgarh",       "Onsite",   8000, 6.0},
        {"Urban Planning Intern – Bhilai",                "UrbanPlanning", "Bhilai Municipal Corporation",                   "Bhilai",          "Chhattisgarh",       "Onsite",   8500, 6.5},

        // ── Bhubaneswar / Odisha ──────────────────────────────────────────────
        {"Smart City PM Intern",                          "GovtPM",        "Bhubaneswar Smart City Limited",                 "Bhubaneswar",     "Odisha",             "Hybrid",  11000, 7.0},
        {"Urban Planning Intern – BDA",                   "UrbanPlanning", "Bhubaneswar Development Authority",              "Bhubaneswar",     "Odisha",             "Onsite",  10000, 6.5},
        {"E-Governance Intern",                           "EGovernance",   "Cuttack Municipal Corporation",                  "Cuttack",         "Odisha",             "Hybrid",   8500, 6.0},
        {"Swachh Bharat Intern",                          "WasteMgmt",     "Bhubaneswar Municipal Corporation",              "Bhubaneswar",     "Odisha",             "Onsite",   8500, 6.0},
        {"Urban Academy Research Intern",                 "GovtPM",        "Odisha Urban Academy",                           "Bhubaneswar",     "Odisha",             "Hybrid",  11000, 7.0},
        {"Grey Water Management Intern",                  "WaterMgmt",     "Rourkela Municipal Corporation",                 "Rourkela",        "Odisha",             "Onsite",   9000, 6.5},
        {"SWM & Sanitation Intern – Sambalpur",           "WasteMgmt",     "Sambalpur Municipal Corporation",                "Sambalpur",       "Odisha",             "Onsite",   8000, 6.0},
        {"NULM Social Work Intern – Berhampur",           "SocialWork",    "Berhampur Municipal Corporation",                "Berhampur",       "Odisha",             "Onsite",   8000, 6.0},

        // ── Thiruvananthapuram / Kerala ───────────────────────────────────────
        {"Smart City PM Intern",                          "GovtPM",        "Thiruvananthapuram Smart City Limited",           "Thiruvananthapuram","Kerala",           "Hybrid",  12000, 7.0},
        {"E-Governance Intern – e-Governance Kerala",     "EGovernance",   "Thiruvananthapuram Corporation",                 "Thiruvananthapuram","Kerala",           "Hybrid",  10000, 6.5},
        {"Urban Planning Intern",                         "UrbanPlanning", "Kerala Urban Road Development Corporation",      "Thiruvananthapuram","Kerala",           "Onsite",  10500, 6.5},
        {"Social Work Intern – NULM",                     "SocialWork",    "Kozhikode Corporation",                          "Kozhikode",       "Kerala",             "Onsite",   8500, 6.0},
        {"Water Supply Intern – KWA",                     "WaterMgmt",     "Kerala Water Authority",                         "Alappuzha",       "Kerala",             "Onsite",  10000, 6.5},
        {"Capacity Building Intern",                      "CapacityBuilding","Thrissur Corporation",                         "Thrissur",        "Kerala",             "Onsite",   8000, 6.0},
        {"Business Development Intern – ULBs",            "BusinessDev",   "Urban Local Bodies – Kerala",                    "Thiruvananthapuram","Kerala",           "Onsite",   9000, 6.0},
        {"IT & E-Governance Intern – AMRUT Kerala",       "EGovernance",   "AMRUT Kerala State Mission",                    "Kochi",           "Kerala",             "Hybrid",  10000, 6.5},
        {"Water Treatment Intern – AMRUT Kerala",         "WaterMgmt",     "AMRUT Kerala State Mission",                    "Kannur",          "Kerala",             "Onsite",  10000, 6.5},
        {"Municipal Finance Intern – AMRUT Kerala",       "GovtFinance",   "AMRUT Kerala State Mission",                    "Palakkad",        "Kerala",             "Onsite",   9500, 6.5},
        {"NULM Livelihood Intern – Kochi",                "Livelihood",    "Kochi Municipal Corporation",                    "Kochi",           "Kerala",             "Onsite",   8500, 6.0},
        {"Social Media Intern – Ernakulam",               "SocialMedia",   "Ernakulam Municipal Corporation",                "Ernakulam",       "Kerala",             "Remote",   8000, 6.0},

        // ── Shimla / Himachal Pradesh ─────────────────────────────────────────
        {"Smart City PM Intern – Shimla",                 "GovtPM",        "Shimla Smart City Limited",                      "Shimla",          "Himachal Pradesh",   "Hybrid",  10000, 6.5},
        {"E-Governance Intern",                           "EGovernance",   "Shimla Municipal Corporation",                   "Shimla",          "Himachal Pradesh",   "Hybrid",   8500, 6.0},
        {"Urban Planning Intern – Dharamshala",           "UrbanPlanning", "Dharamshala Municipal Corporation",              "Dharamshala",     "Himachal Pradesh",   "Onsite",   9000, 6.5},
        {"SWM Intern – Solan",                            "WasteMgmt",     "Solan Municipal Council",                        "Solan",           "Himachal Pradesh",   "Onsite",   7500, 6.0},

        // ── Dehradun / Uttarakhand ────────────────────────────────────────────
        {"Smart City Intern – Dehradun",                  "GovtPM",        "Dehradun Smart City Limited",                    "Dehradun",        "Uttarakhand",        "Hybrid",  10000, 6.5},
        {"Urban Planning Intern",                         "UrbanPlanning", "Mussoorie Dehradun Development Authority",       "Dehradun",        "Uttarakhand",        "Onsite",   9500, 6.5},
        {"SWM Intern – Haridwar",                         "WasteMgmt",     "Haridwar Municipal Corporation",                 "Haridwar",        "Uttarakhand",        "Onsite",   8000, 6.0},
        {"E-Governance Intern – Haldwani",                "EGovernance",   "Haldwani Municipal Corporation",                 "Haldwani",        "Uttarakhand",        "Hybrid",   8000, 6.0},

        // ── Guwahati / Assam ──────────────────────────────────────────────────
        {"Smart City PM Intern",                          "GovtPM",        "Guwahati Smart City Limited",                    "Guwahati",        "Assam",              "Hybrid",  10000, 6.5},
        {"E-Governance Intern",                           "EGovernance",   "Guwahati Metropolitan Development Authority",    "Guwahati",        "Assam",              "Hybrid",   8500, 6.0},
        {"Social Work Intern – NULM",                     "SocialWork",    "Guwahati Municipal Corporation",                 "Guwahati",        "Assam",              "Onsite",   8000, 6.0},
        {"SHG Capacity Building Intern – Assam NULM",    "Livelihood",    "Assam State Urban Livelihoods Mission",          "Jorhat",          "Assam",              "Onsite",   8000, 6.0},
        {"NULM Social Mobilization Intern – Silchar",     "SocialWork",    "Silchar Municipal Board",                        "Silchar",         "Assam",              "Onsite",   7500, 6.0},
        {"SWM Intern – Dibrugarh",                        "WasteMgmt",     "Dibrugarh Municipal Board",                      "Dibrugarh",       "Assam",              "Onsite",   7500, 6.0},
        {"Livelihood Entrepreneurship Intern – Nagaon",   "Livelihood",    "Nagaon Municipal Board",                         "Nagaon",          "Assam",              "Onsite",   7500, 6.0},
        {"E-Governance Intern – Tezpur",                  "EGovernance",   "Tezpur Municipal Board",                         "Tezpur",          "Assam",              "Hybrid",   7500, 6.0},
        {"NULM Social Work Intern – Barpeta",             "SocialWork",    "Barpeta Municipal Board",                        "Barpeta",         "Assam",              "Onsite",   7500, 6.0},
        {"Capacity Building Intern – NE States",          "CapacityBuilding","Northeast Urban Development Finance Corporation","Guwahati",     "Assam",              "Onsite",   9000, 6.0},
        {"Website Dev Intern – Assam DAY-NULM",           "WebDev",        "DAY-NULM Assam State Mission",                  "Guwahati",        "Assam",              "Hybrid",   9000, 6.0},

        // ── Northeast States ──────────────────────────────────────────────────
        {"Smart City PM Intern – Imphal",                 "GovtPM",        "Imphal Smart City Limited",                      "Imphal",          "Manipur",            "Hybrid",   9500, 6.5},
        {"Social Work Intern",                            "SocialWork",    "Imphal Municipal Council",                       "Imphal",          "Manipur",            "Onsite",   8000, 6.0},
        {"Smart City PM Intern – Agartala",               "GovtPM",        "Agartala Smart City Limited",                    "Agartala",        "Tripura",            "Hybrid",   9000, 6.5},
        {"E-Governance Intern",                           "EGovernance",   "Agartala Municipal Council",                     "Agartala",        "Tripura",            "Hybrid",   8000, 6.0},
        {"Smart City PM Intern – Kohima",                 "GovtPM",        "Kohima Smart City Development Corporation",      "Kohima",          "Nagaland",           "Hybrid",   9000, 6.5},
        {"SWM Intern – Aizawl",                           "WasteMgmt",     "Aizawl Municipal Council",                       "Aizawl",          "Mizoram",            "Onsite",   7500, 6.0},
        {"E-Governance Intern – Shillong",                "EGovernance",   "Shillong Municipal Board",                       "Shillong",        "Meghalaya",          "Hybrid",   8000, 6.0},
        {"Urban Planning Intern – Itanagar",              "UrbanPlanning", "Itanagar Municipal Council",                     "Itanagar",        "Arunachal Pradesh",  "Onsite",   8000, 6.5},
        {"Smart City PM Intern – Gangtok",                "GovtPM",        "Gangtok Municipal Corporation",                  "Gangtok",         "Sikkim",             "Hybrid",   8500, 6.5},

        // ── Goa ───────────────────────────────────────────────────────────────
        {"Urban Planner Intern – Goa",                    "UrbanPlanning", "Goa State Urban Development Agency",             "Panaji",          "Goa",                "Hybrid",  10000, 6.5},
        {"Public Awareness Intern – SBM Goa",             "SocialMedia",   "Panaji Municipal Council",                       "Panaji",          "Goa",                "Remote",   8500, 6.0},
        {"Smart City PM Intern – Panaji",                 "GovtPM",        "Panaji Smart City Development Limited",          "Panaji",          "Goa",                "Hybrid",  10000, 6.5},
        {"E-Governance Intern – Margao",                  "EGovernance",   "Margao Municipal Council",                       "Margao",          "Goa",                "Hybrid",   8500, 6.0},

        // ── DAY-NULM National Scheme Roles ────────────────────────────────────
        {"Website Design Intern – DAY-NULM National",     "WebDev",        "DAY-NULM National Mission Directorate",          "Delhi",           "Delhi",              "Remote",  10000, 6.0},
        {"Mobile App Dev Intern – NULM Digital",          "WebDev",        "DAY-NULM National Mission Directorate",          "Delhi",           "Delhi",              "Remote",  10000, 6.0},
        {"Entrepreneurship Dev Intern – DAY-NULM",        "BusinessDev",   "DAY-NULM National Mission Directorate",          "Delhi",           "Delhi",              "Hybrid",   9500, 6.0},
        {"Social Mobilization Intern – NULM",             "SocialWork",    "National Urban Livelihoods Mission",             "Delhi",           "Delhi",              "Hybrid",   8500, 6.0},
        {"Project Management Intern – DAY-NULM",          "GovtPM",        "DAY-NULM National Mission Directorate",          "Delhi",           "Delhi",              "Hybrid",  11000, 6.5},
        {"MIS & Data Management Intern – NULM",           "DataEntry",     "National Urban Livelihoods Mission",             "Delhi",           "Delhi",              "Hybrid",   8500, 6.0},
        {"Social Media Outreach Intern – NULM",           "SocialMedia",   "DAY-NULM National Mission Directorate",          "Delhi",           "Delhi",              "Remote",   8500, 6.0},
        {"Livelihood Mapping Intern – NULM",              "Livelihood",    "National Urban Livelihoods Mission",             "Delhi",           "Delhi",              "Hybrid",   9000, 6.0},

        // ── PM SVANidhi / NAMASTE / PMAY-U National Roles ────────────────────
        {"PM SVANidhi PM Intern – Street Vendor Finance", "GovtPM",        "PM SVANidhi Mission – MoHUA",                   "Delhi",           "Delhi",              "Hybrid",  11000, 6.5},
        {"NAMASTE Scheme Intern – Sanitation Workers",    "SocialWork",    "NAMASTE Scheme – MoHUA",                        "Delhi",           "Delhi",              "Hybrid",  10000, 6.5},
        {"PMAY-U Housing Policy Intern",                  "GovtPM",        "Pradhan Mantri Awas Yojana – Urban MoHUA",      "Delhi",           "Delhi",              "Hybrid",  12000, 7.0},
        {"Urban Livelihoods Finance Intern",              "GovtFinance",   "National Urban Livelihoods Mission",             "Delhi",           "Delhi",              "Hybrid",  10000, 6.5},
        {"Urban Health & WASH Intern",                    "WaterMgmt",     "National Urban Health Mission",                  "Delhi",           "Delhi",              "Hybrid",  11000, 7.0},
        {"GIS Infrastructure Monitoring Intern – AMRUT", "UrbanPlanning", "AMRUT Mission Directorate – MoHUA",             "Delhi",           "Delhi",              "Hybrid",  12000, 7.0},
        {"Environmental Impact Intern – Smart Cities",   "Environmental", "Smart Cities Mission – MoHUA",                  "Delhi",           "Delhi",              "Hybrid",  11000, 6.5},
        {"Legal & Policy Drafting Intern – ULBs",         "LegalAdmin",    "Ministry of Housing and Urban Affairs",          "Delhi",           "Delhi",              "Hybrid",  10000, 6.5},
        {"Urban Mobility PM Intern – MoHUA",              "GovtPM",        "Ministry of Housing and Urban Affairs",          "Delhi",           "Delhi",              "Hybrid",  13000, 7.5},
        {"Capacity Building Intern – AMRUT States",       "CapacityBuilding","AMRUT Mission Directorate – MoHUA",           "Delhi",           "Delhi",              "Remote",  10000, 6.5},
    };

    @Transactional
    public int createTulipDatasetInternships() {
        if (internshipRepository.countBySourceUrl(SOURCE_URL) > 0) {
            System.out.println("[TULIP] Already seeded — skipping. Delete existing TULIP rows to re-seed.");
            return 0;
        }
        for (int i = 0; i < TULIP_ENTRIES.length; i++) {
            Object[] entry = TULIP_ENTRIES[i];
            String title    = (String) entry[0];
            String bucket   = (String) entry[1];
            String orgName  = (String) entry[2];
            String city     = (String) entry[3];
            String state    = (String) entry[4];
            String mode     = (String) entry[5];
            int stipend     = (int)    entry[6];
            double minCgpa  = (double) entry[7];

            List<String> skills = new ArrayList<>(GOV_SKILL_BUCKETS.getOrDefault(bucket, List.of("Communication", "MS Office")));

            LocalDate deadline = LocalDate.now().plusDays(30 + (i * 3) % 335);

            Internship internship = new Internship();
            internship.setTitle(title);
            String desc = buildDescription(bucket, orgName, city);
            internship.setDescription(desc.length() > 2000 ? desc.substring(0, 2000) : desc);
            internship.setStipend(stipend);
            internship.setLocation(city + ", " + state);
            internship.setCity(city);
            internship.setState(state);
            internship.setOrganizationName(orgName);
            internship.setSourceName(SOURCE_NAME);
            internship.setSourceUrl(SOURCE_URL);
            internship.setGovernmentApproved(true);
            internship.setApprovalAuthority(APPROVAL_AUTHORITY);
            internship.setDeadline(deadline);
            internship.setMode(mode);
            internship.setMinCgpa(minCgpa);
            internship.setEligibleBranches(List.of("CSE", "IT", "Civil", "MBA", "Urban Planning", "Social Work", "Environmental Science"));
            internship.setRequiredSkills(skillResolverService.resolveSkills(skills));
            internship.setCompany(null);

            internshipRepository.save(internship);
        }
        System.out.printf("[TULIP] Seeded %d government internships successfully.%n", TULIP_ENTRIES.length);
        return TULIP_ENTRIES.length;
    }

    private String buildDescription(String bucket, String orgName, String city) {
        return switch (bucket) {
            case "GovtPM" -> "Join " + orgName + " in " + city + " as a Product/Project Management Intern under the TULIP scheme. "
                + "Work on urban governance strategy, policy analysis, stakeholder engagement, and smart city initiative delivery. "
                + "Gain hands-on exposure to urban PM, OKRs, and government digital transformation roadmaps.";
            case "EGovernance" -> "Support " + orgName + "'s digital governance efforts in " + city + " through the TULIP scheme. "
                + "Assist in MIS reporting, e-service portal maintenance, data digitisation, and Digital India compliance. "
                + "Contribute to improving citizen service delivery through technology.";
            case "WaterMgmt" -> "Work with " + orgName + " in " + city + " on water supply, sewerage, and sanitation projects under AMRUT 2.0. "
                + "Assist in site inspections, progress monitoring, GIS mapping of infrastructure, and reporting to MoHUA.";
            case "UrbanPlanning" -> "Assist " + orgName + " in " + city + " with urban master plan updates, land use mapping, GIS analysis, "
                + "and zoning studies. Contribute to smart city spatial data, AutoCAD drawings, and development control regulations.";
            case "WasteMgmt" -> "Support " + orgName + "'s Swachh Bharat Mission implementation in " + city + ". "
                + "Work on solid waste segregation drives, community outreach, landfill monitoring, and MIS data for SBM dashboard.";
            case "GovtFinance" -> "Assist " + orgName + "'s finance department in " + city + " with budget preparation, revenue accounting, "
                + "municipal bond analysis, and financial reporting for central scheme funds.";
            case "CapacityBuilding" -> "Support " + orgName + " in " + city + " with training programmes for urban local body staff and "
                + "community mobilisation under DAY-NULM and national capacity building missions.";
            case "SocialWork" -> "Engage with urban communities in " + city + " under " + orgName + " through field surveys, "
                + "livelihood mapping, self-help group facilitation, and social protection scheme enrolment.";
            case "Environmental" -> "Work with " + orgName + " in " + city + " on urban climate resilience, green infrastructure planning, "
                + "carbon footprint assessments, and environment impact monitoring for smart city projects.";
            case "CivilEngineering" -> "Assist " + orgName + " in " + city + " with construction supervision, quality control, "
                + "infrastructure project monitoring, and preparing site reports for government civil works.";
            case "Marketing" -> "Support " + orgName + "'s outreach campaigns in " + city + " for smart city and government scheme awareness. "
                + "Assist with branding, event coordination, and stakeholder communication.";
            case "SocialMedia" -> "Manage social media channels and citizen communication for " + orgName + " in " + city + ". "
                + "Create content about smart city initiatives, Swachh Bharat, and digital governance for public platforms.";
            case "BusinessDev" -> "Support " + orgName + " in " + city + " with public-private partnership scouting, MoU drafting, "
                + "vendor management, and business case development for urban infrastructure projects.";
            case "DataEntry" -> "Support " + orgName + " in " + city + " with data entry, MIS maintenance, and record digitisation "
                + "for government urban scheme tracking dashboards.";
            case "WebDev" -> "Join " + orgName + " in " + city + " to develop and maintain web portals and mobile applications "
                + "under DAY-NULM and Smart City initiatives. Build citizen-facing digital tools and assist in UX design and API integration.";
            case "Livelihood" -> "Assist " + orgName + " in " + city + " with livelihood development programmes under DAY-NULM. "
                + "Support self-help group formation, microfinance facilitation, and urban poor livelihood surveys.";
            case "LegalAdmin" -> "Support " + orgName + " in " + city + " with legal documentation, policy drafting, RTI compliance, "
                + "and government procurement advisory under urban development schemes.";
            default -> "Work with " + orgName + " in " + city + " on urban development projects under the TULIP scheme by MoHUA. "
                + "Gain practical exposure to government processes, civic tech, and urban administration.";
        };
    }
}
