//
//  AIConfig.swift
//  IosDam
//
//  Configuration for Groq AI API

import Foundation

struct AIConfig {
    // MARK: - API Configuration
    
    /// Groq API Key (provide via GROQ_API_KEY environment variable in Xcode Scheme)
    static let apiKey = ProcessInfo.processInfo.environment["GROQ_API_KEY"] ?? "YOUR_GROQ_API_KEY"
    
    /// Groq API Base URL
    static let baseURL = "https://api.groq.com/openai/v1"
    
    /// Model to use for text generation
    /// Options: llama-3.1-70b-versatile, llama-3.1-8b-instant, mixtral-8x7b-32768
    static let textModel = "llama-3.3-70b-versatile"
    
    // MARK: - Generation Configuration
    
    /// Temperature for response randomness (0.0 - 2.0)
    static let temperature: Float = 0.7
    
    /// Maximum tokens in response
    static let maxTokens: Int = 2048
    
    /// Top-p sampling parameter
    static let topP: Float = 0.95
}
