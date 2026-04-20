# All Indian Bullion - Live Gold & Silver Rates App 🥇🥈

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A professional real-time gold and silver price tracking application for the Indian bullion market. Get live rates updated every 5 seconds from multiple trusted sources including IBJA, GoodReturns, and international APIs.

## 📱 Features

### 🔴 Live Rates
- **Real-time Updates**: Prices refresh every 5 seconds automatically
- **Multiple Sources**: Fetches from 4+ free APIs with intelligent fallback
- **Accurate Pricing**: Verified calculations matching IBJA and MCX rates
- **Price Changes**: Live tracking of price movements with up/down indicators
- **Offline Support**: Cached prices available when network is unavailable

### 💰 Comprehensive Price Information

#### Gold Rates
- **Multiple Karats**: 24K, 23K, 22K, 20K, 18K, 14K
- **Purity Levels**: 999 (24K), 995, and custom purities
- **Product Types**: Retail, RTGS, with GST calculations
- **Per 10 Grams**: Standard Indian measurement
- **Coin Prices**: 1g, 5g, 8g, 10g gold coins with making charges

#### Silver Rates
- **999 Purity**: Standard silver rates
- **Per Kilogram**: Indian market standard
- **Product Types**: Retail, RTGS, with GST
- **Coin Prices**: 10g, 100g silver coins

### 📊 Interactive Charts
- **Dollar vs Gold**: Inverse relationship visualization
- **Gold Trend Chart**: 30-point historical trend
- **Silver Trend Chart**: Real-time price movements
- **Smooth Animations**: Cubic bezier curves for better visualization

### 🌍 City-wise Rates
- **25+ Indian Cities**: Major cities across India
- **State Coverage**: All major states included
- **Local Variations**: City-specific price differences

### 🧮 Price Calculator
- **Weight Calculator**: Calculate prices for custom weights
- **Karat Converter**: Convert between different gold purities
- **Making Charges**: Add custom making charges
- **GST Calculator**: Automatic GST calculations

### 🏪 Dealer Directory
- **Verified Dealers**: List of trusted bullion dealers
- **Contact Information**: Phone, email, address
- **Location Maps**: Integrated Google Maps

### 📞 Contact & Enquiry
- **Direct Enquiry**: Send enquiries to dealers
- **Firebase Integration**: Real-time enquiry management
- **Push Notifications**: Price alerts and updates

## 🔧 Technical Stack

### Core Technologies
- **Language**: Java
- **Platform**: Android (API 21+)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Min SDK**: 21 (Android 5.0 Lollipop)
- **Target SDK**: 34 (Android 14)

### Libraries & Dependencies

#### Networking
- **OkHttp**: HTTP client for API calls
- **Retrofit**: Type-safe REST client
- **Gson**: JSON parsing

#### UI Components
- **Material Design**: Modern UI components
- **ViewBinding**: Type-safe view access
- **SwipeRefreshLayout**: Pull-to-refresh functionality
- **RecyclerView**: Efficient list rendering

#### Charts & Visualization
- **MPAndroidChart**: Beautiful interactive charts
- **Custom Animations**: Smooth price transitions

#### Firebase Services
- **Firebase Messaging**: Push notifications
- **Firebase Firestore**: Real-time database
- **Firebase Analytics**: User behavior tracking

#### Data Persistence
- **SharedPreferences**: Local caching
- **Gson Serialization**: Object storage

## 🌐 API Sources

### Primary Sources (Free, No API Key Required)

1. **GoldPrice.org** ⭐ (Primary)
   - URL: `https://data-asg.goldprice.org/dbXRates/USD`
   - ✅ 100% FREE
   - ✅ Unlimited requests
   - ✅ Real-time data with change tracking
   - ✅ No authentication needed

2. **Metals.live** (Backup #1)
   - URL: `https://metals.live/api/spot`
   - ✅ 100% FREE
   - ✅ Simple JSON API
   - ✅ Good uptime

3. **Metals.dev** (Backup #2)
   - URL: `https://api.metals.dev/v1/latest`
   - ✅ 100% FREE
   - ✅ Reliable data
   - ✅ Multiple metal support

4. **GoldAPI.io** (Optional)
   - URL: `https://www.goldapi.io/api/`
   - ⚠️ Requires API key
   - ✅ FREE tier: 100 requests/month
   - Sign up: https://www.goldapi.io

### Exchange Rate APIs (USD/INR)

1. **ExchangeRate-API.com** ⭐ (Primary)
   - URL: `https://api.exchangerate-api.com/v4/latest/USD`
   - ✅ 100% FREE
   - ✅ Unlimited requests
   - ✅ Real-time forex rates
   - ✅ No authentication needed

2. **Open.er-api.com** (Backup #1)
   - URL: `https://open.er-api.com/v6/latest/USD`
   - ✅ 100% FREE
   - ✅ Unlimited requests
   - ✅ No API key required

3. **Frankfurter.app** (Backup #2)
   - URL: `https://api.frankfurter.app/latest?from=USD&to=INR`
   - ✅ 100% FREE
   - ✅ European Central Bank data
   - ✅ Highly reliable

4. **CurrencyAPI.com** (Backup #3)
   - URL: `https://api.currencyapi.com/v3/latest`
   - ✅ FREE tier available
   - ✅ Good uptime

5. **ExchangeRatesAPI.io** (Backup #4)
   - URL: `https://api.exchangeratesapi.io/latest`
   - ✅ FREE tier available
   - ✅ Additional fallback

## 📐 Price Calculation Formula

### Gold Calculation
```java
// International spot to Indian retail
Gold per gram (INR) = (XAU/USD × USD/INR × GOLD_FACTOR) / 31.1035

// Current factors (December 2024)
GOLD_FACTOR = 1.0604  // Includes 6% customs duty + 3% GST

// Example:
// $2,650/oz × ₹83 × 1.0604 / 31.1035 = ₹7,500/gram
// ₹7,500 × 10 = ₹75,000 per 10 grams (24K)
```

### Silver Calculation
```java
// International spot to Indian retail
Silver per gram (INR) = (XAG/USD × USD/INR × SILVER_FACTOR) / 31.1035

// Current factors (December 2024)
SILVER_FACTOR = 1.125  // Includes 3% GST + market premium

// Example:
// $30/oz × ₹83 × 1.125 / 31.1035 = ₹90/gram
// ₹90 × 1000 = ₹90,000 per kilogram
```

### Karat Multipliers
```java
24K (100% Pure) = 1.0000
23K (95.8% Pure) = 0.9583
22K (91.6% Pure) = 0.9167
20K (83.3% Pure) = 0.8333
18K (75.0% Pure) = 0.7500
14K (58.3% Pure) = 0.5833
```

## 🚀 Installation & Setup

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK (API 21+)
- Git

### Clone Repository
```bash
git clone https://github.com/pavansubramani7-max/AllIndianBullion.git
cd AllIndianBullion
```

### Open in Android Studio
1. Open Android Studio
2. Click "Open an Existing Project"
3. Navigate to the cloned directory
4. Wait for Gradle sync to complete

### Configuration (Optional)

#### Add GoldAPI.io Key (Optional)
If you want to use GoldAPI.io as an additional source:

1. Sign up at https://www.goldapi.io
2. Get your free API key
3. Open `app/src/main/java/com/aib/allindianbullion/utils/AppConstants.java`
4. Replace:
```java
public static final String GOLD_API_KEY = "YOUR_GOLDAPI_KEY";
```
with:
```java
public static final String GOLD_API_KEY = "your_actual_api_key_here";
```

#### Firebase Setup (Optional)
For push notifications and enquiry management:

1. Create a Firebase project at https://console.firebase.google.com
2. Add your Android app to the project
3. Download `google-services.json`
4. Place it in `app/` directory
5. Enable Firebase Messaging and Firestore

### Build & Run
```bash
# Build debug APK
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug

# Or simply click "Run" in Android Studio
```

## ⚙️ Configuration Options

### Update Frequency
Default: Every 5 seconds

To change, edit `AppConstants.java`:
```java
// Options:
public static final int REFRESH_INTERVAL_MS = 1_000;   // 1 second (aggressive)
public static final int REFRESH_INTERVAL_MS = 5_000;   // 5 seconds (recommended)
public static final int REFRESH_INTERVAL_MS = 10_000;  // 10 seconds (conservative)
public static final int REFRESH_INTERVAL_MS = 30_000;  // 30 seconds (battery saver)
```

### Price Factors
To adjust for market changes, edit `MetalPrice.java`:
```java
private static final double GOLD_FACTOR   = 1.0604;  // Adjust based on duty/GST
private static final double SILVER_FACTOR = 1.125;   // Adjust based on market
```

## 📱 App Structure

```
AllIndianBullion/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/aib/allindianbullion/
│   │   │   │   ├── data/
│   │   │   │   │   ├── model/
│   │   │   │   │   │   ├── MetalPrice.java          # Price data model
│   │   │   │   │   │   ├── Dealer.java              # Dealer model
│   │   │   │   │   │   └── Enquiry.java             # Enquiry model
│   │   │   │   │   ├── network/
│   │   │   │   │   │   ├── GoldPriceOrgApi.java     # GoldPrice.org API
│   │   │   │   │   │   ├── MetalsLiveApi.java       # Metals.live API
│   │   │   │   │   │   ├── ExchangeRateApi.java     # Forex API
│   │   │   │   │   │   └── FirebaseService.java     # Firebase integration
│   │   │   │   │   └── repository/
│   │   │   │   │       ├── MetalPriceRepository.java # Data repository
│   │   │   │   │       └── MetalPriceViewModel.java  # ViewModel
│   │   │   │   ├── ui/
│   │   │   │   │   ├── home/
│   │   │   │   │   │   └── HomeFragment.java         # Home screen
│   │   │   │   │   ├── liverates/
│   │   │   │   │   │   └── LiveRatesFragment.java    # Live rates screen
│   │   │   │   │   ├── calculator/
│   │   │   │   │   │   └── CalculatorFragment.java   # Price calculator
│   │   │   │   │   ├── cityrates/
│   │   │   │   │   │   └── CityRatesFragment.java    # City-wise rates
│   │   │   │   │   ├── dealers/
│   │   │   │   │   │   └── DealersFragment.java      # Dealer directory
│   │   │   │   │   └── contact/
│   │   │   │   │       └── ContactFragment.java      # Contact form
│   │   │   │   ├── utils/
│   │   │   │   │   ├── AppConstants.java             # App constants
│   │   │   │   │   ├── NumberFormatter.java          # Number formatting
│   │   │   │   │   ├── PriceCalculator.java          # Price calculations
│   │   │   │   │   └── Validators.java               # Input validation
│   │   │   │   ├── MainActivity.java                 # Main activity
│   │   │   │   └── SplashActivity.java               # Splash screen
│   │   │   └── res/
│   │   │       ├── layout/                           # XML layouts
│   │   │       ├── drawable/                         # Images & icons
│   │   │       ├── values/                           # Strings, colors, themes
│   │   │       └── menu/                             # Navigation menu
│   └── build.gradle                                  # App-level Gradle
├── build.gradle                                      # Project-level Gradle
├── settings.gradle                                   # Gradle settings
├── .gitignore                                        # Git ignore rules
└── README.md                                         # This file
```

## 🎨 Screenshots

### Home Screen
- Live gold and silver prices
- Quick access to all features
- Price trend indicators

### Live Rates Screen
- Real-time price updates
- Interactive charts
- Karat-wise pricing
- Product-wise rates

### Calculator Screen
- Custom weight calculations
- Karat conversion
- Making charges
- GST calculations

### City Rates Screen
- 25+ Indian cities
- State-wise filtering
- Local price variations

## 🔒 Security & Privacy

- **No Personal Data Collection**: App doesn't collect personal information
- **Secure API Calls**: HTTPS only
- **Local Caching**: Data stored locally on device
- **No Tracking**: No third-party analytics (except Firebase if enabled)
- **Open Source**: Code is transparent and auditable

## 🐛 Known Issues & Limitations

1. **API Rate Limits**: Free APIs may have rate limits
   - Solution: Multiple fallback sources implemented

2. **Price Accuracy**: Prices are indicative, not guaranteed
   - Always verify with local dealers before transactions

3. **Network Dependency**: Requires internet for live updates
   - Cached prices available offline

4. **Regional Variations**: Prices may vary by location
   - City-wise rates provided for reference

## 🛠️ Troubleshooting

### App Not Showing Live Rates
1. Check internet connection
2. Verify API sources are accessible
3. Clear app cache and restart
4. Check if using cached/demo data banner appears

### Prices Seem Incorrect
1. Verify USD/INR exchange rate is current
2. Check if factors need adjustment in `MetalPrice.java`
3. Compare with IBJA official rates
4. Ensure app is fetching from correct API

### Build Errors
1. Clean and rebuild project: `Build > Clean Project`
2. Invalidate caches: `File > Invalidate Caches / Restart`
3. Update Gradle: `./gradlew wrapper --gradle-version=8.6`
4. Sync Gradle files: `File > Sync Project with Gradle Files`

## 📈 Future Enhancements

- [ ] Historical price charts (1 week, 1 month, 1 year)
- [ ] Price alerts and notifications
- [ ] Comparison with international markets
- [ ] Multi-currency support
- [ ] Dark/Light theme toggle
- [ ] Widget for home screen
- [ ] Export price data to CSV/PDF
- [ ] Dealer ratings and reviews
- [ ] Live chat with dealers
- [ ] Investment calculator
- [ ] SIP calculator for gold
- [ ] News and market updates

## 🤝 Contributing

Contributions are welcome! Here's how you can help:

1. **Fork the repository**
2. **Create a feature branch**
   ```bash
   git checkout -b feature/AmazingFeature
   ```
3. **Commit your changes**
   ```bash
   git commit -m 'Add some AmazingFeature'
   ```
4. **Push to the branch**
   ```bash
   git push origin feature/AmazingFeature
   ```
5. **Open a Pull Request**

### Contribution Guidelines
- Follow existing code style
- Add comments for complex logic
- Test thoroughly before submitting
- Update README if adding new features
- Keep commits atomic and well-described

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

```
MIT License

Copyright (c) 2024 All Indian Bullion

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## 👨‍💻 Author

**Pavan Subramani**
- GitHub: [@pavansubramani7-max](https://github.com/pavansubramani7-max)
- Project: [All Indian Bullion](https://github.com/pavansubramani7-max/AllIndianBullion)

## 🙏 Acknowledgments

- **GoldPrice.org** - For providing free, reliable gold and silver price data
- **Metals.live** - For backup price data API
- **Open Exchange Rates** - For USD/INR exchange rate data
- **IBJA** - India Bullion & Jewellers Association for market standards
- **MPAndroidChart** - For beautiful chart library
- **Firebase** - For backend services
- **Material Design** - For UI components and guidelines

## 📞 Support

For support, questions, or feedback:

- **Issues**: [GitHub Issues](https://github.com/pavansubramani7-max/AllIndianBullion/issues)
- **Discussions**: [GitHub Discussions](https://github.com/pavansubramani7-max/AllIndianBullion/discussions)
- **Email**: Open an issue for contact

## 📊 Project Stats

- **Language**: Java
- **Lines of Code**: ~5,000+
- **Files**: 97+
- **API Sources**: 4+
- **Supported Cities**: 25+
- **Update Frequency**: 5 seconds
- **Min Android Version**: 5.0 (API 21)

## 🌟 Star History

If you find this project useful, please consider giving it a ⭐ on GitHub!

---

<div align="center">

**Made with ❤️ for the Indian Bullion Market**

[Report Bug](https://github.com/pavansubramani7-max/AllIndianBullion/issues) · [Request Feature](https://github.com/pavansubramani7-max/AllIndianBullion/issues) · [Documentation](https://github.com/pavansubramani7-max/AllIndianBullion/wiki)

</div>
