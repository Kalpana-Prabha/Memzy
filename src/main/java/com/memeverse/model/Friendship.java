package com.memeverse.model;

import java.time.LocalDateTime;

public class Friendship {
    public enum Status { PENDING, ACCEPTED, DECLINED }

    private int id;
    private int requesterId;
    private int addresseeId;
    private String requesterUsername;
    private String addresseeUsername;
    private String requesterDisplayName;
    private String addresseeDisplayName;
    private Status status;
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getRequesterId() { return requesterId; }
    public void setRequesterId(int requesterId) { this.requesterId = requesterId; }

    public int getAddresseeId() { return addresseeId; }
    public void setAddresseeId(int addresseeId) { this.addresseeId = addresseeId; }

    public String getRequesterUsername() { return requesterUsername; }
    public void setRequesterUsername(String requesterUsername) { this.requesterUsername = requesterUsername; }

    public String getAddresseeUsername() { return addresseeUsername; }
    public void setAddresseeUsername(String addresseeUsername) { this.addresseeUsername = addresseeUsername; }

    public String getRequesterDisplayName() { return requesterDisplayName; }
    public void setRequesterDisplayName(String requesterDisplayName) { this.requesterDisplayName = requesterDisplayName; }

    public String getAddresseeDisplayName() { return addresseeDisplayName; }
    public void setAddresseeDisplayName(String addresseeDisplayName) { this.addresseeDisplayName = addresseeDisplayName; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
