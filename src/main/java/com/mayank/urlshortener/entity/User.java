package com.mayank.urlshortener.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonManagedReference;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor

@AllArgsConstructor
public class User {
	@JsonManagedReference
	@OneToMany(mappedBy = "user")
	private List<Url> urls;
	

	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    private LocalDateTime createdAt;

  

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
}