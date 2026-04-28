# 🚀 AI-Based Internship Recommendation Engine (PM Focused)

An **AI-driven full-stack web application** that recommends internships based on student skills, resume signals, CGPA, and interests. The system includes a **chatbot-based recommendation interface, automatic readiness scoring, and a large verified internship dataset**.

---

## 📌 Project Overview

This project addresses the problem of **generic and inefficient internship search**.

Instead of simply listing internships like traditional portals, this system:

* Analyzes student profiles
* Understands resume signals
* Calculates readiness
* Recommends best-fit internships

It combines:

* 🤖 AI-assisted recommendation
* 📄 Resume-aware profile analysis
* 📊 Automatic readiness scoring
* 💬 Chatbot-based discovery
* 🧠 Hybrid recommendation logic
* 🗂️ Large-scale internship dataset

---

## 🎯 Key Features

### 🔹 AI-Based Internship Recommendation

* Personalized internship suggestions
* Based on:

  * Skills
  * Resume signals
  * Interests
  * CGPA
  * Readiness score
* Provides:

  * Match score
  * Matched skills
  * Missing skills
  * Skill-gap suggestions

---

### 🔹 💬 AI Chatbot Recommendation System

* Natural language interaction
* Example queries:

  * *"Show PM internships in Bangalore"*
  * *"Internships above ₹20,000 stipend"*
  * *"Government-approved internships"*

Supports filtering by:

* Role / title
* Location
* Stipend
* Mode (remote/on-site)
* Verified dataset

---

### 🔹 📄 Resume Analysis

* Extracts skills from uploaded resumes
* Normalizes profile signals
* Improves recommendation accuracy

---

### 🔹 📊 Automatic PM Readiness Assessment

* Fully automated (no manual sliders)
* Based on:

  * Skills
  * Resume data
  * Interests
  * CGPA

#### Evaluation Categories:

* Coding Languages
* Communication
* Analytical Skills
* Project Development & Scaling
* Testing
* Management Skills
* CGPA

---

### 🔹 🗂️ Internship Dataset (Large + Verified)

* 📊 **5400+ total internships**
* ✅ **933 verified internships**

Includes domains like:

* Product Management
* Governance
* Finance
* Research
* Civic-tech
* Digital systems

---

### 🔹 🔍 Advanced Filtering

* Backend-powered filtering
* City alias handling:

  * Bangalore / Bengaluru / Banglore
* Fast search and ranking

---

### 🔹 🔐 Authentication System

* JWT-based authentication
* Secure login/register
* Forgot/reset password

---

### 🔹 🧑‍💼 Admin Dashboard

* Manage internships
* Monitor users
* Import verified dataset
* Control system data

---

## 🧠 How the Recommendation System Works

### 🔹 Step-by-Step Flow

1. **Profile Creation**

   * Student enters skills, CGPA, interests, resume

2. **Profile + Resume Analysis**

   * Extracts and normalizes signals

3. **Readiness Calculation**

   * Category-wise scoring (auto-calculated)

4. **Recommendation Engine**

   * Scores internships using:

     * Skill match
     * Interest alignment
     * Readiness fit
     * CGPA compatibility
     * Verification score
     * Deadline freshness

5. **Chatbot Filtering**

   * Applies natural-language filters

6. **Final Output**

   * Ranked internships
   * Match explanation
   * Missing skills
   * Skill-gap advice

---

## 🤖 Recommendation Engine Logic

### 🔹 Hybrid Model

#### Rule-Based Matching

* Skills
* Domain
* Role alignment
* Readiness category

#### AI/Chatbot Enhancement

* Natural language understanding
* Smart filtering
* Human-like responses

#### Verified Dataset Awareness

* Uses curated internship dataset
* Improves real-world relevance

---

## ⚙️ System Performance Optimizations

* Backend search instead of frontend filtering
* Pagination / load-more
* Reduced heavy data loading
* Faster dashboard response
* Improved ranking logic

---

## 🛠️ Tech Stack

### 💻 Frontend

* React.js
* Vite
* Tailwind CSS

### ⚙️ Backend

* Spring Boot
* Java
* REST APIs

### 🗄️ Database

* MySQL

### 🤖 AI Layer

* OpenAI API
* Rule-based engine
* Chatbot service

---

## 🏗️ System Architecture

```text
Frontend (React + Vite)
        ↓
Spring Boot REST APIs
        ↓
MySQL Database
        ↓
Recommendation Engine + Chatbot
        ↓
Resume Analysis + Verified Dataset
```

---

## 📂 Project Structure

```text
frontend/                         # React frontend
internship-recommendation-system/ # Spring Boot backend
README.md
.gitignore
```

---

## ⚙️ Installation & Setup

### 🔹 Clone Repository

```bash
git clone https://github.com/omkarmishra19/ai-pm-internship-recommendation-system-v2.git
cd ai-pm-internship-recommendation-system-v2
```

---

### 🔹 Backend Setup

```bash
cd internship-recommendation-system
mvn spring-boot:run
```

---

### 🔹 Frontend Setup

```bash
cd frontend
npm install
npm run dev
```

---

## 🔐 Environment Variables

```env
OPENAI_API_KEY=your_api_key
DB_USERNAME=your_username
DB_PASSWORD=your_password
```

---

## 🌟 Project Highlights

✔ AI-powered recommendation system
✔ Chatbot-based internship discovery
✔ 5400+ internship records
✔ 933 verified dataset entries
✔ Automatic readiness scoring
✔ Resume-aware analysis
✔ Skill-gap insights
✔ Clean GitHub repository

---

## 🚀 Future Enhancements

* ML-based ranking model
* Resume ranking system
* Interview preparation assistant
* Real-time internship APIs
* Mobile app
* Analytics dashboard

---

## 🎓 Learning Outcomes

* Full-stack development
* REST API design
* AI integration
* Recommendation system design
* Database management
* Performance optimization
* Git & GitHub workflow

---

## 👨‍💻 Author

**Omkar Mishra**
B.Tech Student | Full Stack Developer | AI Enthusiast

---

## 🎓 Viva Explanation (Short)

> This project is an AI-based internship recommendation system that analyzes student profiles, resumes, interests, and CGPA to recommend relevant internships, calculate readiness automatically, and provide personalized suggestions using chatbot-based interaction.

---

## 🔥 Viva USP Answer

> Unlike traditional job portals, this system uses AI and profile-based analysis to recommend internships, calculate readiness scores automatically, and provide intelligent chatbot-based filtering with a verified dataset, making it more personalized and realistic.

---

