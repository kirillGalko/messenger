package com.example.messenger.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "chats", schema = "messenger")
@Getter
@Setter
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "owner")
    private String owner;
    @Column(name = "partner")
    private String partner;
    @Column(name = "created_on")
    private LocalDateTime createdOn;
    @Column(name = "last_message_date")
    private LocalDateTime lastMessageDate;
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    private List<Message> messageList;
}
