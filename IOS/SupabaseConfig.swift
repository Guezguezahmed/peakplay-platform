//
// SupabaseConfig.swift
// IosDam
//
// Supabase configuration for cloud storage

import Foundation

struct SupabaseConfig {
    // Project URL
    static let projectURL = "https://thhrussbutiqfcgcluna.supabase.co"
    
    // Publishable API Key (safe for client-side use)
    static let apiKey = "sb_publishable_X6jllDEH7cYCpai41cdmNw_7EuFVrAw"
    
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
