import javax.swing.*;

public class CalculatorApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CalculatorFrame();
        });
    }
}



// javac -d build src/*.java            To compile the Java source files into the build directory:

// java -cp build CalculatorApp       To run the compiled Java application