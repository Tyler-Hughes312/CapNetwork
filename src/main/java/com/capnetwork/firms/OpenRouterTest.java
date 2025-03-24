package com.capnetwork.firms;

public class OpenRouterTest {
    public static void main(String[] args) {
        try {
            OpenRouterService service = new OpenRouterService();
            service.testConnection();
        } catch (Exception e) {
            System.err.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 