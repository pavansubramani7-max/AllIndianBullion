# All India Bullion (AIB) — Android App

> **Your Trusted Bullion Partner** — Live gold, silver & commodity prices for India, powered by Yahoo Finance, IBJA, MCX, and Ambica Aspot.

---

## Overview

All India Bullion is a feature-rich Android application that delivers real-time precious metal prices, Indian market rates, city-wise rates across 25 states, a multi-function bullion calculator, an AI-powered chatbot, price alerts, and a home-screen widget — all with a premium dark gold UI.

- **Package:** `com.aib.allindianbullion`
- **Version:** 2.0 (versionCode 2)
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 34 (Android 14)
- **Language:** Java
- **Architecture:** MVVM + LiveData + Repository pattern

---

## Features

### Live Rates (30-second auto-refresh)
- Gold spot (XAU/USD), Silver spot (XAG/USD), Platinum, Palladium
- USD/INR, EUR/USD, GBP/USD, JPY/USD forex rates
- MCX Gold & Silver near-month futures with day High/Low
- IBJA 999 & 995 gold rates (pre-GST and GST-inclusive)
- Ambica Aspot live buy/sell spreads (all-tax inclusive)
- SENSEX, NIFTY 50 indices
- Brent Crude, WTI Crude, Natural Gas
- Bitcoin (BTC) and Ethereum (ETH) in USD and INR
- Day High/Low for all instruments
- Sparkline mini-charts and dual-axis trend charts (MPAndroidChart)
- Real-time micro-fluctuation animation between network fetches

### Home Screen
- Hero gold & silver price cards with flash animation on price change
- Spot price strip (Gold $, Silver $, USD/INR, Gold ₹/oz, Silver ₹/oz)
- IBJA Gold Products table: RETAIL 995, RTGS 995, 995+GST, RETAIL 999, RTGS 999, 999+GST
- IBJA Silver Products table: RETAIL 999, RTGS 999, 999+GST
- Karat price table: 24K, 23K, 22K, 20K, 18K, 14K (per 10g)
- Gold & Silver coin rates (1g, 5g, 8g, 10g gold coins; 10g, 100g silver coins)
- Live IST clock with countdown to next refresh
- WhatsApp share button for today's rates
- Quick navigation tiles: Calculator, City Rates, Contact

### Calculator (4 tabs)
1. **Unit Converter** — gram, 10g, kg, tola, ounce × Gold 24K/22K/18K/Silver; shows value + 3% GST
2. **Making Charges** — base metal value + making (% or flat) + GST (3%/5%/18%); shows per-gram final cost
3. **Buy/Sell Spread** — profit/loss calculator with breakeven (incl. 3% GST)
4. **TCS & TDS** — 1% TCS on purchases >₹2 lakh, TDS calculator, net payable with GST

All rates auto-populate from live prices; user can override and reset.

### City Rates
- Gold 24K, Gold 22K, Silver per kg for 25 Indian states/cities
- City-specific offsets derived from IBJA national base rate
- Search/filter by state or city name
- Quick-scroll pills: Mumbai, Delhi, Bangalore, Chennai, Kolkata, Jaipur, Hyderabad, Ahmedabad
- Summary bar showing national base rates (GST-inclusive) with IST timestamp

### AI Chat (AIBullionBot)
- Full-screen dialog powered by **Google Gemini 2.0 Flash**
- Receives live price context (gold, silver, MCX, forex, crypto, SENSEX) with every query
- Smart rule-based fallback engine (works without API key or network)
- Quick prompt chips: Gold price today, Silver rate per kg, USD/INR rate, MCX gold rate, GST on gold, Investment tips
- Handles: greetings, gold/silver prices, forex, MCX, karat/purity, GST/TCS/TDS, city rates, investment advice, IBJA info, platinum/palladium, crypto, calculator hints
- Chat history with typing indicator; clear chat button

### Contact & Enquiry
- Full-screen dialog with contact details (phone, email, website, WhatsApp, Instagram, Twitter)
- Enquiry form: Name, Phone, Email, City, Enquiry Type (Gold Purchase / Silver Purchase / Gold Loan / Jewellery Valuation / Hallmarking Query / Other), Message
- Client-side validation
- Firebase Firestore submission (stub — ready for google-services.json)

### Price Alerts
- Toggle alerts on/off globally
- Gold alert: seekbar ±10% around current price, fires notification on threshold crossing
- Silver alert: same mechanism
- USD/INR alert: manual target entry
- Push notifications with vibration and gold/silver color accent
- Notification channel: `aib_price_alerts` (HIGH importance)

### Home Screen Widget
- Shows Gold 24K (GST-inclusive), Silver (GST-inclusive), USD/INR
- Displays last update time and data source (Ambica/Live)
- Tap to open app

---

## Data Sources (All Free, No API Key Required)

| Source | Data |
|---|---|
| Yahoo Finance v8 (`query1` + `query2` fallback) | XAU, XAG, XPT, XPD, USD/INR, EUR/USD, GBP/USD, JPY/USD, BZ=F, CL=F, NG=F, ^BSESN, ^NSEI, BTC-USD, ETH-USD, GOLDM.MCX, SILVERM.MCX |
| goldprice.org | XAU, XAG, XPT, XPD backup |
| metals.live | XAU, XAG backup |
| CoinGecko | BTC, ETH backup |
| open.er-api.com → fawaz CDN | USD/INR forex backup chain |
| Ambica Aspot (ambicaaspot.com) | Live Indian buy/sell spreads, MCX futures, IBJA rates |
| IBJA (ibja.co) | Gold 999/995 per 10g, Silver per kg |
| GoodReturns | Gold/Silver fallback scrape |

**Fetch strategy:** 19 parallel tasks with 12-second CountDownLatch; Indian rates cached for 30 seconds; full network fetch every 30 seconds; 1-second UI tick with micro-fluctuation animation.

---

## Architecture

```
app/
├── AIBApplication.java              # Application class
├── MainActivity.java                # Bottom nav host (4 tabs + FAB AI Chat)
├── SplashActivity.java              # Animated splash (2.5s)
│
├── data/
│   ├── model/
│   │   ├── MetalPrice.java          # Core price model + all calculations
│   │   └── Enquiry.java             # Contact enquiry model
│   ├── network/
│   │   ├── IndianPriceService.java  # Ambica → MCX Yahoo → IBJA → GoodReturns → Derived
│   │   ├── AmbicaAspotService.java  # Ambica Aspot live scraper
│   │   ├── FirebaseService.java     # Firestore stub
│   │   ├── AIBFirebaseMessagingService.java
│   │   ├── ExchangeRateApi.java
│   │   ├── MetalsApiService.java
│   │   ├── RetrofitClient.java
│   │   └── ...                      # Response models
│   └── repository/
│       ├── MetalPriceRepository.java  # 19-parallel fetch, caching, fallback chain
│       ├── MetalPriceViewModel.java   # LiveData, 1s tick, micro-fluctuation
│       └── ViewModelHolder.java       # Singleton ViewModel holder
│
├── ui/
│   ├── home/HomeFragment.java
│   ├── liverates/LiveRatesFragment.java
│   ├── calculator/CalculatorFragment.java
│   ├── cityrates/CityRatesFragment.java + CityRatesAdapter.java
│   ├── chat/AiChatFragment.java + AIBullionBot.java + ChatAdapter.java + ChatMessage.java
│   ├── contact/ContactFragment.java
│   └── alerts/PriceAlertsFragment.java
│
├── services/
│   ├── PriceAlertService.java       # Notification alerts for gold/silver/forex
│   └── PriceHistoryService.java     # Price history tracking (1 year, daily/weekly/monthly)
│
├── widget/
│   └── LiveRatesWidget.java         # Home screen AppWidget
│
└── utils/
    ├── AppConstants.java            # Intervals, karat multipliers, 25 Indian states
    ├── NumberFormatter.java         # ₹ formatting, compact, change formatting
    ├── PriceCalculator.java         # Unit conversion, spread profit, TCS/TDS
    └── Validators.java              # Form validation
```

---

## Navigation

Bottom navigation bar (4 tabs) + floating AI Chat button:

| Tab | Fragment | Icon |
|---|---|---|
| Home | HomeFragment | ic_home |
| Rates | LiveRatesFragment | ic_trending_up |
| Calc | CalculatorFragment | ic_calculate |
| Cities | CityRatesFragment | ic_location_city |
| *(FAB)* | AiChatFragment (dialog) | ic_ai_chat |

Contact opens as a dialog from the Home quick-nav tile or AI Chat.

---

## Price Calculation Logic

All prices follow **Budget 2024** Indian duty structure:

| Component | Rate |
|---|---|
| Basic Customs Duty (BCD) | 6.00% |
| AIDC + SWS | 0.90% |
| Effective Import Duty | **6.90%** |
| GST on Gold/Silver | **3.00%** |
| Total landed cost | **10.107%** |

- **Spot INR** = XAU(USD) × USD/INR
- **MCX (pre-GST)** = XAU × USD/INR × 1.069 / 31.1035 × 10
- **Retail (incl. GST)** = XAU × USD/INR × 1.069 × 1.03 / 31.1035 × 10
- **Karat price** = 24K price × karat multiplier (22K=0.9167, 18K=0.75, etc.)

---

## Setup & Build

### Prerequisites
- Android Studio 2025.x (Meerkat or later)
- JDK 17
- Android SDK 34

### Clone & Open
```bash
git clone https://github.com/pavansubramani7-max/AllIndianBullion.git
cd AllIndianBullion
```
Open in Android Studio → File → Open → select the `AllIndianBullion` folder.

### Configuration

**1. Gemini AI (optional — app works without it)**

Get a free key at https://aistudio.google.com/app/apikey, then add to `local.properties`:
```properties
gemini.api.key=YOUR_GEMINI_API_KEY_HERE
```

**2. Firebase (optional — for contact form)**

Add your `google-services.json` to `app/` and uncomment Firebase dependencies in `app/build.gradle`.

### Build
```bash
./gradlew assembleDebug
# or
./gradlew assembleRelease
```

---

## Dependencies

| Library | Version | Purpose |
|---|---|---|
| AndroidX AppCompat | 1.6.1 | Base activity/fragment support |
| Material Design 3 | 1.11.0 | UI components, bottom nav, FAB, chips |
| ConstraintLayout | 2.1.4 | Layouts |
| RecyclerView | 1.3.2 | Lists (city rates, chat) |
| SwipeRefreshLayout | 1.1.0 | Pull-to-refresh |
| Lifecycle ViewModel/LiveData | 2.6.2 | MVVM architecture |
| Retrofit 2 | 2.9.0 | HTTP client (interfaces) |
| OkHttp 3 | 4.12.0 | Direct HTTP calls + logging |
| Gson | 2.10.1 | JSON parsing |
| MPAndroidChart | v3.1.0 | Sparklines, trend charts, dual-axis chart |
| Facebook Shimmer | 0.5.0 | Loading skeleton animations |
| Lottie | 6.3.0 | Splash/loading animations |
| Glide | 4.16.0 | Image loading |
| MultiDex | 2.0.1 | DEX limit support |

---

## Permissions

| Permission | Reason |
|---|---|
| `INTERNET` | Fetch live prices from all data sources |
| `ACCESS_NETWORK_STATE` | Check connectivity before fetch |
| `POST_NOTIFICATIONS` | Price alert push notifications |
| `VIBRATE` | Notification vibration |

---

## Key Constants

| Constant | Value | Description |
|---|---|---|
| `REFRESH_INTERVAL_MS` | 1,000 ms | UI tick (micro-fluctuation) |
| `NETWORK_FETCH_INTERVAL_MS` | 30,000 ms | Real network fetch cycle |
| `REFRESH_INTERVAL_INDIAN_MS` | 30,000 ms | Indian rates (Ambica/MCX) |
| `TOLA_GRAMS` | 11.6638 g | 1 tola in grams |
| `OUNCE_GRAMS` | 31.1035 g | 1 troy ounce in grams |

---

## Roadmap

- [ ] Firebase Firestore integration for contact enquiries
- [ ] Firebase Cloud Messaging for server-pushed price alerts
- [ ] Historical price charts (7d, 30d, 1y)
- [ ] Portfolio tracker (buy price vs current price)
- [ ] SGB (Sovereign Gold Bond) tracker
- [ ] Play Store release

---

## Contributing

Pull requests are welcome. Please open an issue first to discuss major changes.

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

---

## License

This project is licensed under the MIT License — see [LICENSE](LICENSE) for details.

---

## Contact

**All India Bullion**
- Address: 23, Zaveri Bazaar, Mumbai – 400002, Maharashtra
- Phone: +91 22 4090 0000
- Email: info@allindiabullion.com
- Website: [allindiabullion.com](https://allindiabullion.com)
- WhatsApp: [wa.me/912240900000](https://wa.me/912240900000)

---

*Prices are indicative reference rates. Always verify with your jeweller or bullion dealer before transacting. This app is not a financial advisor.*
