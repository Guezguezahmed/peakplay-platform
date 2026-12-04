//
// SupabaseConfig.swift
// IosDam
//
// Supabase configuration for cloud storage

import Foundation

struct SupabaseConfig {
    // Project URL (provide via SUPABASE_URL environment variable in Xcode Scheme)
    static let projectURL = ProcessInfo.processInfo.environment["SUPABASE_URL"] ?? "https://your-project.supabase.co"
    
    // Publishable API Key (provide via SUPABASE_ANON_KEY environment variable)
    static let apiKey = ProcessInfo.processInfo.environment["SUPABASE_ANON_KEY"] ?? "YOUR_SUPABASE_PUBLISHABLE_KEY"
    
    // Storage bucket name
    static let bucketName = "avatars"
    
    // Storage API base URL
    static var storageURL: String {
        return "\(projectURL)/storage/v1/object"
    }
    
    // Public URL for accessing images
    static func publicURL(for filename: String) -> String {
        return "\(storageURL)/public/\(bucketName)/\(filename)"
    }
}
