# Scientific Calculator Application

## 📋 Project Overview

A modern, feature-rich scientific calculator application built with Java Swing. This application provides both basic and scientific calculation modes with a clean, intuitive user interface, calculation history tracking, and professional design.

## ✨ Key Features

### 🧮 Dual Calculator Modes
- **Basic Calculator**: Standard arithmetic operations with essential functions
- **Scientific Calculator**: Advanced mathematical functions including trigonometry, logarithms, and more

### 🎨 Modern UI Design
- **Clean, Professional Interface**: Modern flat design with soft shadows and rounded corners
- **Dark Theme**: Elegant dark color scheme for comfortable viewing
- **Responsive Layout**: Well-organized button grid with consistent spacing
- **Large Display Screen**: Clear, readable display for input and results

### 📊 Advanced Features
- **Calculation History**: Track and review all previous calculations
- **Expression Display**: Shows both current expression and result
- **Degree/Radian Mode**: Toggle between degree and radian modes for trigonometric functions
- **Error Handling**: Comprehensive error handling with user-friendly messages

### 🔢 Scientific Functions
- Trigonometric: sin, cos, tan, asin, acos, atan
- Logarithms: log (base 10), ln (natural log), e^x (exponential)
- Power Functions: x² (square), x^y (power), √ (square root)
- Constants: π (pi), e (Euler's number)
- Other: |x| (absolute value), 1/x (reciprocal), % (percentage)

## 🏗️ Project Structure

```
Scientific_Calculator/
│
├── src/                          # Source code directory
│   ├── Main.java                 # Application entry point
│   ├── CalculatorFrame.java      # Main window frame with card layout
│   ├── BasicPanel.java           # Basic calculator panel
│   ├── ScientificPanel.java     # Scientific calculator panel
│   ├── HistoryPanel.java         # Calculation history panel
│   ├── HistoryManager.java       # History management logic
│   └── ExpressionParser.java    # Mathematical expression parser
│
├── build/                        # Compiled class files (auto-generated)
│
├── compile.bat                   # Windows compilation script
├── run.bat                       # Windows run script
└── README.md                     # This file
```

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)**: Version 8 or higher
- **Operating System**: Windows, Linux, or macOS

### Compilation

#### Windows:
```bash
compile.bat
```

#### Manual Compilation:
```bash
javac -d build src\*.java
```

**Important**: Always use the `-d build` flag to ensure class files are compiled to the `build` folder, keeping the `src` folder clean.

### Running the Application

#### Windows:
```bash
run.bat
```

#### Manual Execution:
```bash
java -cp build Main
```

## 🎯 Usage Guide

### Basic Calculator Mode
1. Launch the application
2. Use number buttons (0-9) to enter numbers
3. Use operation buttons (+, −, ×, ÷) for arithmetic operations
4. Press `=` to calculate the result
5. Use `C` to clear, `⌫` for backspace
6. Access scientific mode via the ⚡ button

### Scientific Calculator Mode
1. Click the ⚡ button to switch to scientific mode
2. Use scientific function buttons (sin, cos, tan, etc.)
3. Toggle between DEG/RAD modes for trigonometric functions
4. Use parentheses `(` `)` for complex expressions
5. Access constants (π, e) directly
6. Click `←` to return to basic mode

### History Feature
1. Click the 📜 button to view calculation history
2. Review all previous calculations
3. Click on any history entry to reuse it
4. History is automatically saved during the session

## 🎨 Design Features

### Color Scheme
- **Background**: Dark gray (#1E1E1E) for modern look
- **Display**: Dark gray (#282828) with white text
- **Primary Buttons**: Purple (#8A2BE2) for operators
- **Secondary Buttons**: Dark gray (#3C3C3C) for numbers
- **Function Buttons**: Steel blue (#4682B4) for scientific functions

### Layout Design
- **4-Column Grid**: Consistent button organization
- **Uniform Spacing**: 10px spacing between buttons
- **Rounded Corners**: 12px radius for buttons, 16px for display
- **Soft Shadows**: Subtle depth effects for modern appearance
- **Responsive Sizing**: Proper padding and margins throughout

## 🔧 Technical Implementation

### Key Components

1. **CalculatorFrame**: Main application window using CardLayout for panel switching
2. **BasicPanel**: Basic calculator with standard operations
3. **ScientificPanel**: Advanced calculator with scientific functions
4. **HistoryPanel**: Displays and manages calculation history
5. **ExpressionParser**: Parses and evaluates mathematical expressions
6. **HistoryManager**: Manages calculation history storage

### Design Patterns
- **CardLayout**: For switching between calculator modes
- **Custom Button Rendering**: Custom paintComponent for modern button appearance
- **Event-Driven Architecture**: Action listeners for button interactions

## 📝 Code Organization

### Clean Code Practices
- **Separation of Concerns**: Each panel handles its own UI and logic
- **Consistent Naming**: Clear, descriptive variable and method names
- **Modular Design**: Reusable components and methods
- **Error Handling**: Comprehensive exception handling

### Build System
- **Organized Structure**: Source files in `src/`, compiled files in `build/`
- **Build Scripts**: Automated compilation and execution
- **Clean Separation**: No class files in source directory

## 🎓 Exam Presentation Highlights

### Project Strengths
1. **Professional UI/UX**: Modern, clean interface with excellent visual hierarchy
2. **Comprehensive Functionality**: Both basic and scientific calculation modes
3. **User-Friendly Features**: History tracking, error handling, mode switching
4. **Clean Code Architecture**: Well-organized, maintainable code structure
5. **Cross-Platform Compatibility**: Works on Windows, Linux, and macOS

### Technical Achievements
- Custom button rendering with shadows and rounded corners
- Advanced expression parsing and evaluation
- Efficient history management system
- Responsive layout design
- Professional color scheme and typography

## 🔮 Future Enhancements

Potential improvements for future versions:
- Unit conversion features
- Graphing capabilities
- Programmer mode (binary, hex, octal)
- Customizable themes
- Export calculation history
- Keyboard shortcuts support

## 📄 License

This project is created for educational purposes.

## 👨‍💻 Development

**Project Type**: Desktop Application  
**Language**: Java  
**Framework**: Java Swing  
**IDE**: Compatible with any Java IDE (IntelliJ IDEA, Eclipse, VS Code, etc.)

## 📞 Support

For questions or issues, please refer to the code comments or documentation within the source files.

---

**Note**: This calculator application demonstrates modern Java Swing development practices with a focus on clean code, user experience, and professional design.

