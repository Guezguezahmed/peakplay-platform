//
//  ChatSession.swift
//  IosDam
//
//  Model for a chat session containing multiple messages

import Foundation

struct ChatSession: Identifiable, Codable {
    let id: UUID
    var title: String
    let date: Date
    var messages: [ChatMessage]
    var previewText: String
    
    init(id: UUID = UUID(), title: String, date: Date = Date(), messages: [ChatMessage] = [], previewText: String = "") {
        self.id = id
        self.title = title
        self.date = date
        self.messages = messages
        self.previewText = previewText
    }
}
