# Changelog

All notable changes to the All Indian Bullion project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Planned
- Historical price charts (1 week, 1 month, 1 year)
- Price alerts and notifications
- Dark/Light theme toggle
- Home screen widget
- Export data to CSV/PDF

## [1.0.0] - 2024-12-15

### Added
- 🎉 Initial release of All Indian Bullion app
- ⚡ Real-time gold and silver price tracking
- 🔄 Auto-refresh every 5 seconds
- 📊 Interactive price charts (Dollar vs Gold, Gold Trend, Silver Trend)
- 💰 Multiple karat support (24K, 23K, 22K, 20K, 18K, 14K)
- 🌍 City-wise rates for 25+ Indian cities
- 🧮 Price calculator with custom weights and making charges
- 🏪 Dealer directory with contact information
- 📞 Enquiry form with Firebase integration
- 💾 Offline support with cached prices
- 🔔 Push notifications via Firebase Messaging

### API Integration
- GoldPrice.org (Primary source)
- Metals.live (Backup #1)
- Metals.dev (Backup #2)
- GoldAPI.io (Optional)
- Open.er-api.com (USD/INR exchange rates)

### Features
- MVVM architecture for clean code
- Material Design UI components
- SwipeRefreshLayout for manual refresh
- Error handling with fallback mechanisms
- Price change indicators (up/down arrows)
- GST calculations (3% for gold and silver)
- RTGS charges included
- Multiple purity options (999, 995)
- Coin prices (1g, 5g, 8g, 10g gold; 10g, 100g silver)

### Technical
- Min SDK: API 21 (Android 5.0 Lollipop)
- Target SDK: API 34 (Android 14)
- Language: Java
- Build System: Gradle 8.6
- Libraries: OkHttp, Retrofit, Gson, MPAndroidChart, Firebase

### Price Calculations
- Gold Factor: 1.0604 (includes 6% customs duty + 3% GST)
- Silver Factor: 1.125 (includes 3% GST + market premium)
- Accurate conversion from international spot to Indian retail prices

### Security
- HTTPS-only API calls
- Local data caching with SharedPreferences
- No personal data collection
- Open source and transparent

---

## Version History

### Version Numbering
- **Major.Minor.Patch** (e.g., 1.0.0)
- **Major**: Breaking changes or major new features
- **Minor**: New features, backward compatible
- **Patch**: Bug fixes and minor improvements

### Release Types
- **[Unreleased]**: Upcoming features in development
- **[X.X.X]**: Released versions with date

---

## How to Update This File

When making changes, add them under the appropriate section:

### Added
For new features.

### Changed
For changes in existing functionality.

### Deprecated
For soon-to-be removed features.

### Removed
For now removed features.

### Fixed
For any bug fixes.

### Security
In case of vulnerabilities.

---

**Note**: This changelog is manually maintained. Please update it when making significant changes to the project.
