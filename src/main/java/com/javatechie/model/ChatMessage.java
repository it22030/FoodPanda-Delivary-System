package com.javatechie.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatMessage {
    @Id
    private String id;
    
    @com.fasterxml.jackson.annotation.JsonProperty("from")
    private String fromUser; // user, admin, rider
    
    private String userId;
    private String userName;
    private String message;
    private String time;
    private String target; // user:userId, admin, rider:riderId
    private String timestamp; // Frontend sends long or string, use string to hold both temporarily, or leave as string to parse.
    
    // Additional fields for admin/rider chat
    private String orderId;
    private String riderId;
    private String sender;
    
    @com.fasterxml.jackson.annotation.JsonProperty("read")
    private boolean readStatus;
    
    private String type;
}
