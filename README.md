# HabiX - Your Personal Habits & Wellness Companion

A modern Android application designed to help you build better habits and maintain your physical and mental wellbeing through tracking, reminders, and personalized insights.

## 📱 Features

### Core Features
- **Habit Tracking** - Create, monitor, and maintain daily habits with visual progress tracking
- **Hydration Tracker** - Stay hydrated with smart water intake reminders
- **Mood Journal** - Log and track your emotional wellbeing over time
- **Dashboard** - Get an overview of your daily progress and achievements
- **Settings** - Customize app preferences and notification settings

### Wellness Features
- **Screen Break Reminders** - Take regular breaks from your device for better eye health
- **Focus & Productivity** - Track focused work sessions and maintain healthy work habits
- **Counseling Tips** - Access helpful wellness and mental health suggestions
- **Push Notifications** - Receive timely reminders and motivational notifications

### User Experience
- **Onboarding Flow** - Guided setup for new users
- **Authentication** - Secure login and sign-up with password recovery
- **Material Design** - Modern, intuitive UI built with Material Design 3

## 🛠 Tech Stack

- **Language**: Kotlin
- **Platform**: Android (API 24+)
- **Minimum SDK**: 24 (Android 7.0)
- **Target SDK**: 36 (Android 14+)
- **Build System**: Gradle with Kotlin DSL
- **Architecture**: MVVM with Fragments
- **UI Framework**: AndroidX, Material Design 3
- **Key Libraries**:
  - AndroidX (Core, AppCompat, Constraint Layout, Coordinator Layout)
  - RecyclerView for list management
  - GSON for JSON serialization
  - WorkManager for background tasks

## 🚀 Getting Started

### Prerequisites
- Android Studio (Arctic Fox or later recommended)
- Java 17 or higher
- Android SDK 36 (API level 36)
- Gradle 8.0 or later

### Setup Instructions

1. **Clone the Repository**
   ```bash
   git clone <repository-url>
   cd HabiX
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing Android Studio project"
   - Navigate to the HabiX folder and select it

3. **Build the Project**
   ```bash
   ./gradlew build
   ```
   Or use Android Studio's "Build" menu

4. **Run the App**
   - Connect an Android device or start an emulator
   - Click the "Run" button in Android Studio or execute:
   ```bash
   ./gradlew installDebug
   ```

### Project Structure

```
HabiX/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/habix/
│   │   │   │   ├── activities/      # Activity components
│   │   │   │   ├── fragments/       # Fragment components
│   │   │   │   ├── adapters/        # RecyclerView adapters
│   │   │   │   ├── models/          # Data models
│   │   │   │   ├── workers/         # Background workers
│   │   │   │   └── receivers/       # Broadcast receivers
│   │   │   ├── res/                 # Resources (layouts, strings, colors, etc.)
│   │   │   └── AndroidManifest.xml
│   │   ├── test/                    # Unit tests
│   │   └── androidTest/             # Instrumented tests
│   ├── build.gradle.kts             # App-level build configuration
│   └── proguard-rules.pro           # ProGuard rules
├── gradle/                          # Gradle configuration
├── build.gradle.kts                 # Root build configuration
├── settings.gradle.kts              # Project settings
└── gradle.properties                # Gradle properties
```

## 📋 App Screens

### Authentication Flow
- **Splash Screen** - Initial loading screen
- **Onboarding** - First-time user introduction
- **Login** - User authentication
- **Sign Up** - New user registration
- **Forgot Password** - Password recovery

### Main Application
- **Home** - Quick access to main features
- **Dashboard** - Daily progress overview
- **Habits** - Habit management and tracking
- **Hydration Tracker** - Water intake logging
- **Mood Journal** - Emotional tracking
- **Focus & Productivity** - Work session tracking
- **Screen Break** - Break reminders
- **Counseling Tips** - Wellness suggestions
- **Settings** - App configuration

## 🔧 Build & Release

### Debug Build
```bash
./gradlew assembleDebug
```

### Release Build
```bash
./gradlew assembleRelease
```

The built APK will be located in `app/build/outputs/apk/`

## 📝 Permissions

The app requests the following permissions:
- **Camera** - For potential profile photo capture
- **Read Media/External Storage** - For accessing images
- **Post Notifications** - For habit reminders and notifications
- **Schedule Exact Alarm** - For precise reminder notifications
- **Wake Lock** - For background task execution

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests on device/emulator:
```bash
./gradlew connectedAndroidTest
```

## 📦 Dependencies

Dependencies are managed through Gradle Version Catalog (`gradle/libs.versions.toml`). Key dependencies include:
- androidx.core:core-ktx
- androidx.appcompat:appcompat
- com.google.android.material:material
- androidx.constraintlayout:constraintlayout
- androidx.coordinatorlayout:coordinatorlayout
- androidx.recyclerview:recyclerview
- com.google.code.gson:gson

## 🌐 Features in Progress

This is an actively developed project. Upcoming enhancements may include:
- Cloud synchronization
- Social features
- Advanced analytics
- Wearable integration
- Dark mode optimization

## 🤝 Contributing

To contribute to HabiX:
1. Create a feature branch (`git checkout -b feature/AmazingFeature`)
2. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
3. Push to the branch (`git push origin feature/AmazingFeature`)
4. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🎯 Future Roadmap

- [ ] Backend API integration for cloud sync
- [ ] Advanced habit analytics and reporting
- [ ] Social sharing of achievements
- [ ] Wearable app companion
- [ ] Multiple language support
- [ ] Offline-first data synchronization
- [ ] AI-powered habit suggestions

## 📧 Support

For issues, bug reports, or feature requests, please open an issue in the repository or contact the development team.

## 🙏 Acknowledgments

Built with Android best practices and modern Kotlin development patterns. Special thanks to the Android community for their excellent libraries and documentation.

---

**Happy Habit Building! 💪**

*HabiX - Transform Your Habits, Transform Your Life*
