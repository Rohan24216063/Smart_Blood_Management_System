package com.LifeSaverBD.BMS.entity;

public enum FriendshipStatus {
    PENDING,    // Friend request sent, waiting for response
    ACCEPTED,   // Friend request accepted, now friends
    DECLINED,   // Friend request declined
    BLOCKED     // User blocked
}
