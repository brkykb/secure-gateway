# 🛡️ Secure Gateway - Advanced File Security System

![License](https://img.shields.io/badge/license-MIT-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green.svg)
![YARA](https://img.shields.io/badge/Security-YARA-red.svg)

**Secure Gateway** is a high-performance, enterprise-grade file security application designed to scan, sanitize, and manage sensitive documents. It integrates advanced malware detection using **YARA** rules and ensures file integrity through rigorous sanitization processes.

---

## ✨ Key Features

### 📤 Document Upload & Analysis
Experience seamless and secure file uploads. Every file is scanned in real-time against custom YARA rules to detect potential threats before they ever reach your storage.
![Document Upload](docs/screenshots/upload_screen.png)

### 📊 Security Logs & Monitoring
A comprehensive admin dashboard that tracks every security event. Monitor threat trends, analyze suspicious activities, and maintain a complete audit trail of all system interactions.
![Security Logs](docs/screenshots/security_logs.png)

### 📂 Intelligent File Management
Manage your scanned and sanitized files with ease. Our system categorizes files into "Safe" and "Quarantine" zones, providing a clear overview of your data's security status.
![My Files](docs/screenshots/my_files.png)

### 👤 Profile & Security Settings
Customize your experience and enhance your account security. Manage personal information, enable two-factor authentication (2FA), and track your active sessions.
![Profile Settings](docs/screenshots/profile_settings.png)

---

## 🚀 Getting Started

### Prerequisites
- **Java 17+**
- **PostgreSQL**
- **YARA** (installed on the host system)
- **Maven**

### Installation

1. **Clone the Repository**
   ```bash
   git clone https://github.com/your-username/secure-gateway.git
   cd secure-gateway
   ```

2. **Configure Environment**
   Duplicate the example properties file and fill in your credentials:
   ```bash
   cp src/main/resources/application.properties.example src/main/resources/application.properties
   ```

3. **Build the Project**
   ```bash
   ./mvnw clean install
   ```

4. **Run the Application**
   ```bash
   ./mvnw spring-boot:run
   ```

---

## 🛠️ Tech Stack

- **Backend:** Spring Boot, Spring Security, JPA/Hibernate
- **Database:** PostgreSQL
- **Security:** YARA Rules Engine, PDF Sanitization (Apache PDFBox)
- **Frontend:** Modern HTML5, Vanilla CSS3 (Glassmorphism), JavaScript (ES6+)

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

---

*Developed with ❤️ for a more secure web.*
