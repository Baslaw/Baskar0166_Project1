package demo;

import org.testng.TestNG;

public class App {

    public static void main(String[] args) {

        TestNG testng = new TestNG();

        testng.setTestClasses(
            new Class[] { TestCases.class }
        );

        testng.run();
    }
}