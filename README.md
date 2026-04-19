# All Indian Bullion - Live Gold & Silver Rates App

A real-time gold and silver price tracking application for the Indian market.

## Features

- 📊 **Live Rates** - Real-time gold and silver prices updated every 5 seconds
- 💰 **Multiple Sources** - Fetches rates from IBJA, GoodReturns, and international APIs
- 📈 **Price Charts** - Interactive charts showing price trends
- 🏆 **Karat Calculator** - Calculate prices for different gold karats (24K, 22K, 18K, etc.)
- 🌍 **City-wise Rates** - Gold and silver rates for major Indian cities
- 🔄 **Auto-refresh** - Automatic price updates with fallback mechanisms
- 💾 **Offline Support** - Cached prices when network is unavailable

## Price Sources

1. **GoldPrice.org** - Primary source (free, unlimited)
2. **Metals.live** - Backup source
3. **Metals.dev** - Additional backup
4. **IBJA** - India Bullion & Jewellers Association rates
5. **GoodReturns** - Indian market rates

## Tech Stack

- **Language**: Java
- **Platform**: Android
- **Architecture**: MVVM (Model-View-ViewModel)
- **Networking**: OkHttp
- **Charts**: MPAndroidChart
- **Data**: SharedPreferences for caching

## Installation

1. Clone the repository:
```bash
git clone https://github.com/YOUR_USERNAME/AllIndianBullion.git
```

2. Open the project in Android Studio

3. Build and run on your Android device or emulator

## API Configuration

The app uses free APIs that don't require keys. However, if you want to use GoldAPI.io:

1. Sign up at https://www.goldapi.io
2. Get your free API key (100 requests/month)
3. Update `AppConstants.java`:
```java
public static final String GOLD_API_KEY = "your_api_key_here";
```

## Screenshots

(Add your app screenshots here)

## Pricing Information

- Gold prices shown per 10 grams
- Silver prices shown per kilogram
- Includes GST calculations (3%)
- RTGS charges included
- Multiple purity options (999, 995)

## Update Frequency

Default: Every 5 seconds

To change update frequency, edit `AppConstants.java`:
```java
public static final int REFRESH_INTERVAL_MS = 5_000; // 5 seconds
```

## License

MIT License - Feel free to use and modify

## Contributing

Pull requests are welcome! For major changes, please open an issue first.

## Contact

For queries or support, please open an issue on GitHub.

---

Made with ❤️ for Indian Bullion Market
