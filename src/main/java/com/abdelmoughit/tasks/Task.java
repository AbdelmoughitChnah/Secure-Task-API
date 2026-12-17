package com.abdelmoughit.tasks;
import jakarta.persistence.*;
@Entity
@Table(name="tasks")
class Task {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false) Long ownerId;
    @Column(nullable=false,length=200) String title;
    @Column(nullable=false) boolean completed;
    protected Task() {}
    Task(Long ownerId,String title,boolean completed) { this.ownerId=ownerId; this.title=title; this.completed=completed; }
}
