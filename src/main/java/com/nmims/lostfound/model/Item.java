package com.nmims.lostfound.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private ItemType type;

    @Enumerated(EnumType.STRING)
    private Category category;

    private String location;
    private String currentLocation;
    private LocalDate dateOccurred;
    private String imagePath;
    private String contactPhone;
    private String contactEmail;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    private LocalDateTime dateReported = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    public enum ItemType {
        LOST, FOUND
    }

    public enum Category {
        ELECTRONICS, WALLET, KEYS, BAG, DOCUMENTS,
        ACCESSORIES, CLOTHING, BOOKS, OTHER
    }

    public enum Status {
        ACTIVE, CLAIMED, CLOSED
    }
}
