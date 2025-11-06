/**
 * JEP 512: Compact Source Files & Instance Main
 * Beginner-friendly: Single-file programs without public static void main
 * 
 * Run with: java --enable-preview HelloWorld.java
 * 
 * This demonstrates the simplified main method syntax for single-file programs
 */
void main() {
    System.out.println("Hello, Java 25!");
    System.out.println("JEP 512: Instance Main - no need for 'public static void main(String[] args)'");
    System.out.println("Evolves seamlessly to full applications");
    
    // Can still use traditional main if needed:
    // public static void main(String[] args) { ... }
}

