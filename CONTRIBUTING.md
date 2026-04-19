# Contributing to All Indian Bullion

First off, thank you for considering contributing to All Indian Bullion! It's people like you that make this app better for everyone.

## 🤝 How Can I Contribute?

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates. When you create a bug report, include as many details as possible:

**Bug Report Template:**
```
**Describe the bug**
A clear and concise description of what the bug is.

**To Reproduce**
Steps to reproduce the behavior:
1. Go to '...'
2. Click on '....'
3. Scroll down to '....'
4. See error

**Expected behavior**
A clear and concise description of what you expected to happen.

**Screenshots**
If applicable, add screenshots to help explain your problem.

**Device Information:**
 - Device: [e.g. Samsung Galaxy S21]
 - OS: [e.g. Android 12]
 - App Version: [e.g. 1.0.0]

**Additional context**
Add any other context about the problem here.
```

### Suggesting Enhancements

Enhancement suggestions are tracked as GitHub issues. When creating an enhancement suggestion, include:

- **Use a clear and descriptive title**
- **Provide a detailed description** of the suggested enhancement
- **Explain why this enhancement would be useful**
- **List some examples** of how it would be used

### Pull Requests

1. **Fork the repository** and create your branch from `main`
2. **Make your changes** following our coding standards
3. **Test your changes** thoroughly
4. **Update documentation** if needed
5. **Submit a pull request**

## 💻 Development Setup

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or higher
- Android SDK (API 21+)
- Git

### Setup Steps

1. **Fork and Clone**
   ```bash
   git clone https://github.com/YOUR_USERNAME/AllIndianBullion.git
   cd AllIndianBullion
   ```

2. **Create a Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Open in Android Studio**
   - Open Android Studio
   - Click "Open an Existing Project"
   - Navigate to the cloned directory
   - Wait for Gradle sync

4. **Make Your Changes**
   - Write clean, readable code
   - Follow existing code style
   - Add comments for complex logic

5. **Test Your Changes**
   - Build the app: `./gradlew assembleDebug`
   - Run on device/emulator
   - Test all affected features

6. **Commit Your Changes**
   ```bash
   git add .
   git commit -m "Add: Brief description of your changes"
   ```

7. **Push to Your Fork**
   ```bash
   git push origin feature/your-feature-name
   ```

8. **Create Pull Request**
   - Go to your fork on GitHub
   - Click "New Pull Request"
   - Fill in the PR template
   - Submit!

## 📝 Coding Standards

### Java Code Style

- **Indentation**: 4 spaces (no tabs)
- **Line Length**: Maximum 120 characters
- **Naming Conventions**:
  - Classes: `PascalCase` (e.g., `MetalPrice`)
  - Methods: `camelCase` (e.g., `fetchLivePrices`)
  - Variables: `camelCase` (e.g., `goldPrice`)
  - Constants: `UPPER_SNAKE_CASE` (e.g., `GOLD_FACTOR`)

### Code Organization

```java
// 1. Package declaration
package com.aib.allindianbullion.data.model;

// 2. Imports (grouped and sorted)
import android.content.Context;
import java.util.List;

// 3. Class documentation
/**
 * Represents metal price data with calculations
 */
public class MetalPrice {
    
    // 4. Constants
    private static final double GOLD_FACTOR = 1.0604;
    
    // 5. Instance variables
    public double xauUsd;
    private String timestamp;
    
    // 6. Constructor
    public MetalPrice(double xauUsd) {
        this.xauUsd = xauUsd;
    }
    
    // 7. Public methods
    public double getGoldPerGramInr() {
        return calculateGoldPrice();
    }
    
    // 8. Private methods
    private double calculateGoldPrice() {
        // Implementation
    }
}
```

### Comments

- **Use comments** to explain "why", not "what"
- **Add JavaDoc** for public methods
- **Keep comments updated** when code changes

```java
/**
 * Calculates Indian retail gold price per gram
 * 
 * @return Gold price in INR per gram including duties and GST
 */
public double getGoldPerGramInr() {
    // Apply customs duty (6%) and GST (3%) to international spot price
    return (xauUsd * usdInr * GOLD_FACTOR) / TROY;
}
```

### XML Layout Style

- Use meaningful IDs: `tv_gold_price` not `textView1`
- Group related attributes
- Use `dp` for dimensions, `sp` for text sizes
- Follow Material Design guidelines

```xml
<TextView
    android:id="@+id/tv_gold_price"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/gold_price"
    android:textSize="18sp"
    android:textColor="@color/gold"
    android:padding="16dp" />
```

## 🧪 Testing

### Before Submitting PR

- [ ] App builds without errors
- [ ] App runs on emulator/device
- [ ] No crashes or ANRs
- [ ] UI looks correct on different screen sizes
- [ ] All features work as expected
- [ ] No new warnings in Logcat
- [ ] Code follows style guidelines

### Testing Checklist

- [ ] Test on Android 5.0 (API 21) minimum
- [ ] Test on latest Android version
- [ ] Test with slow/no internet connection
- [ ] Test with cached data
- [ ] Test all navigation flows
- [ ] Test edge cases (0 values, very large numbers)

## 📋 Commit Message Guidelines

Use clear and meaningful commit messages:

### Format
```
Type: Brief description (50 chars or less)

More detailed explanation if needed (wrap at 72 chars)
```

### Types
- **Add**: New feature or functionality
- **Fix**: Bug fix
- **Update**: Update existing feature
- **Refactor**: Code refactoring
- **Docs**: Documentation changes
- **Style**: Code style changes (formatting, etc.)
- **Test**: Adding or updating tests
- **Chore**: Maintenance tasks

### Examples
```
Add: Gold price calculator with karat conversion

Fix: Crash when fetching rates with no internet

Update: Improve chart animation performance

Refactor: Extract price calculation logic to utility class

Docs: Add API documentation for MetalPrice class
```

## 🔍 Code Review Process

1. **Automated Checks**: GitHub Actions will run (if configured)
2. **Manual Review**: Maintainer will review your code
3. **Feedback**: You may receive comments/suggestions
4. **Updates**: Make requested changes if needed
5. **Approval**: Once approved, PR will be merged

### What We Look For

- ✅ Code quality and readability
- ✅ Follows coding standards
- ✅ Proper error handling
- ✅ No performance issues
- ✅ Documentation updated
- ✅ Tests pass (if applicable)

## 🎯 Priority Areas

We especially welcome contributions in these areas:

1. **Bug Fixes**: Always appreciated!
2. **Performance Improvements**: Make the app faster
3. **UI/UX Enhancements**: Better user experience
4. **New Features**: From the roadmap or your ideas
5. **Documentation**: Improve README, add tutorials
6. **Testing**: Add unit tests, integration tests
7. **Accessibility**: Make app more accessible

## 📚 Resources

### Helpful Links
- [Android Developer Guide](https://developer.android.com/guide)
- [Material Design Guidelines](https://material.io/design)
- [Java Code Conventions](https://www.oracle.com/java/technologies/javase/codeconventions-contents.html)
- [Git Basics](https://git-scm.com/book/en/v2/Getting-Started-Git-Basics)

### Project-Specific
- [API Documentation](https://github.com/pavansubramani7-max/AllIndianBullion/wiki/API-Documentation)
- [Architecture Overview](https://github.com/pavansubramani7-max/AllIndianBullion/wiki/Architecture)
- [Issue Tracker](https://github.com/pavansubramani7-max/AllIndianBullion/issues)

## ❓ Questions?

- **General Questions**: Open a [Discussion](https://github.com/pavansubramani7-max/AllIndianBullion/discussions)
- **Bug Reports**: Open an [Issue](https://github.com/pavansubramani7-max/AllIndianBullion/issues)
- **Feature Requests**: Open an [Issue](https://github.com/pavansubramani7-max/AllIndianBullion/issues) with "enhancement" label

## 🙏 Thank You!

Your contributions make this project better for everyone. We appreciate your time and effort!

---

**Happy Coding! 🚀**
