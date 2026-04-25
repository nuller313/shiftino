# Shiftino 🕒

**Shiftino** is a modern Android application designed to help users track their work shifts and attendance with ease. It features full support for the Persian (Jalali) calendar, making it an ideal tool for users in Iran and other regions using the Jalali system.

## 🚀 Features

- **Attendance Management**: Log daily entry and exit times efficiently.
- **Jalali Calendar Support**: Seamless conversion between Gregorian and Jalali dates with accurate day-of-week calculations.
- **Persistent Storage**: Robust data management using Room Database for attendance logs and user settings.
- **Modern UI**: Clean and intuitive interface built with Material Design components.
- **MVVM Architecture**: Follows Android best practices for scalability and maintainability.

## 🛠 Tech Stack

- **Language**: [Kotlin](https://kotlinlang.org/)
- **Database**: [Room Persistence Library](https://developer.android.com/training/data-storage/room)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Concurrency**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- **Jetpack Components**: ViewModel, LiveData, Lifecycle
- **UI**: XML Layouts with Material Components

## 📁 Project Structure

```text
com.nuller.myapplication
├── data
│   ├── attendance      # Room Entities, DAOs, and Repositories
│   └── ...
├── viewmodel           # ViewModel implementations and Factories
├── util                # Utility classes (JalaliDateConverter, etc.)
└── ...
```

## ⚙️ Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/Shiftino.git
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync and download dependencies.
4. Run the app on your device or emulator.

## 🤝 Contributing

Contributions, issues, and feature requests are welcome! Feel free to check the [issues page](https://github.com/your-username/Shiftino/issues).

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---
*Created with ❤️ by [Nuller](https://github.com/your-username)*
