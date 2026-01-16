package com.LifeSaverBD.BMS.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.Friendship;
import com.LifeSaverBD.BMS.entity.FriendshipStatus;
import com.LifeSaverBD.BMS.entity.Message;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.FriendshipRepository;
import com.LifeSaverBD.BMS.repository.MessageRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FriendshipRepository friendshipRepository;
    
    // Send a message
    @Transactional
    public Message sendMessage(User sender, User receiver, String content, String messageType) {
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setContent(content);
        message.setMessageType(messageType != null ? messageType : "TEXT");
        message.setIsRead(false);
        
        return messageRepository.save(message);
    }
    
    // Get conversation between two users
    public List<Message> getConversation(User user1, User user2) {
        return messageRepository.findConversation(user1, user2);
    }
    
    // Get all recent conversations for a user
    public List<Map<String, Object>> getRecentConversations(User user) {
        List<Message> recentMessages = messageRepository.findRecentConversations(user);
        List<Map<String, Object>> conversations = new ArrayList<>();
        
        for (Message message : recentMessages) {
            User contact = message.getSender().getId().equals(user.getId()) 
                          ? message.getReceiver() 
                          : message.getSender();
            
            Map<String, Object> conversation = new HashMap<>();
            conversation.put("contactId", contact.getId());
            conversation.put("contactName", contact.getName());
            conversation.put("contactEmail", contact.getEmail());
            conversation.put("contactProfilePicture", null);
            
            // Check if contact is a friend
            Optional<Friendship> friendship = friendshipRepository.findFriendshipBetween(user.getId(), contact.getId());
            boolean isFriend = friendship.isPresent() && friendship.get().getStatus() == FriendshipStatus.ACCEPTED;
            conversation.put("isFriend", isFriend);
            
            conversation.put("lastMessage", message.getContent());
            conversation.put("lastMessageTime", formatTime(message.getCreatedAt()));
            conversation.put("lastMessageType", message.getMessageType());
            conversation.put("isLastMessageFromMe", message.getSender().getId().equals(user.getId()));
            
            // Count unread messages
            Long unreadCount = messageRepository.countUnreadMessagesFromSender(user, contact);
            conversation.put("unreadCount", unreadCount);
            
            conversations.add(conversation);
        }
        
        return conversations;
    }
    
    // Get conversation messages formatted for display
    public List<Map<String, Object>> getFormattedConversation(User currentUser, User contact) {
        List<Message> messages = messageRepository.findConversation(currentUser, contact);
        List<Map<String, Object>> formattedMessages = new ArrayList<>();
        
        for (Message message : messages) {
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("id", message.getId());
            messageData.put("content", message.getContent());
            messageData.put("messageType", message.getMessageType());
            messageData.put("isSent", message.getSender().getId().equals(currentUser.getId()));
            messageData.put("time", formatTime(message.getCreatedAt()));
            messageData.put("isRead", message.getIsRead());
            messageData.put("createdAt", message.getCreatedAt());
            
            if (message.getBloodRequestId() != null) {
                messageData.put("bloodRequestId", message.getBloodRequestId());
            }
            
            formattedMessages.add(messageData);
        }
        
        return formattedMessages;
    }
    
    // Mark messages as read
    @Transactional
    public void markMessagesAsRead(User receiver, User sender) {
        List<Message> unreadMessages = messageRepository.findConversation(receiver, sender)
            .stream()
            .filter(m -> m.getReceiver().getId().equals(receiver.getId()) && !m.getIsRead())
            .collect(Collectors.toList());
        
        for (Message message : unreadMessages) {
            message.setIsRead(true);
            message.setReadAt(LocalDateTime.now());
            messageRepository.save(message);
        }
    }
    
    // Get unread message count
    public Long getUnreadMessageCount(User user) {
        return messageRepository.countUnreadMessages(user);
    }
    
    // Get all friends and recent contacts
    public List<Map<String, Object>> getAllContacts(User user) {
        List<Map<String, Object>> contacts = new ArrayList<>();
        
        // Get all friends
        List<Friendship> friendships = friendshipRepository.findAllByUserIdAndStatus(user.getId(), FriendshipStatus.ACCEPTED);
        
        for (Friendship friendship : friendships) {
            User friend = friendship.getUser().getId().equals(user.getId()) 
                ? friendship.getFriend() 
                : friendship.getUser();
            
            Map<String, Object> contact = new HashMap<>();
            contact.put("userId", friend.getId());
            contact.put("userName", friend.getName());
            contact.put("userEmail", friend.getEmail());
            contact.put("profilePicture", null);
            contact.put("isFriend", true);
            contact.put("isOnline", false); // Can be implemented with WebSocket later
            
            // Get last message if exists
            Message lastMessage = messageRepository.findLatestMessage(user, friend);
            if (lastMessage != null) {
                contact.put("lastMessage", lastMessage.getContent());
                contact.put("lastMessageTime", formatTime(lastMessage.getCreatedAt()));
                
                Long unreadCount = messageRepository.countUnreadMessagesFromSender(user, friend);
                contact.put("unreadCount", unreadCount);
            } else {
                contact.put("lastMessage", "Start a conversation");
                contact.put("lastMessageTime", "");
                contact.put("unreadCount", 0L);
            }
            
            contacts.add(contact);
        }
        
        // Sort by last message time
        contacts.sort((a, b) -> {
            String timeA = (String) a.getOrDefault("lastMessageTime", "");
            String timeB = (String) b.getOrDefault("lastMessageTime", "");
            return timeB.compareTo(timeA);
        });
        
        return contacts;
    }
    
    // Update message content
    @Transactional
    public Message updateMessage(Long messageId, String newContent, User currentUser) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isEmpty()) {
            throw new RuntimeException("Message not found");
        }
        
        Message message = messageOpt.get();
        
        // Only sender can edit their message
        if (!message.getSender().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only edit your own messages");
        }
        
        message.setContent(newContent);
        return messageRepository.save(message);
    }
    
    // Delete message
    @Transactional
    public void deleteMessage(Long messageId, User currentUser) {
        Optional<Message> messageOpt = messageRepository.findById(messageId);
        if (messageOpt.isEmpty()) {
            throw new RuntimeException("Message not found");
        }
        
        Message message = messageOpt.get();
        
        // Only sender can delete their message
        if (!message.getSender().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own messages");
        }
        
        messageRepository.deleteById(messageId);
    }
    
    // Get message by ID
    public Optional<Message> getMessageById(Long messageId) {
        return messageRepository.findById(messageId);
    }
    
    // Format time for display
    private String formatTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        
        LocalDateTime now = LocalDateTime.now();
        long hoursDiff = java.time.Duration.between(dateTime, now).toHours();
        
        if (hoursDiff < 1) {
            long minutesDiff = java.time.Duration.between(dateTime, now).toMinutes();
            if (minutesDiff < 1) {
                return "Just now";
            }
            return minutesDiff + "m ago";
        } else if (hoursDiff < 24) {
            return dateTime.format(DateTimeFormatter.ofPattern("hh:mm a"));
        } else if (hoursDiff < 48) {
            return "Yesterday";
        } else {
            return dateTime.format(DateTimeFormatter.ofPattern("MMM dd"));
        }
    }
}
