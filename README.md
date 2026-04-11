# 📰 News Launcher

A premium, modern Android application designed for exploring global news with ease. Built with a clean **MVVM architecture**, it offers a seamless experience for staying updated with the latest headlines across different countries and categories.

![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Material Design](https://img.shields.io/badge/Material--Design-757575?style=for-the-badge&logo=material-design&logoColor=white)

---

## ✨ Features

- **🌍 Global Coverage**: Fetch top headlines from major countries including India, USA, UK, Canada, Australia, and Singapore.
- **📂 Categorized News**: Browse news by categories like Technology, Business, Sports, Science, Health, and Entertainment.
- **📑 Saved Stories**: Bookmark your favorite articles to read later. Saved stories are persisted locally.
- **🔍 Detailed Reading**: View full article descriptions and high-quality images in a dedicated detail view.
- **⚡ Smart Caching**: Implements a 15-minute intelligent caching system to reduce API calls and improve performance.
- **🔄 Force Refresh**: Pull-to-refresh style update mechanism to get the latest news instantly.
- **🌓 Modern UI**: Clean interface using `BottomNavigationView`, `RecyclerView`, and `Material Design` components.

---

## 🛠️ Tech Stack

- **Language**: Java
- **Architecture**: MVVM (Model-View-ViewModel)
- **UI Components**: Fragments, LiveData, ViewModel, RecyclerView, BottomNavigationView
- **Networking**: [Retrofit 2](https://square.github.io/retrofit/) with GSON Converter
- **Image Loading**: [Glide](https://github.com/bumptech/glide)
- **Local Persistence**: SharedPreferences with GSON serialization
- **API Foundation**: [GNews API](https://gnews.io/)

---

## 🚀 Getting Started

### Prerequisites

- Android Studio Flamingo or newer
- JDK 11+
- An API Key from [GNews.io](https://gnews.io/)

### Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/harinandanmv/newsviewer-app.git
   ```

2. **Open the project** in Android Studio.

3. **Set up the API Key**:
   The app uses a default API key, but for personalization, you can update it in `NewsFragment.java`:
   ```java
   viewModel.fetchNews("YOUR_API_KEY", false);
   ```

4. **Build and Run**:
   Sync Gradle and run the app on an emulator or physical device (Min SDK: 28).

---

## 📁 Project Structure

```text
app/src/main/java/com/example/news_launcher/
├── Article.java             # Data model for news articles
├── NewsResponse.java        # API Response wrapper
├── NewsApiService.java      # Retrofit interface
├── NewsRepository.java      # Data management & Caching logic
├── NewsViewModel.java       # UI State management
├── NewsAdapter.java         # RecyclerView adapter for news list
├── MainActivity.java        # Main entry point with Navigation
├── NewsFragment.java        # List view for Home & Saved tabs
└── ArticleDetailFragment.java # Detailed article view
```

---

## 🛡️ Architecture & Caching

The app follows the **MVVM Pattern**:
- **Repository**: Manages data fetching from the API and handles the 15-minute caching logic.
- **ViewModel**: Exposes LiveData to the Fragments, ensuring UI consistency during configuration changes.
- **Persistence**: Saved articles are stored as JSON in `SharedPreferences`, allowing for offline access to bookmarked stories.

---

## 📞 Contact

For any queries or suggestions, please feel free to reach out.

**Project Link**: [https://github.com/harinandanmv/newsviewer-app.git](https://github.com/harinandanmv/newsviewer-app)
