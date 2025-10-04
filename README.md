# 🔍 ForensicLogAnalyzer

A sophisticated Android application built with Kotlin that analyzes forensic log files to detect security threats and suspicious patterns. The app uses advanced algorithms to identify various attack vectors including brute force attacks, privilege escalation, data exfiltration, and session hijacking.

## 🚀 Features

### **Advanced Forensic Analysis**
- **8 Detection Rules** for comprehensive threat analysis
- **Sophisticated Scoring System** (40-95 points based on severity)
- **Real-time Pattern Recognition** for security threats
- **JSON Log File Processing** with Moshi library

### **Security Detection Capabilities**
- 🔴 **Multiple Failed Logins** - Detects brute force attacks
- 🔴 **Privilege Escalation** - Identifies admin access patterns
- 🔴 **Data Exfiltration** - Spots bulk downloads and large file access
- 🔴 **Session Hijacking** - Detects different users on same IP
- 🔴 **Impossible Travel Patterns** - Geographic impossibility detection
- 🟡 **Multiple-IP Logins** - Same user from different locations
- 🟡 **Sensitive File Access** - Immediate access after login
- 🟡 **Unusual Hour Access** - Activity during suspicious times

### **User Interface**
- **Modern Material Design** with ViewBinding
- **RecyclerView** for findings display
- **File Picker Integration** for JSON log files
- **CSV Export** functionality for reports
- **Empty State Handling** with user-friendly messages

## 🛠️ Technical Stack

- **Language**: Kotlin
- **Platform**: Android (API 24+)
- **Build System**: Gradle with Kotlin DSL
- **JSON Parsing**: Moshi with KAPT code generation
- **UI Framework**: AndroidX with Material Design
- **Architecture**: MVVM with ViewBinding

## 📱 Screenshots

The app provides a clean, intuitive interface for forensic analysis:
- Main screen with file picker and export functionality
- Detailed findings list with severity-based color coding
- Comprehensive analysis results with actionable insights

## 🔧 Installation & Setup

### **Prerequisites**
- Android Studio Arctic Fox or later
- Android SDK API 24+
- Java 17 or later
- Android Emulator or Physical Device

### **Environment Setup**
```bash
# Set Android SDK environment variables
export ANDROID_HOME="C:\Users\$USERNAME\AppData\Local\Android\Sdk"
export ANDROID_SDK_ROOT="C:\Users\$USERNAME\AppData\Local\Android\Sdk"
export PATH="$PATH;$ANDROID_HOME\platform-tools;$ANDROID_HOME\emulator"

# Set Java environment
export JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-17.0.16.8-hotspot"
export PATH="$JAVA_HOME\bin;$PATH"
```

### **Build & Install**
```bash
# Clone the repository
git clone https://github.com/charly172001/ForensicLogAnalyzer.git
cd ForensicLogAnalyzer

# Build the project
./gradlew clean build

# Install on device/emulator
./gradlew installDebug

# Launch the app
adb shell am start -n com.example.forensic/.MainActivity
```

## 📊 Sample Data

### **Basic Sample (sample.json)**
```json
[
  {"ts": 1732905600000, "user": "alice", "event": "login", "ip": "10.0.0.1", "status": "failed"},
  {"ts": 1732905630000, "user": "alice", "event": "login", "ip": "10.0.0.1", "status": "failed"},
  {"ts": 1732932000000, "user": "bob", "event": "login", "ip": "172.16.0.5", "status": "success"},
  {"ts": 1732932060000, "user": "bob", "event": "file_access", "meta": {"file": "confidential.pdf", "action": "download"}}
]
```

### **Advanced Sample (advanced_sample.json)**
Includes complex attack scenarios:
- Privilege escalation patterns
- Data exfiltration attempts
- Session hijacking indicators
- Impossible travel patterns

## 🔍 Analysis Results

### **Expected Findings**
When analyzing the sample data, the app detects:

1. **Multiple Failed Logins (Score: 80)**
   - Pattern: Brute force attack attempt
   - Recommendation: Block IP immediately

2. **Sensitive File Access (Score: 60)**
   - Pattern: Immediate access to sensitive documents
   - Recommendation: Review access controls

3. **Privilege Escalation (Score: 85)**
   - Pattern: Admin access shortly after login
   - Recommendation: Investigate insider threat

4. **Data Exfiltration (Score: 90)**
   - Pattern: Bulk downloads and large file access
   - Recommendation: Monitor data access patterns

## 🎯 Usage

1. **Launch the app** on your Android device/emulator
2. **Tap "Open Document"** to select a JSON log file
3. **View analysis results** with detailed findings
4. **Export results** to CSV for further investigation
5. **Review security recommendations** for each finding

## 🏗️ Project Structure

```
app/
├── src/main/
│   ├── java/com/example/forensic/
│   │   ├── MainActivity.kt          # Main UI controller
│   │   ├── Analyzer.kt              # Core forensic analysis engine
│   │   ├── LogParser.kt             # JSON parsing with Moshi
│   │   ├── LogModels.kt             # Data models
│   │   ├── Finding.kt               # Analysis result model
│   │   ├── FindingsAdapter.kt       # RecyclerView adapter
│   │   └── CsvExporter.kt           # CSV export functionality
│   ├── res/
│   │   ├── layout/                  # XML layouts
│   │   └── values/                  # Resources and strings
│   └── AndroidManifest.xml          # App configuration
├── build.gradle.kts                 # App-level build configuration
└── sample.json                      # Basic test data
```

## 🔒 Security Features

### **Threat Detection Algorithms**
- **Sliding Window Analysis** for temporal patterns
- **IP Range Analysis** for geographic detection
- **User Behavior Profiling** for anomaly detection
- **File Access Pattern Recognition** for data exfiltration

### **Risk Scoring System**
- **Critical (85-95)**: Immediate action required
- **High (70-84)**: Investigation needed
- **Medium (40-69)**: Monitoring recommended
- **Low (0-39)**: Baseline activity

## 🚀 Future Enhancements

### **Planned Features**
- **Real-time Monitoring** with live log streaming
- **Machine Learning** anomaly detection
- **Geolocation Mapping** of IP addresses
- **Network Topology** visualization
- **SIEM Integration** for enterprise use
- **Advanced Filtering** and search capabilities

### **Performance Optimizations**
- **Large File Handling** (GB+ log files)
- **Background Processing** with progress indicators
- **Caching System** for repeated analysis
- **Parallel Processing** for faster analysis

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request. For major changes, please open an issue first to discuss what you would like to change.

### **Development Setup**
1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**charly172001** - [GitHub Profile](https://github.com/charly172001)

## 🙏 Acknowledgments

- Android development community
- Kotlin and Moshi library contributors
- Security research community for forensic analysis patterns

## 📞 Support

If you have any questions or need help with the ForensicLogAnalyzer, please:
- Open an issue on GitHub
- Check the documentation
- Review the sample data and analysis results

---

**🔍 ForensicLogAnalyzer - Advanced Security Log Analysis for Android**
